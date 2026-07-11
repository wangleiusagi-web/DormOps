package com.dormops.project.service.impl;

import com.dormops.project.constant.ExcelImportMessageConstant;
import com.dormops.project.constant.ImportBatchStatusConstant;
import com.dormops.project.constant.ImportErrorCodeConstant;
import com.dormops.project.constant.OperationTypeConstant;
import com.dormops.project.constant.ResultCodeConstant;
import com.dormops.project.entity.Dormitory;
import com.dormops.project.entity.Employee;
import com.dormops.project.entity.ImportBatch;
import com.dormops.project.entity.ImportError;
import com.dormops.project.entity.OccupancyHistory;
import com.dormops.project.entity.Room;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.dto.DormitoryTypeAssignmentDTO;
import com.dormops.project.entity.dto.ExcelImportConfirmDTO;
import com.dormops.project.entity.dto.MoveOutNullDecisionDTO;
import com.dormops.project.entity.vo.ExcelImportConfirmResultVO;
import com.dormops.project.entity.vo.ExcelImportDormitoryBlockVO;
import com.dormops.project.entity.vo.ExcelImportErrorVO;
import com.dormops.project.entity.vo.ExcelImportParseResult;
import com.dormops.project.entity.vo.ExcelImportRoomRowVO;
import com.dormops.project.entity.vo.ExcelImportUploadResultVO;
import com.dormops.project.entity.vo.ExcelImportValidateResultVO;
import com.dormops.project.exception.BusinessException;
import com.dormops.project.mapper.DormitoryMapper;
import com.dormops.project.mapper.EmployeeMapper;
import com.dormops.project.mapper.ImportBatchMapper;
import com.dormops.project.mapper.ImportErrorMapper;
import com.dormops.project.mapper.OccupancyHistoryMapper;
import com.dormops.project.mapper.RoomMapper;
import com.dormops.project.service.ExcelImportService;
import com.dormops.project.service.OperationLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Excel取込業務実装クラス。
 * 05_Excel取込詳細仕様書.md 5.1節の方式に従い、アップロード済みファイルをサーバー側の固定ディレクトリに
 * 保存し、{@code mapping}／{@code preview}／{@code confirm}の各APIで都度再パースする
 * （パース結果そのものはDBに保存しない。新規テーブル・カラムは追加しない）。
 */
@Service
public class ExcelImportServiceImpl implements ExcelImportService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExcelImportServiceImpl.class);

    @Value("${dormops.upload.excel-import-dir:upload-files/excel-import}")
    private String uploadDir;

    @Autowired
    private ImportBatchMapper importBatchMapper;

    @Autowired
    private ImportErrorMapper importErrorMapper;

    @Autowired
    private DormitoryMapper dormitoryMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private EmployeeMapper employeeMapper;

    @Autowired
    private OccupancyHistoryMapper occupancyHistoryMapper;

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private ExcelImportParser excelImportParser;

    @Override
    public ExcelImportUploadResultVO upload(MultipartFile file) {
        validateFile(file);

        ImportBatch batch = new ImportBatch();
        batch.setFileName(file.getOriginalFilename());
        batch.setOperator(operationLogService.resolveCurrentOperatorName());
        batch.setExecutedAt(LocalDateTime.now());
        batch.setStatus(ImportBatchStatusConstant.VALIDATING);
        importBatchMapper.insert(batch);

        File dest = resolveFilePath(batch.getId());
        try {
            File parent = dest.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            file.transferTo(dest);
        } catch (IOException e) {
            LOGGER.error("Excel取込ファイルの保存に失敗しました：batchId={}, dest={}", batch.getId(), dest.getAbsolutePath(), e);
            throw new BusinessException(ExcelImportMessageConstant.FILE_SAVE_FAILED);
        }

        return new ExcelImportUploadResultVO(batch.getId(), file.getOriginalFilename());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExcelImportValidateResultVO validate(Long batchId) {
        findBatchOrThrow(batchId);
        ExcelImportParseResult parseResult = parseFile(batchId);

        importErrorMapper.deleteByBatchId(batchId);
        if (!parseResult.getErrors().isEmpty()) {
            List<ImportError> entities = new ArrayList<>();
            for (ExcelImportErrorVO errorVO : parseResult.getErrors()) {
                ImportError entity = new ImportError();
                entity.setImportBatchId(batchId);
                entity.setExcelRowNumber(errorVO.getExcelRowNumber());
                entity.setErrorCode(errorVO.getErrorCode());
                entity.setFieldName(errorVO.getFieldName());
                entity.setErrorMessage(errorVO.getErrorMessage());
                entities.add(entity);
            }
            importErrorMapper.insertBatch(entities);
        }

        // 退寮日E002は画面上で「在寮中として扱う」判断により解決できるため、ブロッキングエラーに含めない。
        // E001/E003/E006、入寮日E002など他フィールドのE002はブロッキング扱いとし、valid=false を返す。
        boolean hasBlockingError = parseResult.getErrors().stream().anyMatch(
                e -> !(ImportErrorCodeConstant.E002_INVALID_DATE.equals(e.getErrorCode())
                        && "退寮日".equals(e.getFieldName()))
        );
        importBatchMapper.updateStatus(batchId,
                hasBlockingError ? ImportBatchStatusConstant.HAS_ERROR : ImportBatchStatusConstant.VALIDATING);

        int roomRowCount = 0;
        for (ExcelImportDormitoryBlockVO block : parseResult.getBlocks()) {
            roomRowCount += block.getRooms().size();
        }

        ExcelImportValidateResultVO result = new ExcelImportValidateResultVO();
        result.setValid(!hasBlockingError);
        result.setErrorCount(parseResult.getErrors().size());
        result.setBlockCount(parseResult.getBlocks().size());
        result.setRoomRowCount(roomRowCount);
        return result;
    }

    @Override
    public PageResult<ExcelImportErrorVO> getErrors(Long batchId) {
        findBatchOrThrow(batchId);
        List<ExcelImportErrorVO> list = importErrorMapper.selectByBatchId(batchId);
        return new PageResult<>((long) list.size(), list);
    }

    @Override
    public PageResult<ExcelImportDormitoryBlockVO> getPreview(Long batchId) {
        findBatchOrThrow(batchId);
        ExcelImportParseResult parseResult = parseFile(batchId);
        List<ExcelImportDormitoryBlockVO> blocks = parseResult.getBlocks();
        return new PageResult<>((long) blocks.size(), blocks);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExcelImportConfirmResultVO confirm(Long batchId, ExcelImportConfirmDTO confirmDTO) {
        ImportBatch batch = findBatchOrThrow(batchId);
        if (ImportBatchStatusConstant.CONFIRMED.equals(batch.getStatus())) {
            throw new BusinessException(ExcelImportMessageConstant.ALREADY_CONFIRMED);
        }

        ExcelImportParseResult parseResult = parseFile(batchId);

        Map<Integer, Integer> dormitoryTypeByBlockIndex = new HashMap<>();
        for (DormitoryTypeAssignmentDTO dto : confirmDTO.getDormitoryTypeAssignments()) {
            dormitoryTypeByBlockIndex.put(dto.getBlockIndex(), dto.getDormitoryType());
        }
        Map<Integer, Boolean> moveOutNullDecisionByRow = new HashMap<>();
        for (MoveOutNullDecisionDTO dto : confirmDTO.getMoveOutNullDecisions()) {
            moveOutNullDecisionByRow.put(dto.getExcelRowNumber(), dto.getTreatAsStillResiding());
        }

        for (ExcelImportDormitoryBlockVO block : parseResult.getBlocks()) {
            Integer assigned = dormitoryTypeByBlockIndex.get(block.getBlockIndex());
            if (assigned == null) {
                throw new BusinessException(ExcelImportMessageConstant.DORMITORY_TYPE_NOT_ASSIGNED);
            }
            block.setDormitoryType(assigned);

            for (ExcelImportRoomRowVO room : block.getRooms()) {
                if (room.getMoveOutDateRaw() != null
                        && Boolean.TRUE.equals(moveOutNullDecisionByRow.get(room.getExcelRowNumber()))) {
                    room.setMoveOutDate(null);
                }
            }
        }

        boolean hasUnresolved = false;
        for (ExcelImportErrorVO error : parseResult.getErrors()) {
            if (!isResolved(error, moveOutNullDecisionByRow)) {
                hasUnresolved = true;
                break;
            }
        }
        if (hasUnresolved) {
            throw new BusinessException(ExcelImportMessageConstant.UNRESOLVED_ERROR_REMAINING);
        }

        int dormitoryCount = 0;
        int roomCount = 0;
        int employeeCount = 0;
        int occupancyHistoryCount = 0;

        for (ExcelImportDormitoryBlockVO block : parseResult.getBlocks()) {
            Dormitory dormitory = new Dormitory();
            dormitory.setDormitoryName(block.getDormitoryName());
            dormitory.setAddress(block.getAddress());
            dormitory.setDormitoryType(block.getDormitoryType());
            dormitoryMapper.insert(dormitory);
            dormitoryCount++;

            int roomNo = 1;
            for (ExcelImportRoomRowVO roomRow : block.getRooms()) {
                Room room = new Room();
                room.setDormitoryId(dormitory.getId());
                room.setRoomNo(roomNo++);
                room.setRoomName(roomRow.getRoomName());
                room.setCapacity(1);
                room.setDailyBaseRent(roomRow.getDailyBaseRent());
                room.setHasAircon(Boolean.TRUE.equals(roomRow.getHasAircon()) ? 1 : 0);
                roomMapper.insert(room);
                roomCount++;

                if (!Boolean.TRUE.equals(roomRow.getIsVacant())) {
                    Employee employee = new Employee();
                    employee.setEmployeeName(roomRow.getEmployeeName());
                    // 05_Excel取込詳細仕様書.md 2章：employee.genderはExcelに対応列が無いため、
                    // 寮種別の値をそのまま性別として導出する（1=男性寮→男性、2=女性寮→女性）
                    employee.setGender(block.getDormitoryType());
                    employee.setEmployeeType(roomRow.getEmployeeType());
                    employee.setDepartment(roomRow.getDepartment());
                    employee.setArrivalDate(roomRow.getArrivalDate());
                    // 入居者区分を問わず設定可能（2026-06-25修正。旧版は日本社員限定だった）
                    employee.setFirstDormitoryDate(roomRow.getFirstDormitoryDate());
                    employee.setPhone(roomRow.getPhone());
                    employee.setEmail(roomRow.getEmail());
                    employeeMapper.insert(employee);
                    employeeCount++;

                    OccupancyHistory occupancyHistory = new OccupancyHistory();
                    occupancyHistory.setEmployeeId(employee.getId());
                    occupancyHistory.setDormitoryId(dormitory.getId());
                    occupancyHistory.setRoomId(room.getId());
                    occupancyHistory.setMoveInDate(roomRow.getMoveInDate());
                    occupancyHistory.setMoveOutDate(roomRow.getMoveOutDate());
                    occupancyHistoryMapper.insert(occupancyHistory);
                    occupancyHistoryCount++;
                }
            }
        }

        importBatchMapper.updateStatus(batchId, ImportBatchStatusConstant.CONFIRMED);

        String content = String.format(ExcelImportMessageConstant.OPERATION_CONTENT_CONFIRM_FORMAT,
                batch.getFileName(), dormitoryCount, roomCount, employeeCount, occupancyHistoryCount);
        operationLogService.record(OperationTypeConstant.EXCEL_IMPORT, "import_batch", batchId, content);

        return new ExcelImportConfirmResultVO(dormitoryCount, roomCount, employeeCount, occupancyHistoryCount);
    }

    /**
     * エラーが画面上の個別判断（E002退寮日の在寮中扱い判断）により解決済みかを判定する。
     * E001／E003／E006、および退寮日以外のE002はオーバーライド対象外のため、常に未解決として扱う。
     */
    private boolean isResolved(ExcelImportErrorVO error, Map<Integer, Boolean> moveOutNullDecisionByRow) {
        if (ImportErrorCodeConstant.E002_INVALID_DATE.equals(error.getErrorCode()) && "退寮日".equals(error.getFieldName())) {
            return Boolean.TRUE.equals(moveOutNullDecisionByRow.get(error.getExcelRowNumber()));
        }
        return false;
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ExcelImportMessageConstant.FILE_REQUIRED);
        }
        String name = file.getOriginalFilename();
        if (name == null || !name.toLowerCase().endsWith(".xlsx")) {
            throw new BusinessException(ExcelImportMessageConstant.FILE_EXTENSION_INVALID);
        }
    }

    /**
     * 保存先ファイルの絶対パスを解決する。
     * 必ず絶対パスを返すこと（重要）：Servlet（Tomcat）の{@code Part.write(String)}は、
     * 与えられたパスが相対パスの場合、JVMの作業ディレクトリではなくマルチパート用の
     * 一時ディレクトリを基準に解決する仕様のため、{@code uploadDir}（application.ymlでは
     * 相対パスで設定）をそのまま{@code File}に渡すと、{@code mkdirs()}で作成したディレクトリとは
     * 別の場所に書き込まれて失敗する（2026-06-25、実機で「ファイルの保存に失敗しました」エラーとして発覚）。
     */
    private File resolveFilePath(Long batchId) {
        File dir = new File(uploadDir);
        if (!dir.isAbsolute()) {
            dir = dir.getAbsoluteFile();
        }
        return new File(dir, "batch_" + batchId + ".xlsx");
    }

    private ImportBatch findBatchOrThrow(Long batchId) {
        ImportBatch batch = importBatchMapper.selectById(batchId);
        if (batch == null) {
            throw new BusinessException(ResultCodeConstant.NOT_FOUND, ExcelImportMessageConstant.BATCH_NOT_FOUND);
        }
        return batch;
    }

    private ExcelImportParseResult parseFile(Long batchId) {
        File file = resolveFilePath(batchId);
        try {
            return excelImportParser.parse(file);
        } catch (IOException e) {
            throw new BusinessException(ExcelImportMessageConstant.FILE_PARSE_FAILED);
        }
    }
}

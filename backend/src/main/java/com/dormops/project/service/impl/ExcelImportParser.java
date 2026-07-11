package com.dormops.project.service.impl;

import com.dormops.project.constant.EmployeeTypeInferenceConstant;
import com.dormops.project.constant.ExcelImportMessageConstant;
import com.dormops.project.constant.ImportErrorCodeConstant;
import com.dormops.project.entity.vo.ExcelImportDormitoryBlockVO;
import com.dormops.project.entity.vo.ExcelImportErrorVO;
import com.dormops.project.entity.vo.ExcelImportParseResult;
import com.dormops.project.entity.vo.ExcelImportRoomRowVO;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Excel取込のパーサー・検証ロジック。05_Excel取込詳細仕様書.md 1.1節で確定した
 * 固定列マッピング・ブロック境界判定（行スキャン方式）・E001〜E006の検証ルールを実装する。
 * ファイルを1回走査するだけで、ブロック・部屋データの抽出とエラー検出を同時に行う
 * （ファイルへのアクセスは{@code mapping}／{@code preview}／{@code confirm}の各APIで都度実行する。05の5.1節参照）。
 */
@Component
public class ExcelImportParser {

    // 05_Excel取込詳細仕様書.md 1.1節で確定した固定列インデックス（0始まり）
    private static final int COL_BLOCK_INFO = 0;
    private static final int COL_EMPLOYEE_NAME = 2;
    private static final int COL_AFFILIATION = 3;
    private static final int COL_DEPARTMENT = 4;
    private static final int COL_ROOM_NAME = 5;
    private static final int COL_AIRCON = 6;
    private static final int COL_DAILY_RENT = 7;
    private static final int COL_PHONE = 9;
    private static final int COL_EMAIL = 10;
    private static final int COL_ARRIVAL_DATE = 14;
    private static final int COL_MOVE_IN_DATE = 16;
    private static final int COL_MOVE_OUT_DATE = 17;
    private static final int COL_FIRST_DORMITORY_DATE = 108;

    private static final String TITLE_ROW_MARKER = "入居者情報";
    private static final String HEADER_ROW_MARKER = "社員寮情報";

    /**
     * Excelファイルを解析し、寮ブロック単位のデータとE001〜E006の検証エラーを組み立てる。
     */
    public ExcelImportParseResult parse(File file) throws IOException {
        ExcelImportParseResult result = new ExcelImportParseResult();
        try (Workbook workbook = WorkbookFactory.create(file)) {
            Sheet sheet = workbook.getSheetAt(0);
            ExcelImportDormitoryBlockVO currentBlock = null;
            int blockIndex = 0;

            for (int i = 0; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                String colA = cellText(getCell(row, COL_BLOCK_INFO));
                String colC = cellText(getCell(row, COL_EMPLOYEE_NAME));

                if (TITLE_ROW_MARKER.equals(colC) || HEADER_ROW_MARKER.equals(colA)) {
                    continue;
                }

                boolean isBlockStart = colA.contains("\n");
                String colF = cellText(getCell(row, COL_ROOM_NAME));
                boolean colHBlank = isCellBlank(getCell(row, COL_DAILY_RENT));
                boolean isContinuationRoomRow = colA.isEmpty() && (!colF.isEmpty() || !colHBlank);

                if (isBlockStart) {
                    currentBlock = new ExcelImportDormitoryBlockVO();
                    currentBlock.setBlockIndex(blockIndex++);
                    String[] lines = colA.split("\r\n|\n");
                    currentBlock.setDormitoryName(lines.length > 0 ? lines[0].trim() : "");
                    String addressLine = lines.length > 1 ? lines[1].trim() : "";
                    String postalLine = lines.length > 2 ? lines[2].trim() : "";
                    currentBlock.setAddress(buildAddress(postalLine, addressLine));
                    result.getBlocks().add(currentBlock);
                    ExcelImportRoomRowVO roomRow = parseRoomRow(row, i + 1, result.getErrors());
                    currentBlock.getRooms().add(roomRow);
                } else if (isContinuationRoomRow && currentBlock != null) {
                    ExcelImportRoomRowVO roomRow = parseRoomRow(row, i + 1, result.getErrors());
                    currentBlock.getRooms().add(roomRow);
                }
                // それ以外（空行・セパレーター）は無視する
            }

            for (ExcelImportDormitoryBlockVO block : result.getBlocks()) {
                checkDuplicateRoomPeriods(block, result.getErrors());
            }
        }
        return result;
    }

    /**
     * 1部屋データ行をパースし、E001〜E005の行単位エラーを検出する。
     */
    private ExcelImportRoomRowVO parseRoomRow(Row row, int excelRowNumber, java.util.List<ExcelImportErrorVO> errors) {
        ExcelImportRoomRowVO vo = new ExcelImportRoomRowVO();
        vo.setExcelRowNumber(excelRowNumber);

        String roomName = cellText(getCell(row, COL_ROOM_NAME));
        vo.setRoomName(roomName.isEmpty() ? null : roomName);
        if (roomName.isEmpty()) {
            errors.add(new ExcelImportErrorVO(excelRowNumber, ImportErrorCodeConstant.E001_REQUIRED_MISSING,
                    "部屋詳細", ExcelImportMessageConstant.ERROR_E001_ROOM_NAME_REQUIRED));
        }

        Cell rentCell = getCell(row, COL_DAILY_RENT);
        if (isCellBlank(rentCell)) {
            vo.setDailyBaseRent(null);
            errors.add(new ExcelImportErrorVO(excelRowNumber, ImportErrorCodeConstant.E003_INVALID_NUMBER,
                    "寮費(6月以降)", ExcelImportMessageConstant.ERROR_E003_BLANK));
        } else if (rentCell.getCellType() == CellType.NUMERIC) {
            vo.setDailyBaseRent(BigDecimal.valueOf(rentCell.getNumericCellValue()));
        } else {
            vo.setDailyBaseRent(null);
            String raw = cellText(rentCell);
            errors.add(new ExcelImportErrorVO(excelRowNumber, ImportErrorCodeConstant.E003_INVALID_NUMBER,
                    "寮費(6月以降)", String.format(ExcelImportMessageConstant.ERROR_E003_FORMAT, raw)));
        }

        String airconText = cellText(getCell(row, COL_AIRCON));
        vo.setHasAircon(airconText.contains("有"));

        String employeeName = cellText(getCell(row, COL_EMPLOYEE_NAME));
        boolean vacant = employeeName.isEmpty();
        vo.setIsVacant(vacant);
        vo.setEmployeeName(vacant ? null : employeeName);

        String affiliation = cellText(getCell(row, COL_AFFILIATION));
        vo.setAffiliationText(affiliation.isEmpty() ? null : affiliation);
        // 2026-06-25、06_課題一覧.md No.0051：必ずいずれかの区分に解決される（「その他」が受け皿のため、
        // 手動選択（旧E005）は不要になった）
        vo.setEmployeeType(EmployeeTypeInferenceConstant.resolveEmployeeType(affiliation));

        String department = cellText(getCell(row, COL_DEPARTMENT));
        vo.setDepartment(department.isEmpty() ? null : department);

        String phone = cellText(getCell(row, COL_PHONE));
        vo.setPhone(phone.isEmpty() ? null : phone);

        String email = cellText(getCell(row, COL_EMAIL));
        vo.setEmail(email.isEmpty() ? null : email);

        vo.setArrivalDate(parseDateField(row, COL_ARRIVAL_DATE, excelRowNumber, "来日日", errors));

        if (!vacant) {
            Cell moveInCell = getCell(row, COL_MOVE_IN_DATE);
            if (isCellBlank(moveInCell)) {
                errors.add(new ExcelImportErrorVO(excelRowNumber, ImportErrorCodeConstant.E001_REQUIRED_MISSING,
                        "入寮日", ExcelImportMessageConstant.ERROR_E001_MOVE_IN_DATE_REQUIRED));
            } else {
                vo.setMoveInDate(parseDateField(row, COL_MOVE_IN_DATE, excelRowNumber, "入寮日", errors));
            }
        }

        Cell moveOutCell = getCell(row, COL_MOVE_OUT_DATE);
        if (!isCellBlank(moveOutCell)) {
            if (moveOutCell.getCellType() == CellType.STRING) {
                String raw = moveOutCell.getStringCellValue().trim();
                vo.setMoveOutDateRaw(raw);
                errors.add(new ExcelImportErrorVO(excelRowNumber, ImportErrorCodeConstant.E002_INVALID_DATE,
                        "退寮日", String.format(ExcelImportMessageConstant.ERROR_E002_FORMAT, raw)));
            } else {
                vo.setMoveOutDate(cellDateOrNull(moveOutCell));
            }
        }

        Cell firstUseCell = getCell(row, COL_FIRST_DORMITORY_DATE);
        if (!isCellBlank(firstUseCell)) {
            if (firstUseCell.getCellType() == CellType.STRING) {
                String raw = firstUseCell.getStringCellValue().trim();
                errors.add(new ExcelImportErrorVO(excelRowNumber, ImportErrorCodeConstant.E002_INVALID_DATE,
                        "初めて寮を使用した入寮日", String.format(ExcelImportMessageConstant.ERROR_E002_FORMAT, raw)));
            } else {
                // 入居者区分を問わず設定可能（2026-06-25修正。旧版は中国出張社員への設定をE004警告
                // としていたが、ユーザーの判断により両区分で有効な値として扱う）
                vo.setFirstDormitoryDate(cellDateOrNull(firstUseCell));
            }
        }

        return vo;
    }

    /**
     * 日付列をパースする。解釈できない文字列が入っている場合はE002エラーを追加してnullを返す。
     */
    private LocalDate parseDateField(Row row, int col, int excelRowNumber, String fieldName,
                                      java.util.List<ExcelImportErrorVO> errors) {
        Cell cell = getCell(row, col);
        if (isCellBlank(cell)) {
            return null;
        }
        if (cell.getCellType() == CellType.STRING) {
            String raw = cell.getStringCellValue().trim();
            errors.add(new ExcelImportErrorVO(excelRowNumber, ImportErrorCodeConstant.E002_INVALID_DATE,
                    fieldName, String.format(ExcelImportMessageConstant.ERROR_E002_FORMAT, raw)));
            return null;
        }
        return cellDateOrNull(cell);
    }

    /**
     * 同一ブロック内で部屋名称・氏名が同じ・期間が重複する行をE006として検出する（05の4章参照）。
     * 氏名一致も条件とする理由：「1行＝1部屋」の原則上、同一ブロック内に同名の部屋詳細
     * （例：「洋室」）が複数存在すること自体は正常（異なる物理的な部屋）であり、氏名（入居者）が
     * 異なる場合は単純な型名の一致に過ぎず重複ではない。氏名まで一致して期間が重複する場合のみ、
     * 取込データ内の誤った二重入力とみなす（2026-06-25、実サンプルファイルでの検証時に判明した
     * 誤検出を修正。氏名のみ一致を条件にすると、同名部屋×別人の正常な組み合わせの大半が
     * 誤ってE006と判定されていた）。
     */
    private void checkDuplicateRoomPeriods(ExcelImportDormitoryBlockVO block, java.util.List<ExcelImportErrorVO> errors) {
        java.util.List<ExcelImportRoomRowVO> rooms = block.getRooms();
        for (int i = 0; i < rooms.size(); i++) {
            ExcelImportRoomRowVO a = rooms.get(i);
            if (a.getRoomName() == null || a.getMoveInDate() == null || a.getEmployeeName() == null) {
                continue;
            }
            for (int j = i + 1; j < rooms.size(); j++) {
                ExcelImportRoomRowVO b = rooms.get(j);
                if (b.getRoomName() == null || b.getMoveInDate() == null || b.getEmployeeName() == null) {
                    continue;
                }
                if (!a.getEmployeeName().equals(b.getEmployeeName())) {
                    continue;
                }
                if (!a.getRoomName().equals(b.getRoomName())) {
                    continue;
                }
                LocalDate aEnd = a.getMoveOutDate() == null ? LocalDate.MAX : a.getMoveOutDate();
                LocalDate bEnd = b.getMoveOutDate() == null ? LocalDate.MAX : b.getMoveOutDate();
                boolean overlap = a.getMoveInDate().isBefore(bEnd) && b.getMoveInDate().isBefore(aEnd);
                if (overlap) {
                    String msg = String.format(ExcelImportMessageConstant.ERROR_E006_FORMAT, a.getRoomName());
                    errors.add(new ExcelImportErrorVO(a.getExcelRowNumber(), ImportErrorCodeConstant.E006_DUPLICATE_ROOM_PERIOD,
                            "入寮日・退寮日", msg));
                    errors.add(new ExcelImportErrorVO(b.getExcelRowNumber(), ImportErrorCodeConstant.E006_DUPLICATE_ROOM_PERIOD,
                            "入寮日・退寮日", msg));
                }
            }
        }
    }

    /**
     * 住所行と郵便番号行を結合する（05の1.1節：dormitory.addressに郵便番号専用カラムがないため）。
     */
    private String buildAddress(String postalLine, String addressLine) {
        if (postalLine.isEmpty()) {
            return addressLine;
        }
        return postalLine + " " + addressLine;
    }

    private Cell getCell(Row row, int col) {
        return row == null ? null : row.getCell(col);
    }

    /**
     * セルの値を型を問わず文字列として取得する（数値は整数表記を優先し、小数のみ小数表記とする）。
     */
    private String cellText(Cell cell) {
        if (cell == null) {
            return "";
        }
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue().trim();
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            double d = cell.getNumericCellValue();
            if (d == Math.floor(d) && !Double.isInfinite(d)) {
                return String.valueOf((long) d);
            }
            return String.valueOf(d);
        }
        return "";
    }

    private boolean isCellBlank(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return true;
        }
        return cell.getCellType() == CellType.STRING && cell.getStringCellValue().trim().isEmpty();
    }

    /**
     * Excelシリアル値を日付に変換する（NUMERIC型のセルのみ対象）。
     */
    private LocalDate cellDateOrNull(Cell cell) {
        if (cell == null || cell.getCellType() != CellType.NUMERIC) {
            return null;
        }
        return DateUtil.getLocalDateTime(cell.getNumericCellValue()).toLocalDate();
    }
}

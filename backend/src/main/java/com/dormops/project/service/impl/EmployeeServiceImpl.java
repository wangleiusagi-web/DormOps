package com.dormops.project.service.impl;

import com.dormops.project.constant.EmployeeMessageConstant;
import com.dormops.project.entity.Employee;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.dto.EmployeeQueryDTO;
import com.dormops.project.entity.dto.EmployeeSaveDTO;
import com.dormops.project.entity.vo.EmployeeCurrentOccupancyVO;
import com.dormops.project.entity.vo.EmployeeLastOccupancyVO;
import com.dormops.project.entity.vo.EmployeeVO;
import com.dormops.project.exception.BusinessException;
import com.dormops.project.mapper.EmployeeMapper;
import com.dormops.project.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 入居者管理業務実装クラス。
 */
@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 入居者一覧をページングして取得する。
     */
    @Override
    public PageResult<EmployeeVO> getEmployeeList(EmployeeQueryDTO queryDTO) {
        long total = employeeMapper.countByCondition(queryDTO);
        List<Employee> employees = employeeMapper.selectByCondition(queryDTO);
        List<EmployeeVO> voList = new ArrayList<>(employees.size());
        for (Employee employee : employees) {
            voList.add(convertToVO(employee));
        }
        return new PageResult<>(total, voList);
    }

    /**
     * 入居者詳細を取得する。存在しない場合は業務例外をスローする。
     */
    @Override
    public EmployeeVO getEmployeeDetail(Long id) {
        Employee employee = findEmployeeOrThrow(id);
        return convertToVO(employee);
    }

    /**
     * 入居者を新規登録する。{@code firstDormitoryDate}は登録時点では常にnullとし、
     * 実際の設定は入寮登録時のロジック（02-3.1）に委ねる。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createEmployee(EmployeeSaveDTO saveDTO) {
        Employee employee = new Employee();
        copyToEntity(saveDTO, employee);
        employeeMapper.insert(employee);
        return employee.getId();
    }

    /**
     * 入居者を更新する。{@code firstDormitoryDate}は更新対象外（不可変）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEmployee(Long id, EmployeeSaveDTO saveDTO) {
        findEmployeeOrThrow(id);

        Employee employee = new Employee();
        employee.setId(id);
        copyToEntity(saveDTO, employee);
        employeeMapper.update(employee);
    }

    /**
     * 入居者を論理削除する。在寮中（現在有効な入居履歴を持つ）の場合は削除を拒否する
     * （2026-06-23、06_課題一覧.md No.26。削除しても入居履歴が残るため部屋の空室判定と
     * 食い違うデータ不整合を防ぐ。先に退寮処理（S11）を済ませてもらう）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteEmployee(Long id) {
        findEmployeeOrThrow(id);
        if (employeeMapper.selectCurrentOccupancyByEmployeeId(id) != null) {
            throw new BusinessException(EmployeeMessageConstant.EMPLOYEE_HAS_ACTIVE_OCCUPANCY);
        }
        employeeMapper.deleteById(id);
    }

    /**
     * 社員IDから有効な入居者を取得する。存在しない場合は業務例外をスローする。
     */
    private Employee findEmployeeOrThrow(Long id) {
        Employee employee = employeeMapper.selectById(id);
        if (employee == null) {
            throw new BusinessException(EmployeeMessageConstant.EMPLOYEE_NOT_FOUND);
        }
        return employee;
    }

    /**
     * DTOの内容をエンティティにコピーする。
     */
    private void copyToEntity(EmployeeSaveDTO saveDTO, Employee employee) {
        employee.setEmployeeName(saveDTO.getEmployeeName());
        employee.setEmployeeNo(saveDTO.getEmployeeNo());
        employee.setGender(saveDTO.getGender());
        employee.setEmployeeType(saveDTO.getEmployeeType());
        employee.setDepartment(saveDTO.getDepartment());
        employee.setArrivalDate(saveDTO.getArrivalDate());
        employee.setPhone(saveDTO.getPhone());
        employee.setEmail(saveDTO.getEmail());
    }

    /**
     * エンティティをVOに変換する。現在の入居状況（寮名称・部屋名称）は、
     * 現在有効な入居履歴（退寮日未設定）が存在する場合のみ設定する。
     */
    private EmployeeVO convertToVO(Employee employee) {
        EmployeeVO vo = new EmployeeVO();
        vo.setId(employee.getId());
        vo.setEmployeeName(employee.getEmployeeName());
        vo.setEmployeeNo(employee.getEmployeeNo());
        vo.setGender(employee.getGender());
        vo.setEmployeeType(employee.getEmployeeType());
        vo.setDepartment(employee.getDepartment());
        vo.setArrivalDate(employee.getArrivalDate());
        vo.setFirstDormitoryDate(employee.getFirstDormitoryDate());
        vo.setPhone(employee.getPhone());
        vo.setEmail(employee.getEmail());
        applyCurrentOccupancy(vo, employee.getId());
        applyLastOccupancy(vo, employee.getId());
        return vo;
    }

    /**
     * 現在有効な入居履歴から寮名称・部屋名称を取得し、VOに設定する。
     * 該当する入居履歴が存在しない場合は何も設定しない（nullのまま）。
     */
    private void applyCurrentOccupancy(EmployeeVO vo, Long employeeId) {
        EmployeeCurrentOccupancyVO currentOccupancy = employeeMapper.selectCurrentOccupancyByEmployeeId(employeeId);
        if (currentOccupancy != null) {
            vo.setCurrentOccupancyId(currentOccupancy.getId());
            vo.setCurrentDormitoryName(currentOccupancy.getDormitoryName());
            vo.setCurrentRoomName(currentOccupancy.getRoomName());
        }
    }

    /**
     * 直近の入退寮日（入寮日が最も新しい1件）を取得し、VOに設定する（06_課題一覧.md No.31）。
     * 入居履歴が1件も存在しない場合は何も設定しない（nullのまま）。
     */
    private void applyLastOccupancy(EmployeeVO vo, Long employeeId) {
        EmployeeLastOccupancyVO lastOccupancy = employeeMapper.selectLastOccupancyByEmployeeId(employeeId);
        if (lastOccupancy != null) {
            vo.setLastMoveInDate(lastOccupancy.getMoveInDate());
            vo.setLastMoveOutDate(lastOccupancy.getMoveOutDate());
        }
    }
}

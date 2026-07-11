package com.dormops.project.service.impl;

import com.dormops.project.entity.AdminUser;
import com.dormops.project.entity.OperationLog;
import com.dormops.project.entity.common.PageResult;
import com.dormops.project.entity.dto.OperationLogQueryDTO;
import com.dormops.project.entity.vo.OperationLogVO;
import com.dormops.project.mapper.AdminUserMapper;
import com.dormops.project.mapper.OperationLogMapper;
import com.dormops.project.service.OperationLogService;
import com.dormops.project.util.CurrentUserUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 操作ログ業務実装クラス。
 */
@Service
public class OperationLogServiceImpl implements OperationLogService {

    /**
     * 操作者氏名が解決できない場合に使用する既定値。
     */
    private static final String UNKNOWN_OPERATOR = "システム";

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Autowired
    private AdminUserMapper adminUserMapper;

    @Autowired
    private CurrentUserUtil currentUserUtil;

    /**
     * 操作ログ一覧をページングして取得する。
     */
    @Override
    public PageResult<OperationLogVO> getOperationLogList(OperationLogQueryDTO queryDTO) {
        long total = operationLogMapper.countByCondition(queryDTO);
        List<OperationLog> operationLogs = operationLogMapper.selectByCondition(queryDTO);
        List<OperationLogVO> voList = new ArrayList<>(operationLogs.size());
        for (OperationLog operationLog : operationLogs) {
            voList.add(convertToVO(operationLog));
        }
        return new PageResult<>(total, voList);
    }

    /**
     * 操作ログを1件記録する。操作者は現在認証中の管理者ユーザーの表示名から解決する。
     */
    @Override
    public void record(Integer operationType, String targetTable, Long targetId, String operationContent) {
        OperationLog operationLog = new OperationLog();
        operationLog.setOperationType(operationType);
        operationLog.setTargetTable(targetTable);
        operationLog.setTargetId(targetId);
        operationLog.setOperator(resolveCurrentOperatorName());
        operationLog.setOperationContent(operationContent);
        operationLogMapper.insert(operationLog);
    }

    /**
     * 現在認証中の管理者ユーザーの表示名を解決する。
     */
    @Override
    public String resolveCurrentOperatorName() {
        Long adminUserId = currentUserUtil.getCurrentAdminUserId();
        if (adminUserId == null) {
            return UNKNOWN_OPERATOR;
        }
        AdminUser adminUser = adminUserMapper.selectById(adminUserId);
        return adminUser == null ? UNKNOWN_OPERATOR : adminUser.getDisplayName();
    }

    /**
     * エンティティをVOに変換する。
     */
    private OperationLogVO convertToVO(OperationLog operationLog) {
        OperationLogVO vo = new OperationLogVO();
        vo.setId(operationLog.getId());
        vo.setOperationType(operationLog.getOperationType());
        vo.setTargetTable(operationLog.getTargetTable());
        vo.setTargetId(operationLog.getTargetId());
        vo.setOperator(operationLog.getOperator());
        vo.setOperationContent(operationLog.getOperationContent());
        vo.setCreatedAt(operationLog.getCreatedAt());
        return vo;
    }
}

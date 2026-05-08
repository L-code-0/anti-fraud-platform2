package com.anti.fraud.modules.knowledge.service;

import com.anti.fraud.modules.knowledge.dto.KnowledgeAuditDTO;
import com.anti.fraud.modules.knowledge.vo.KnowledgeVO;

import java.util.List;

/**
 * 知识审核服务接口
 */
public interface KnowledgeAuditService {

    /**
     * 审核知识内容
     */
    void auditKnowledge(KnowledgeAuditDTO dto, Long auditorId, String auditorName);

    /**
     * 获取审核历史
     */
    List<KnowledgeVO> getAuditHistory(Long knowledgeId);

    /**
     * 获取待审核列表
     */
    List<KnowledgeVO> getPendingList();

    /**
     * 批量审核
     */
    void batchAudit(List<KnowledgeAuditDTO> dtos, Long auditorId, String auditorName);
}

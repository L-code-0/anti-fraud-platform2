package com.anti.fraud.modules.knowledge.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 内容审核历史实体
 */
@Data
@TableName("knowledge_audit_history")
public class KnowledgeAuditHistory {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 知识内容ID
     */
    private Long knowledgeId;

    /**
     * 审核人ID
     */
    private Long auditorId;

    /**
     * 审核人姓名
     */
    private String auditorName;

    /**
     * 审核动作：SUBMIT-提交审核, APPROVE-通过, REJECT-驳回, UPDATE-修改
     */
    private String action;

    /**
     * 审核状态：PENDING-待审核, APPROVED-已通过, REJECTED-已驳回
     */
    private String status;

    /**
     * 审核意见/驳回原因
     */
    private String comment;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}

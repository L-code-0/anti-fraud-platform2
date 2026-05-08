package com.anti.fraud.modules.knowledge.mapper;

import com.anti.fraud.modules.knowledge.entity.KnowledgeAuditHistory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 知识审核历史Mapper
 */
@Mapper
public interface KnowledgeAuditHistoryMapper extends BaseMapper<KnowledgeAuditHistory> {

    /**
     * 查询知识内容的审核历史
     */
    @Select("SELECT * FROM knowledge_audit_history WHERE knowledge_id = #{knowledgeId} ORDER BY create_time DESC")
    List<KnowledgeAuditHistory> selectByKnowledgeId(@Param("knowledgeId") Long knowledgeId);
}

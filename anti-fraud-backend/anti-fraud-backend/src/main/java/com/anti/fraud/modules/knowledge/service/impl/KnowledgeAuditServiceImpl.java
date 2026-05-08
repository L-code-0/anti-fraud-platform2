package com.anti.fraud.modules.knowledge.service.impl;

import com.anti.fraud.modules.knowledge.dto.KnowledgeAuditDTO;
import com.anti.fraud.modules.knowledge.entity.Knowledge;
import com.anti.fraud.modules.knowledge.entity.KnowledgeAuditHistory;
import com.anti.fraud.modules.knowledge.mapper.KnowledgeAuditHistoryMapper;
import com.anti.fraud.modules.knowledge.mapper.KnowledgeMapper;
import com.anti.fraud.modules.knowledge.service.KnowledgeAuditService;
import com.anti.fraud.modules.knowledge.vo.AuditHistoryVO;
import com.anti.fraud.modules.knowledge.vo.KnowledgeVO;
import com.anti.fraud.modules.notification.service.NotificationService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 知识审核服务实现
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class KnowledgeAuditServiceImpl extends ServiceImpl<KnowledgeMapper, Knowledge> implements KnowledgeAuditService {

    private final KnowledgeMapper knowledgeMapper;
    private final KnowledgeAuditHistoryMapper auditHistoryMapper;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public void auditKnowledge(KnowledgeAuditDTO dto, Long auditorId, String auditorName) {
        Knowledge knowledge = knowledgeMapper.selectById(dto.getKnowledgeId());
        if (knowledge == null) {
            throw new RuntimeException("知识内容不存在");
        }

        // 更新知识状态
        if ("APPROVED".equals(dto.getStatus())) {
            knowledge.setStatus(2); // 已发布
            knowledge.setRejectReason(null);
        } else if ("REJECTED".equals(dto.getStatus())) {
            knowledge.setStatus(3); // 已驳回
            knowledge.setRejectReason(dto.getComment());
        }
        knowledge.setUpdateTime(LocalDateTime.now());
        knowledgeMapper.updateById(knowledge);

        // 记录审核历史
        KnowledgeAuditHistory history = new KnowledgeAuditHistory();
        history.setKnowledgeId(dto.getKnowledgeId());
        history.setAuditorId(auditorId);
        history.setAuditorName(auditorName);
        history.setAction("APPROVED".equals(dto.getStatus()) ? "APPROVE" : "REJECT");
        history.setStatus(dto.getStatus());
        history.setComment(dto.getComment());
        history.setAuditTime(LocalDateTime.now());
        history.setCreateTime(LocalDateTime.now());
        auditHistoryMapper.insert(history);

        // 发送通知给作者
        String title = "知识内容审核结果";
        String content;
        if ("APPROVED".equals(dto.getStatus())) {
            content = String.format("您提交的知识「%s」已审核通过！", knowledge.getTitle());
        } else {
            content = String.format("您提交的知识「%s」审核未通过。\n驳回原因：%s", 
                    knowledge.getTitle(), dto.getComment());
        }
        
        try {
            notificationService.sendNotification(
                    knowledge.getAuthorId(),
                    title,
                    content,
                    "KNOWLEDGE_AUDIT"
            );
        } catch (Exception e) {
            log.error("发送审核通知失败: knowledgeId={}, authorId={}, error={}",
                    dto.getKnowledgeId(), knowledge.getAuthorId(), e.getMessage());
        }

        log.info("知识内容审核完成: knowledgeId={}, status={}, auditor={}",
                dto.getKnowledgeId(), dto.getStatus(), auditorName);
    }

    @Override
    public List<KnowledgeVO> getAuditHistory(Long knowledgeId) {
        List<KnowledgeAuditHistory> histories = auditHistoryMapper.selectByKnowledgeId(knowledgeId);
        
        return histories.stream().map(h -> {
            KnowledgeVO vo = new KnowledgeVO();
            vo.setId(knowledgeId);
            AuditHistoryVO historyVO = new AuditHistoryVO();
            historyVO.setId(h.getId());
            historyVO.setAuditorId(h.getAuditorId());
            historyVO.setAuditorName(h.getAuditorName());
            historyVO.setAction(h.getAction());
            historyVO.setStatus(h.getStatus());
            historyVO.setComment(h.getComment());
            historyVO.setAuditTime(h.getAuditTime());
            
            List<AuditHistoryVO> historyList = new ArrayList<>();
            historyList.add(historyVO);
            vo.setAuditHistory(historyList);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<KnowledgeVO> getPendingList() {
        LambdaQueryWrapper<Knowledge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Knowledge::getStatus, 1); // 待审核
        wrapper.orderByAsc(Knowledge::getCreateTime);
        
        List<Knowledge> knowledges = knowledgeMapper.selectList(wrapper);
        return knowledges.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void batchAudit(List<KnowledgeAuditDTO> dtos, Long auditorId, String auditorName) {
        for (KnowledgeAuditDTO dto : dtos) {
            try {
                auditKnowledge(dto, auditorId, auditorName);
            } catch (Exception e) {
                log.error("批量审核失败: knowledgeId={}, error={}", dto.getKnowledgeId(), e.getMessage());
            }
        }
    }

    private KnowledgeVO convertToVO(Knowledge knowledge) {
        KnowledgeVO vo = new KnowledgeVO();
        vo.setId(knowledge.getId());
        vo.setTitle(knowledge.getTitle());
        vo.setContent(knowledge.getContent());
        vo.setCategoryId(knowledge.getCategoryId());
        vo.setAuthorId(knowledge.getAuthorId());
        vo.setAuthorName(knowledge.getAuthorName());
        vo.setVideoUrl(knowledge.getVideoUrl());
        vo.setVideoDuration(knowledge.getVideoDuration());
        vo.setAudioUrl(knowledge.getAudioUrl());
        vo.setAudioDuration(knowledge.getAudioDuration());
        vo.setCoverImage(knowledge.getCoverImage());
        vo.setStatus(knowledge.getStatus());
        vo.setRejectReason(knowledge.getRejectReason());
        vo.setLikeCount(knowledge.getLikeCount());
        vo.setCollectCount(knowledge.getCollectCount());
        vo.setViewCount(knowledge.getViewCount());
        vo.setCreateTime(knowledge.getCreateTime());
        vo.setUpdateTime(knowledge.getUpdateTime());
        return vo;
    }
}

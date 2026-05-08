package com.anti.fraud.modules.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 知识内容VO（带审核信息）
 */
@Data
@Schema(description = "知识内容VO")
public class KnowledgeVO {

    @Schema(description = "知识ID")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "作者ID")
    private Long authorId;

    @Schema(description = "作者姓名")
    private String authorName;

    @Schema(description = "视频URL")
    private String videoUrl;

    @Schema(description = "视频时长")
    private Integer videoDuration;

    @Schema(description = "音频URL")
    private String audioUrl;

    @Schema(description = "音频时长")
    private Integer audioDuration;

    @Schema(description = "封面图片")
    private String coverImage;

    @Schema(description = "状态：0-草稿 1-待审核 2-已发布 3-已驳回")
    private Integer status;

    @Schema(description = "审核驳回原因")
    private String rejectReason;

    @Schema(description = "审核历史")
    private List<AuditHistoryVO> auditHistory;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "收藏数")
    private Integer collectCount;

    @Schema(description = "浏览数")
    private Integer viewCount;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

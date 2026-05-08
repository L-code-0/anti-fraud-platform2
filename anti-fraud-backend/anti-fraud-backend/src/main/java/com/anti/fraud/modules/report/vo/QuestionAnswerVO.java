package com.anti.fraud.modules.report.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 题目答案VO
 */
@Data
@Schema(description = "题目答案VO")
public class QuestionAnswerVO {

    @Schema(description = "题目ID")
    private Long questionId;

    @Schema(description = "题目内容")
    private String questionText;

    @Schema(description = "题目类型")
    private Integer questionType;

    @Schema(description = "用户答案")
    private String userAnswer;

    @Schema(description = "正确答案")
    private String correctAnswer;

    @Schema(description = "是否正确")
    private Boolean isCorrect;

    @Schema(description = "答案解析")
    private String analysis;

    @Schema(description = "所属知识点")
    private String knowledgePoint;
}

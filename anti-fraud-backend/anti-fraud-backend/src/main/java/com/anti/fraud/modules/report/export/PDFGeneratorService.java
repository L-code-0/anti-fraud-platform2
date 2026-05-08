package com.anti.fraud.modules.report.export;

import com.anti.fraud.modules.report.entity.TestRecord;
import com.anti.fraud.modules.report.vo.QuestionAnswerVO;
import com.anti.fraud.modules.report.vo.RecommendationVO;
import com.anti.fraud.modules.report.vo.WeaknessVO;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.BaseFont;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * PDF生成服务
 * 使用OpenPDF生成测试报告PDF
 */
@Service
@Slf4j
public class PDFGeneratorService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * 生成测试报告PDF
     */
    public byte[] generateTestReportPDF(TestRecord record,
                                        List<QuestionAnswerVO> answers,
                                        List<WeaknessVO> weaknesses,
                                        List<RecommendationVO> recommendations) {
        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // 添加样式
            BaseFont bfChinese = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
            BaseFont bfChineseBold = BaseFont.createFont("STHeitiSC-Medium", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);

            Font titleFont = new Font(bfChineseBold, 20, Font.BOLD);
            Font headerFont = new Font(bfChineseBold, 14, Font.BOLD);
            Font normalFont = new Font(bfChinese, 11, Font.NORMAL);
            Font smallFont = new Font(bfChinese, 9, Font.NORMAL);

            // 标题
            Paragraph title = new Paragraph("反诈知识测试报告", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // 基本信息
            Paragraph basicInfoHeader = new Paragraph("一、基本信息", headerFont);
            basicInfoHeader.setSpacingBefore(15);
            basicInfoHeader.setSpacingAfter(10);
            document.add(basicInfoHeader);

            document.add(new Paragraph("测试时间: " + (record.getSubmitTime() != null ?
                    record.getSubmitTime().format(DATE_FORMATTER) : "未知"), normalFont));
            document.add(new Paragraph("得分: " + record.getScore() + " / 100", normalFont));
            document.add(new Paragraph("用时: " + formatDuration(record.getTimeSpent()), normalFont));
            document.add(new Paragraph("正确率: " + (record.getTimeSpent() > 0 ?
                    String.format("%.1f%%", (double) record.getScore()) : "0%"), normalFont));

            // 答题详情
            if (answers != null && !answers.isEmpty()) {
                Paragraph answerHeader = new Paragraph("二、答题详情", headerFont);
                answerHeader.setSpacingBefore(20);
                answerHeader.setSpacingAfter(10);
                document.add(answerHeader);

                int questionNum = 1;
                for (QuestionAnswerVO answer : answers) {
                    Paragraph questionPara = new Paragraph();
                    questionPara.add(new Chunk("Q" + questionNum + ": ", new Font(bfChineseBold, 11, Font.BOLD)));
                    questionPara.add(new Chunk(answer.getQuestionText(), normalFont));
                    questionPara.setSpacingAfter(5);
                    document.add(questionPara);

                    // 用户答案
                    Font answerFont = answer.getIsCorrect() ?
                            new Font(bfChinese, 10, Font.NORMAL) :
                            new Font(bfChinese, 10, Font.NORMAL);
                    String userAnswerText = "您的答案: " + (answer.getUserAnswer() != null ? answer.getUserAnswer() : "未答");
                    if (!answer.getIsCorrect()) {
                        userAnswerText += " ✗";
                    }
                    document.add(new Paragraph(userAnswerText, answerFont));

                    // 正确答案
                    if (!answer.getIsCorrect()) {
                        String correctAnswerText = "正确答案: " + answer.getCorrectAnswer();
                        document.add(new Paragraph(correctAnswerText, new Font(bfChinese, 10, Font.NORMAL)));
                    }

                    // 答案解析
                    if (answer.getAnalysis() != null && !answer.getAnalysis().isEmpty()) {
                        document.add(new Paragraph("解析: " + answer.getAnalysis(), smallFont));
                    }

                    document.add(new Paragraph(" "));
                    questionNum++;
                }
            }

            // 薄弱点分析
            if (weaknesses != null && !weaknesses.isEmpty()) {
                Paragraph weaknessHeader = new Paragraph("三、薄弱点分析", headerFont);
                weaknessHeader.setSpacingBefore(20);
                weaknessHeader.setSpacingAfter(10);
                document.add(weaknessHeader);

                for (WeaknessVO weakness : weaknesses) {
                    Paragraph p = new Paragraph();
                    p.add(new Chunk("• " + weakness.getKnowledgePoint() + ": ", new Font(bfChineseBold, 10, Font.BOLD)));
                    p.add(new Chunk("错误率 " + String.format("%.1f%%", weakness.getErrorRate()), normalFont));
                    p.setSpacingAfter(5);
                    document.add(p);
                }
            }

            // 学习推荐
            if (recommendations != null && !recommendations.isEmpty()) {
                Paragraph recHeader = new Paragraph("四、学习推荐", headerFont);
                recHeader.setSpacingBefore(20);
                recHeader.setSpacingAfter(10);
                document.add(recHeader);

                for (int i = 0; i < recommendations.size(); i++) {
                    RecommendationVO rec = recommendations.get(i);
                    Paragraph p = new Paragraph((i + 1) + ". " + rec.getContentTitle(), normalFont);
                    p.setSpacingAfter(3);
                    document.add(p);
                    document.add(new Paragraph("   推荐理由: " + rec.getReason(), smallFont));
                    document.add(new Paragraph(" "));
                }
            }

            // 页脚
            Paragraph footer = new Paragraph();
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(30);
            footer.add(new Chunk("— 由高校反诈安全知识普及平台生成 —", smallFont));
            document.add(footer);

            document.close();
            log.info("PDF生成成功: recordId={}", record.getId());

        } catch (Exception e) {
            log.error("生成PDF失败: {}", e.getMessage(), e);
            throw new RuntimeException("PDF生成失败: " + e.getMessage());
        }

        return out.toByteArray();
    }

    /**
     * 格式化时长
     */
    private String formatDuration(Integer seconds) {
        if (seconds == null || seconds <= 0) {
            return "0分钟";
        }
        int minutes = seconds / 60;
        int secs = seconds % 60;
        if (minutes > 0) {
            return minutes + "分钟" + secs + "秒";
        }
        return secs + "秒";
    }
}

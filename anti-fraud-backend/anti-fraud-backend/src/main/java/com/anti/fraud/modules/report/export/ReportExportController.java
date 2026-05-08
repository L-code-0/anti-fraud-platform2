package com.anti.fraud.modules.report.export;

import com.anti.fraud.modules.report.entity.TestRecord;
import com.anti.fraud.modules.report.vo.QuestionAnswerVO;
import com.anti.fraud.modules.report.vo.RecommendationVO;
import com.anti.fraud.modules.report.vo.WeaknessVO;
import com.anti.fraud.modules.test.entity.Question;
import com.anti.fraud.modules.test.mapper.QuestionMapper;
import com.anti.fraud.modules.test.mapper.TestRecordMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 报告导出控制器
 */
@Tag(name = "报告导出", description = "导出测试报告为PDF")
@RestController
@RequestMapping("/api/report/export")
@RequiredArgsConstructor
@Slf4j
public class ReportExportController {

    private final PDFGeneratorService pdfService;
    private final TestRecordMapper testRecordMapper;
    private final QuestionMapper questionMapper;

    @Operation(summary = "导出测试报告PDF", description = "根据测试记录ID导出PDF报告")
    @GetMapping("/test/{recordId}")
    public void exportTestReport(
            @Parameter(description = "测试记录ID") @PathVariable Long recordId,
            HttpServletResponse response) {

        try {
            // 1. 查询测试记录
            TestRecord record = testRecordMapper.selectById(recordId);
            if (record == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("测试记录不存在");
                return;
            }

            // 2. 生成答题详情（简化版，实际应从答题记录表获取）
            List<QuestionAnswerVO> answers = generateMockAnswers(record);

            // 3. 生成薄弱点分析
            List<WeaknessVO> weaknesses = generateWeaknessAnalysis(answers);

            // 4. 生成学习推荐
            List<RecommendationVO> recommendations = generateRecommendations(weaknesses);

            // 5. 生成PDF
            byte[] pdfBytes = pdfService.generateTestReportPDF(record, answers, weaknesses, recommendations);

            // 6. 设置响应头
            String filename = "反诈知识测试报告_" + recordId + ".pdf";
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=\"" +
                    URLEncoder.encode(filename, StandardCharsets.UTF_8) + "\"");
            response.setContentLength(pdfBytes.length);

            // 7. 输出
            OutputStream out = response.getOutputStream();
            out.write(pdfBytes);
            out.flush();
            out.close();

            log.info("PDF导出成功: recordId={}", recordId);

        } catch (Exception e) {
            log.error("PDF导出失败: recordId={}, error={}", recordId, e.getMessage(), e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 生成答题详情（实际应从答题记录表获取）
     */
    private List<QuestionAnswerVO> generateMockAnswers(TestRecord record) {
        List<QuestionAnswerVO> answers = new ArrayList<>();
        
        // 查询该试卷的所有题目
        List<Question> questions = questionMapper.selectByPaperId(record.getPaperId());
        
        for (Question q : questions) {
            QuestionAnswerVO vo = new QuestionAnswerVO();
            vo.setQuestionId(q.getId());
            vo.setQuestionText(q.getContent());
            vo.setQuestionType(q.getType());
            vo.setCorrectAnswer(q.getCorrectAnswer());
            vo.setAnalysis(q.getAnalysis());
            vo.setKnowledgePoint(q.getCategory());
            // 模拟随机对错
            vo.setIsCorrect(Math.random() > 0.4);
            vo.setUserAnswer(vo.getIsCorrect() ? q.getCorrectAnswer() : "错误答案");
            answers.add(vo);
        }
        
        return answers;
    }

    /**
     * 生成薄弱点分析
     */
    private List<WeaknessVO> generateWeaknessAnalysis(List<QuestionAnswerVO> answers) {
        List<WeaknessVO> weaknesses = new ArrayList<>();
        
        // 按知识点分组统计
        java.util.Map<String, Integer[]> stats = new java.util.HashMap<>();
        for (QuestionAnswerVO answer : answers) {
            String knowledgePoint = answer.getKnowledgePoint() != null ? answer.getKnowledgePoint() : "其他";
            stats.computeIfAbsent(knowledgePoint, k -> new Integer[]{0, 0});
            stats.get(knowledgePoint)[1]++; // 总数
            if (!answer.getIsCorrect()) {
                stats.get(knowledgePoint)[0]++; // 错误数
            }
        }
        
        // 生成错误率高的薄弱点
        for (java.util.Map.Entry<String, Integer[]> entry : stats.entrySet()) {
            int errors = entry.getValue()[0];
            int total = entry.getValue()[1];
            double errorRate = total > 0 ? (double) errors / total * 100 : 0;
            
            if (errorRate > 20) { // 错误率超过20%视为薄弱点
                WeaknessVO w = new WeaknessVO();
                w.setKnowledgePoint(entry.getKey());
                w.setErrorCount(errors);
                w.setTotalCount(total);
                w.setErrorRate(errorRate);
                w.setSuggestion("建议加强" + entry.getKey() + "相关知识的学习");
                weaknesses.add(w);
            }
        }
        
        return weaknesses;
    }

    /**
     * 生成学习推荐
     */
    private List<RecommendationVO> generateRecommendations(List<WeaknessVO> weaknesses) {
        List<RecommendationVO> recommendations = new ArrayList<>();
        
        for (WeaknessVO w : weaknesses) {
            RecommendationVO r = new RecommendationVO();
            r.setContentId(w.getKnowledgePoint().hashCode() & 0x7FFFFFFFL);
            r.setContentTitle("反诈知识专题 - " + w.getKnowledgePoint());
            r.setReason(w.getSuggestion());
            r.setContentType("knowledge");
            recommendations.add(r);
        }
        
        // 确保至少有3条推荐
        if (recommendations.size() < 3) {
            String[] topics = {"冒充客服诈骗", "网络购物诈骗", "兼职刷单诈骗", "投资理财诈骗", "冒充公检法"};
            for (int i = recommendations.size(); i < 3 && i < topics.length; i++) {
                RecommendationVO r = new RecommendationVO();
                r.setContentId((long) (i + 100));
                r.setContentTitle("反诈知识专题 - " + topics[i]);
                r.setReason("建议系统学习该类型诈骗的识别和防范方法");
                r.setContentType("knowledge");
                recommendations.add(r);
            }
        }
        
        return recommendations;
    }
}

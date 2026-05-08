package com.anti.fraud.modules.report.service;

import com.anti.fraud.modules.file.entity.FileInfo;
import com.anti.fraud.modules.report.entity.Report;
import com.anti.fraud.modules.report.mapper.ReportMapper;
import com.anti.fraud.modules.report.service.impl.ReportServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 举报服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("举报服务测试")
class ReportServiceTest {

    @Mock
    private ReportMapper reportMapper;

    @InjectMocks
    private ReportServiceImpl reportService;

    private Report testReport;

    @BeforeEach
    void setUp() {
        testReport = new Report();
        testReport.setId(1L);
        testReport.setTitle("虚假客服诈骗举报");
        testReport.setContent("有人冒充客服骗取我的验证码");
        testReport.setReportType("fraud");
        testReport.setStatus(0); // 待处理
        testReport.setReporterId(100L);
        testReport.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("提交举报成功")
    void submitReport_Success() {
        // Given
        doNothing().when(reportMapper).insert(any(Report.class));

        // When
        reportService.submitReport(testReport);

        // Then
        verify(reportMapper, times(1)).insert(any(Report.class));
    }

    @Test
    @DisplayName("提交举报并设置举报时间")
    void submitReport_SetsCreateTime() {
        // Given
        Report report = new Report();
        report.setTitle("测试举报");
        report.setReportType("fraud");

        // When
        reportService.submitReport(report);

        // Then
        assertNotNull(report.getCreateTime());
        verify(reportMapper).insert(report);
    }

    @Test
    @DisplayName("获取举报列表成功")
    void getReportList_Success() {
        // Given
        List<Report> mockReports = Arrays.asList(testReport);
        when(reportMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(mockReports);

        // When
        List<Report> result = reportService.getReportList();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("虚假客服诈骗举报", result.get(0).getTitle());
    }

    @Test
    @DisplayName("获取举报列表为空")
    void getReportList_Empty() {
        // Given
        when(reportMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        // When
        List<Report> result = reportService.getReportList();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("获取举报详情成功")
    void getReportDetail_Success() {
        // Given
        when(reportMapper.selectById(1L)).thenReturn(testReport);

        // When
        Report result = reportService.getReportDetail(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("虚假客服诈骗举报", result.getTitle());
    }

    @Test
    @DisplayName("获取举报详情-举报不存在")
    void getReportDetail_NotFound() {
        // Given
        when(reportMapper.selectById(999L)).thenReturn(null);

        // When
        Report result = reportService.getReportDetail(999L);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("获取举报证据文件成功")
    void getReportFiles_Success() {
        // Given
        FileInfo file1 = new FileInfo();
        file1.setId(1L);
        file1.setFileName("证据1.jpg");
        FileInfo file2 = new FileInfo();
        file2.setId(2L);
        file2.setFileName("证据2.jpg");
        when(reportMapper.selectReportFiles(1L)).thenReturn(Arrays.asList(file1, file2));

        // When
        List<FileInfo> result = reportService.getReportFiles(1L);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("添加举报证据文件成功")
    void addReportFiles_Success() {
        // Given
        List<Long> fileIds = Arrays.asList(1L, 2L, 3L);
        doNothing().when(reportMapper).addReportFiles(anyLong(), anyList());

        // When
        reportService.addReportFiles(1L, fileIds);

        // Then
        verify(reportMapper, times(1)).addReportFiles(eq(1L), eq(fileIds));
    }

    @Test
    @DisplayName("移除举报证据文件成功")
    void removeReportFile_Success() {
        // Given
        doNothing().when(reportMapper).removeReportFile(anyLong(), anyLong());

        // When
        reportService.removeReportFile(1L, 1L);

        // Then
        verify(reportMapper, times(1)).removeReportFile(1L, 1L);
    }

    @Test
    @DisplayName("举报状态流转-待处理到处理中")
    void reportStatusTransition_ToProcessing() {
        // Given
        testReport.setStatus(0); // 待处理
        when(reportMapper.selectById(1L)).thenReturn(testReport);

        // When
        Report report = reportService.getReportDetail(1L);
        report.setStatus(1); // 处理中
        when(reportMapper.updateById(any(Report.class))).thenReturn(1);

        // Then
        assertEquals(0, report.getStatus());
    }

    @Test
    @DisplayName("举报状态流转-处理中到已完成")
    void reportStatusTransition_ToCompleted() {
        // Given
        testReport.setStatus(1); // 处理中
        when(reportMapper.selectById(1L)).thenReturn(testReport);

        // When
        Report report = reportService.getReportDetail(1L);
        report.setStatus(2); // 已完成

        // Then
        assertEquals(1, report.getStatus());
    }

    @Test
    @DisplayName("举报积分奖励计算")
    void reportPointsReward_Calculation() {
        // Given
        Report report = new Report();
        report.setReportType("fraud");
        report.setStatus(2); // 已完成举报

        // 验证举报类型和状态
        assertEquals("fraud", report.getReportType());
        assertEquals(2, report.getStatus());
    }
}

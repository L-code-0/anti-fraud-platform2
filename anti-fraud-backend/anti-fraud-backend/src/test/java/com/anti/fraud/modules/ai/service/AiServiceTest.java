package com.anti.fraud.modules.ai.service;

import com.anti.fraud.modules.ai.config.AiConfig;
import com.anti.fraud.modules.ai.service.impl.AiServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * AI服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AI服务测试")
class AiServiceTest {

    @Mock
    private AiConfig aiConfig;

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private ObjectMapper objectMapper;

    private AiServiceImpl aiService;

    @BeforeEach
    void setUp() {
        aiService = new AiServiceImpl(aiConfig, restTemplate, objectMapper);
    }

    @Test
    @DisplayName("生成文本-使用文心一言模型")
    void generateText_WithWenxinModel() {
        // Given
        String prompt = "请生成一段防诈骗知识介绍";
        String model = "wenxin:ernie-bot";
        when(aiConfig.getDefaultProvider()).thenReturn("wenxin");

        AiConfig.WenxinConfig wenxinConfig = new AiConfig.WenxinConfig();
        wenxinConfig.setModel("ernie-bot");
        wenxinConfig.setApiKey("test-api-key");
        wenxinConfig.setSecretKey("test-secret-key");
        when(aiConfig.getWenxin()).thenReturn(wenxinConfig);

        // 模拟HTTP响应
        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("result", "防诈骗知识对于每个人都至关重要...");

        when(restTemplate.postForObject(anyString(), any(), eq(String.class)))
                .thenReturn("{\"result\":\"防诈骗知识对于每个人都至关重要...\"}");

        // When
        String result = aiService.generateText(prompt, model, 0.7, 1000);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("生成文本-使用ChatGLM模型")
    void generateText_WithChatGLMModel() {
        // Given
        String prompt = "请生成一段防诈骗知识介绍";
        String model = "chatglm:glm-4";
        when(aiConfig.getDefaultProvider()).thenReturn("chatglm");

        AiConfig.ChatglmConfig chatglmConfig = new AiConfig.ChatglmConfig();
        chatglmConfig.setModel("glm-4");
        chatglmConfig.setApiKey("test-api-key");
        when(aiConfig.getChatglm()).thenReturn(chatglmConfig);

        when(restTemplate.postForObject(anyString(), any(), eq(String.class)))
                .thenReturn("防诈骗知识对于每个人都至关重要...");

        // When
        String result = aiService.generateText(prompt, model, 0.7, 1000);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("生成文本-不支持的模型")
    void generateText_UnsupportedModel() {
        // Given
        String prompt = "请生成一段防诈骗知识介绍";
        String model = "unsupported:model";

        // When
        String result = aiService.generateText(prompt, model, 0.7, 1000);

        // Then
        assertNotNull(result);
        assertTrue(result.contains("失败") || result.contains("不支持"));
    }

    @Test
    @DisplayName("生成文本-使用默认模型")
    void generateText_UseDefaultModel() {
        // Given
        String prompt = "请生成防诈骗知识";
        when(aiConfig.getDefaultProvider()).thenReturn("wenxin");

        AiConfig.WenxinConfig wenxinConfig = new AiConfig.WenxinConfig();
        wenxinConfig.setModel("ernie-bot");
        wenxinConfig.setApiKey("test-api-key");
        wenxinConfig.setSecretKey("test-secret-key");
        when(aiConfig.getWenxin()).thenReturn(wenxinConfig);

        when(restTemplate.postForObject(anyString(), any(), eq(String.class)))
                .thenReturn("防诈骗知识...");

        // When
        String result = aiService.generateText(prompt, null, 0.7, 1000);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("对话生成成功")
    void generateChat_Success() {
        // Given
        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> message1 = new HashMap<>();
        message1.put("role", "user");
        message1.put("content", "什么是电信诈骗？");
        messages.add(message1);

        String model = "wenxin:ernie-bot";
        when(aiConfig.getDefaultProvider()).thenReturn("wenxin");

        AiConfig.WenxinConfig wenxinConfig = new AiConfig.WenxinConfig();
        wenxinConfig.setModel("ernie-bot");
        wenxinConfig.setApiKey("test-api-key");
        wenxinConfig.setSecretKey("test-secret-key");
        when(aiConfig.getWenxin()).thenReturn(wenxinConfig);

        when(restTemplate.postForObject(anyString(), any(), eq(String.class)))
                .thenReturn("电信诈骗是指通过电话、网络和短信方式...");

        // When
        String result = aiService.generateChat(messages, model, 0.7, 1000);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("智能问答成功")
    void answerQuestion_Success() {
        // Given
        String question = "如何防范网络诈骗？";
        String context = "网络诈骗是一种常见的犯罪行为...";
        String model = "wenxin:ernie-bot";

        when(aiConfig.getDefaultProvider()).thenReturn("wenxin");
        AiConfig.WenxinConfig wenxinConfig = new AiConfig.WenxinConfig();
        wenxinConfig.setModel("ernie-bot");
        when(aiConfig.getWenxin()).thenReturn(wenxinConfig);

        when(restTemplate.postForObject(anyString(), any(), eq(String.class)))
                .thenReturn("防范网络诈骗的方法包括...");

        // When
        String result = aiService.answerQuestion(question, context, model);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("批量生成文本成功")
    void batchGenerateText_Success() {
        // Given
        List<String> prompts = Arrays.asList(
                "生成防诈骗提示1",
                "生成防诈骗提示2",
                "生成防诈骗提示3"
        );
        String model = "wenxin:ernie-bot";

        when(aiConfig.getDefaultProvider()).thenReturn("wenxin");
        AiConfig.WenxinConfig wenxinConfig = new AiConfig.WenxinConfig();
        wenxinConfig.setModel("ernie-bot");
        when(aiConfig.getWenxin()).thenReturn(wenxinConfig);

        when(restTemplate.postForObject(anyString(), any(), eq(String.class)))
                .thenReturn("生成的文本内容");

        // When
        List<String> results = aiService.batchGenerateText(prompts, model, 0.7, 500);

        // Then
        assertNotNull(results);
        assertEquals(3, results.size());
    }

    @Test
    @DisplayName("获取模型列表成功")
    void getModels_Success() {
        // Given
        AiConfig.WenxinConfig wenxinConfig = new AiConfig.WenxinConfig();
        wenxinConfig.setModel("ernie-bot");
        when(aiConfig.getWenxin()).thenReturn(wenxinConfig);

        AiConfig.ChatglmConfig chatglmConfig = new AiConfig.ChatglmConfig();
        chatglmConfig.setModel("glm-4");
        when(aiConfig.getChatglm()).thenReturn(chatglmConfig);

        // When
        List<String> models = aiService.getModels();

        // Then
        assertNotNull(models);
        assertFalse(models.isEmpty());
    }

    @Test
    @DisplayName("健康检查成功")
    void healthCheck_Success() {
        // Given
        String model = "wenxin:ernie-bot";
        when(aiConfig.getDefaultProvider()).thenReturn("wenxin");
        AiConfig.WenxinConfig wenxinConfig = new AiConfig.WenxinConfig();
        wenxinConfig.setModel("ernie-bot");
        when(aiConfig.getWenxin()).thenReturn(wenxinConfig);

        when(restTemplate.postForObject(anyString(), any(), eq(String.class)))
                .thenReturn("ok");

        // When
        boolean result = aiService.healthCheck(model);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("健康检查失败")
    void healthCheck_Failure() {
        // Given
        String model = "wenxin:ernie-bot";
        when(aiConfig.getDefaultProvider()).thenReturn("wenxin");
        AiConfig.WenxinConfig wenxinConfig = new AiConfig.WenxinConfig();
        wenxinConfig.setModel("ernie-bot");
        when(aiConfig.getWenxin()).thenReturn(wenxinConfig);

        when(restTemplate.postForObject(anyString(), any(), eq(String.class)))
                .thenThrow(new RuntimeException("API调用失败"));

        // When
        boolean result = aiService.healthCheck(model);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("设置默认模型")
    void setDefaultModel_Success() {
        // Given
        String model = "chatglm:glm-4";

        // When
        aiService.setDefaultModel(model);

        // Then
        assertEquals(model, aiService.getDefaultModel());
    }

    @Test
    @DisplayName("获取默认模型-使用配置")
    void getDefaultModel_UseConfig() {
        // Given
        when(aiConfig.getDefaultProvider()).thenReturn("wenxin");
        AiConfig.WenxinConfig wenxinConfig = new AiConfig.WenxinConfig();
        wenxinConfig.setModel("ernie-bot");
        when(aiConfig.getWenxin()).thenReturn(wenxinConfig);

        // When
        String result = aiService.getDefaultModel();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("wenxin"));
    }

    @Test
    @DisplayName("获取默认模型-无配置异常")
    void getDefaultModel_NoConfig() {
        // Given
        when(aiConfig.getDefaultProvider()).thenReturn("unknown");
        when(aiConfig.getWenxin()).thenReturn(null);
        when(aiConfig.getChatglm()).thenReturn(null);

        // When & Then
        assertThrows(IllegalStateException.class, () -> aiService.getDefaultModel());
    }
}

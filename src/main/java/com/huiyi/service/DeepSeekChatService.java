package com.huiyi.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * DeepSeek API 调用服务
 */
@Slf4j
@Service
public class DeepSeekChatService {

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.model}")
    private String model;

    @Value("${deepseek.base-url}")
    private String baseUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 基于上下文知识生成回答
     */
    public String chat(String question, List<String> contextChunks) {
        try {
            // 构建系统提示
            StringBuilder context = new StringBuilder();
            context.append("你是慧医数字医疗系统的智能助手。请基于以下知识库内容回答用户问题。\n");
            context.append("如果知识库中没有相关信息，请如实说'不确定'，不要编造。\n\n");
            context.append("【知识库内容】\n");
            for (int i = 0; i < contextChunks.size(); i++) {
                context.append("--- 参考资料 ").append(i + 1).append(" ---\n");
                context.append(contextChunks.get(i)).append("\n");
            }

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", model);
            body.put("temperature", 0.3);
            body.put("max_tokens", 2000);

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content", context.toString()));
            messages.add(Map.of("role", "user", "content", question));
            body.put("messages", messages);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            String url = baseUrl + "/v1/chat/completions";
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST, new HttpEntity<>(body, headers), String.class);

            JsonNode root = objectMapper.readTree(response.getBody());
            return root.path("choices").get(0).path("message").path("content").asText();
        } catch (Exception e) {
            log.error("DeepSeek API 调用失败", e);
            return "抱歉，AI 服务暂时不可用，请稍后重试。";
        }
    }
}

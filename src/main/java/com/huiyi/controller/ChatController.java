package com.huiyi.controller;

import com.huiyi.common.result.R;
import com.huiyi.dto.ChatRequest;
import com.huiyi.service.DeepSeekChatService;
import com.huiyi.service.KnowledgeBaseService;
import com.huiyi.service.VectorSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "智能问答")
@RestController
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private DeepSeekChatService deepSeekChatService;
    @Autowired
    private VectorSearchService vectorSearchService;
    @Autowired
    private KnowledgeBaseService knowledgeBaseService;

    @Operation(summary = "智能问答：输入问题，基于知识库生成回答")
    @PostMapping("/ask")
    public R<?> ask(@RequestBody ChatRequest request) {
        String question = request.getQuestion();
        if (question == null || question.isBlank()) {
            return R.fail("问题不能为空");
        }

        // 1. 向量检索 top-5 相关知识
        List<VectorSearchService.SearchResult> results = vectorSearchService.search(question, 5);
        List<String> contextChunks = results.stream()
                .map(VectorSearchService.SearchResult::text)
                .collect(Collectors.toList());

        // 如果没有匹配结果，也交给 AI（会回复不确定）
        if (contextChunks.isEmpty()) {
            contextChunks.add("知识库中暂无相关信息");
        }

        // 2. 调用 DeepSeek 生成回答
        String answer = deepSeekChatService.chat(question, contextChunks);

        // 3. 构建返回结果（含引用来源）
        Map<String, Object> result = new HashMap<>();
        result.put("question", question);
        result.put("answer", answer);
        result.put("sources", results.stream()
                .map(r -> Map.of("text", r.text(), "source", r.source(), "score", String.format("%.2f", r.score())))
                .collect(Collectors.toList()));

        return R.ok(result);
    }
}

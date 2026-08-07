package com.huiyi.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 向量搜索服务：基于 Redis 存储 TF-IDF 向量，支持余弦相似度检索
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VectorSearchService {

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String VEC_PREFIX = "kb:vec:";    // 向量
    private static final String TEXT_PREFIX = "kb:text:";   // 原文
    private static final String META_PREFIX = "kb:meta:";   // 来源元数据
    private static final String DOCS_KEY = "kb:doc_ids";     // 所有文档 ID 列表

    private TfIdfVectorizer vectorizer;

    public void setVectorizer(TfIdfVectorizer vectorizer) {
        this.vectorizer = vectorizer;
    }

    /**
     * 存储一个文档块：原文 + 向量 + 元数据
     */
    public void store(int docId, String text, String source, Map<Integer, Double> vector) {
        try {
            redis.opsForValue().set(TEXT_PREFIX + docId, text);
            redis.opsForValue().set(META_PREFIX + docId, source);
            redis.opsForValue().set(VEC_PREFIX + docId, objectMapper.writeValueAsString(vector));
            redis.opsForSet().add(DOCS_KEY, String.valueOf(docId));
        } catch (JsonProcessingException e) {
            log.error("向量序列化失败", e);
        }
    }

    /**
     * 检索 topK 最相关文档
     */
    public List<SearchResult> search(String query, int topK) {
        if (vectorizer == null) return List.of();

        Map<Integer, Double> queryVec = vectorizer.transform(query);
        if (queryVec.isEmpty()) return List.of();

        // 获取所有文档 ID
        Set<String> docIds = redis.opsForSet().members(DOCS_KEY);
        if (docIds == null || docIds.isEmpty()) return List.of();

        // 计算余弦相似度
        List<SearchResult> results = new ArrayList<>();
        for (String idStr : docIds) {
            try {
                String vecJson = redis.opsForValue().get(VEC_PREFIX + idStr);
                if (vecJson == null) continue;
                Map<Integer, Double> docVec = objectMapper.readValue(
                        vecJson, new TypeReference<Map<Integer, Double>>() {});
                double score = vectorizer.cosineSimilarity(queryVec, docVec);
                if (score > 0.05) { // 最小相似度阈值
                    String text = redis.opsForValue().get(TEXT_PREFIX + idStr);
                    String source = redis.opsForValue().get(META_PREFIX + idStr);
                    results.add(new SearchResult(Integer.parseInt(idStr), text, source, score));
                }
            } catch (Exception e) {
                log.warn("计算相似度失败: id={}", idStr, e);
            }
        }

        // 按分数降序排列，取 topK
        return results.stream()
                .sorted((a, b) -> Double.compare(b.score, a.score))
                .limit(topK)
                .collect(Collectors.toList());
    }

    /**
     * 清空所有知识库数据
     */
    public void clear() {
        Set<String> keys = redis.keys("kb:*");
        if (keys != null && !keys.isEmpty()) {
            redis.delete(keys);
        }
    }

    public record SearchResult(int docId, String text, String source, double score) {}
}

package com.huiyi.service;

import java.util.*;

/**
 * TF-IDF 向量化器：将中文文本转为稀疏向量，支持余弦相似度搜索
 */
public class TfIdfVectorizer {

    private Map<String, Integer> vocab;   // 词 -> 索引
    private Map<String, Double> idf;      // 词 -> IDF
    private int vocabSize;

    private static final Set<String> STOP_WORDS = Set.of(
            "的", "了", "在", "是", "我", "有", "和", "就", "不", "人", "都", "一",
            "一个", "上", "也", "很", "到", "说", "要", "去", "你", "会", "着",
            "没有", "看", "好", "自己", "这", "他", "她", "它", "们", "那", "些",
            "所", "为", "所以", "因为", "但是", "然而", "而且", "可以", "这个",
            "如果", "还是", "就是", "什么", "怎么", "哪个", "吗", "啊", "呢", "吧",
            "与", "及", "或", "之", "其", "该", "已", "将", "被", "把",
            "从", "对", "以", "向", "让", "用", "做", "进行", "通过", "包括",
            "(", ")", "（", "）", "、", "，", "。", "；", "：", "！", "？", "\"", "'"
    );

    public void fit(List<String> documents) {
        // 1. 分词 + 统计 DF
        Map<String, Integer> df = new LinkedHashMap<>();
        List<List<String>> tokenizedDocs = new ArrayList<>();
        for (String doc : documents) {
            List<String> tokens = tokenize(doc);
            tokenizedDocs.add(tokens);
            Set<String> unique = new LinkedHashSet<>(tokens);
            for (String token : unique) {
                df.merge(token, 1, Integer::sum);
            }
        }

        // 2. 构建词表（按 DF 降序，取前 5000 个词）
        vocab = new LinkedHashMap<>();
        df.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(5000)
                .forEach(e -> vocab.put(e.getKey(), vocab.size()));
        vocabSize = vocab.size();

        // 3. 计算 IDF
        int N = documents.size();
        idf = new LinkedHashMap<>();
        for (String token : vocab.keySet()) {
            int d = df.getOrDefault(token, 1);
            idf.put(token, Math.log((N + 1.0) / (d + 1.0)) + 1.0);
        }
    }

    /**
     * 将文本转为 TF-IDF 稀疏向量（只存非零维度）
     */
    public Map<Integer, Double> transform(String text) {
        List<String> tokens = tokenize(text);
        Map<String, Integer> tf = new LinkedHashMap<>();
        for (String t : tokens) tf.merge(t, 1, Integer::sum);

        Map<Integer, Double> vec = new LinkedHashMap<>();
        double norm = 0;
        for (Map.Entry<String, Integer> e : tf.entrySet()) {
            Integer idx = vocab.get(e.getKey());
            if (idx == null) continue;
            double tfidf = (1.0 + Math.log(e.getValue())) * idf.getOrDefault(e.getKey(), 0.0);
            vec.put(idx, tfidf);
            norm += tfidf * tfidf;
        }
        // L2 归一化
        norm = Math.sqrt(norm);
        if (norm > 0) {
            for (Map.Entry<Integer, Double> e : vec.entrySet()) {
                e.setValue(e.getValue() / norm);
            }
        }
        return vec;
    }

    /**
     * 余弦相似度
     */
    public double cosineSimilarity(Map<Integer, Double> v1, Map<Integer, Double> v2) {
        double dot = 0;
        for (Map.Entry<Integer, Double> e : v1.entrySet()) {
            Double v = v2.get(e.getKey());
            if (v != null) dot += e.getValue() * v;
        }
        return dot; // 向量已 L2 归一化，点积即余弦
    }

    public int getVocabSize() { return vocabSize; }

    private List<String> tokenize(String text) {
        if (text == null || text.isEmpty()) return List.of();
        List<String> result = new ArrayList<>();
        int i = 0;
        while (i < text.length()) {
            int cp = text.codePointAt(i);
            int charCount = Character.charCount(cp);
            if (Character.UnicodeScript.of(cp) == Character.UnicodeScript.HAN) {
                // 中文单字
                String s = text.substring(i, i + charCount);
                if (!STOP_WORDS.contains(s)) result.add(s);
            } else if (Character.isLetterOrDigit(cp)) {
                // 英文/数字连续作为词
                int j = i;
                while (j < text.length()) {
                    int cp2 = text.codePointAt(j);
                    if (Character.isLetterOrDigit(cp2)) {
                        j += Character.charCount(cp2);
                    } else break;
                }
                result.add(text.substring(i, j).toLowerCase());
                i = j;
                continue;
            }
            i += charCount;
        }
        return result;
    }
}

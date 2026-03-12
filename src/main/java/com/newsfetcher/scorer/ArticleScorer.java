package com.newsfetcher.scorer;

import com.newsfetcher.fetcher.NewsFetcher.NewsItem;

import java.util.*;

public class ArticleScorer {

    public record ScoredArticle(NewsItem item, int score, List<String> matchedTopics) {}

    // Topic keyword groups — checked against title + article content
    private static final Map<String, String[]> TOPIC_KEYWORDS = new LinkedHashMap<>();
    private static final Map<String, Integer> TOPIC_SCORES = new LinkedHashMap<>();

    static {
        // Higher score = higher priority topic
        TOPIC_KEYWORDS.put("台灣殯葬",   new String[]{"台灣殯葬", "taiwan funeral", "台灣喪禮"});
        TOPIC_KEYWORDS.put("中國殯葬",   new String[]{"中國殯葬", "china funeral", "大陸殯葬", "中国殡葬"});
        TOPIC_KEYWORDS.put("互動科技",   new String[]{"互動科技", "interaction technology", "人工智慧", "ai ", "ar ", "vr ", "數位", "digital", "智慧科技", "科技殯葬"});
        TOPIC_KEYWORDS.put("長照醫療",   new String[]{"長照", "healthcare", "醫療", "健康", "護理", "照護", "long-term care"});
        TOPIC_KEYWORDS.put("殯葬",       new String[]{"殯葬", "殯儀館", "喪禮", "funeral", "告別式", "火葬", "墓地", "骨灰", "靈堂", "殡葬", "殡仪馆"});
        TOPIC_KEYWORDS.put("長者銀髮",   new String[]{"長者", "銀髮", "高齡", "elder", "elderly", "老年", "老人", "aging"});
        TOPIC_KEYWORDS.put("飯店",       new String[]{"飯店", "酒店", "hotel", "住宿", "旅館"});
        TOPIC_KEYWORDS.put("旅遊觀光",   new String[]{"旅遊", "觀光", "tourism", "travel", "旅行"});
        TOPIC_KEYWORDS.put("高端",       new String[]{"高端", "high-end", "豪華", "luxury", "頂級", "高級"});
        TOPIC_KEYWORDS.put("家庭",       new String[]{"家庭", "family", "家屬", "親屬"});

        TOPIC_SCORES.put("台灣殯葬",  25);
        TOPIC_SCORES.put("中國殯葬",  25);
        TOPIC_SCORES.put("互動科技",  20);
        TOPIC_SCORES.put("長照醫療",  20);
        TOPIC_SCORES.put("殯葬",      15);
        TOPIC_SCORES.put("長者銀髮",  15);
        TOPIC_SCORES.put("飯店",      15);
        TOPIC_SCORES.put("旅遊觀光",  15);
        TOPIC_SCORES.put("高端",      10);
        TOPIC_SCORES.put("家庭",      10);
    }

    // Score a single article against title + content
    public static ScoredArticle score(NewsItem item, String content) {
        String text = (item.title() + " " + content).toLowerCase();

        List<String> matched = new ArrayList<>();
        int total = 0;

        for (Map.Entry<String, String[]> entry : TOPIC_KEYWORDS.entrySet()) {
            String topic = entry.getKey();
            for (String keyword : entry.getValue()) {
                if (text.contains(keyword.toLowerCase())) {
                    matched.add(topic);
                    total += TOPIC_SCORES.get(topic);
                    break; // only count each topic once
                }
            }
        }

        // Multi-topic bonus: +5 per extra matched topic beyond first, max +15
        if (matched.size() > 1) {
            total += Math.min((matched.size() - 1) * 5, 15);
        }

        return new ScoredArticle(item, total, matched);
    }

    // Sort a list of ScoredArticles highest score first
    public static List<ScoredArticle> rank(List<ScoredArticle> scored) {
        scored.sort((a, b) -> Integer.compare(b.score(), a.score()));
        return scored;
    }
}

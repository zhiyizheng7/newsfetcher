package com.newsfetcher;

import com.newsfetcher.bot.TelegramBot;
import com.newsfetcher.config.Config;
import com.newsfetcher.fetcher.NewsFetcher;
import com.newsfetcher.fetcher.WebCrawler;
import com.newsfetcher.scorer.ArticleScorer;
import com.newsfetcher.summarizer.Summarizer;
import org.jsoup.Jsoup;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Main {

    private static final int TOP_N = 5;

    public static void main(String[] args) {
        System.out.println("Starting Daily News Fetcher...");

        NewsFetcher fetcher = new NewsFetcher();
        WebCrawler crawler = new WebCrawler();
        Summarizer summarizer = new Summarizer();
        TelegramBot bot = new TelegramBot();

        // Step 1: Fetch all headlines (deduplicate by URL)
        var allNews = fetcher.fetchAll().stream()
                .collect(java.util.stream.Collectors.toMap(
                        item -> item.url(),
                        item -> item,
                        (existing, dupe) -> existing,
                        java.util.LinkedHashMap::new))
                .values().stream().toList();
        System.out.println("Total unique articles: " + allNews.size());

        // Step 2: Crawl + score each article
        Map<String, String> contentCache = new LinkedHashMap<>();
        List<ArticleScorer.ScoredArticle> scored = new ArrayList<>();

        for (var item : allNews) {
            System.out.println("Crawling: " + item.url());
            String text = crawler.fetchArticleText(item.url());
            if (text.isBlank()) {
                System.out.println("  → Crawl empty, using RSS description as fallback");
                text = Jsoup.parse(item.description()).text();
            }
            contentCache.put(item.url(), text);
            scored.add(ArticleScorer.score(item, text));
        }

        // Step 3: Rank by score, log results
        List<ArticleScorer.ScoredArticle> ranked = ArticleScorer.rank(scored);
        System.out.println("\n--- Article Scores ---");
        for (var s : ranked) {
            System.out.printf("Score %3d | Topics: %-30s | %s%n",
                    s.score(), s.matchedTopics(), s.item().title());
        }

        // Step 4: Generate AI headline for top N, group by topic
        Map<String, List<ArticleData>> byTopic = new LinkedHashMap<>();
        for (Config.Topic topic : Config.ACTIVE_TOPICS) {
            byTopic.put(topic.displayName, new ArrayList<>());
        }

        for (var s : ranked.subList(0, Math.min(TOP_N, ranked.size()))) {
            var item = s.item();
            String text = contentCache.get(item.url());

            System.out.println("Generating headline: " + item.title());
            String aiHeadline = summarizer.generateHeadline(text, item.topic());
            String displayTitle = (aiHeadline != null && !aiHeadline.isBlank()) ? aiHeadline : item.title();

            byTopic.computeIfAbsent(item.topic(), k -> new ArrayList<>())
                   .add(new ArticleData(displayTitle, item.url()));
        }

        // Build digest message
        String date = LocalDate.now(ZoneId.of("Asia/Taipei"))
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        StringBuilder sb = new StringBuilder();
        sb.append("📰 每日新聞摘要 ").append(date).append("\n\n");

        for (var entry : byTopic.entrySet()) {
            if (entry.getValue().isEmpty()) continue;

            sb.append("━━━━━━━━━━━━━━━\n");
            sb.append("📌 ").append(entry.getKey()).append("\n\n");

            int i = 1;
            for (var article : entry.getValue()) {
                sb.append(i++).append(". <a href=\"").append(article.url()).append("\">")
                  .append(article.title()).append("</a>\n\n");
            }
        }

        String message = sb.toString().trim();
        System.out.println("\n--- Digest Preview ---\n" + message);

        bot.send(message);
        System.out.println("Done.");
    }

    record ArticleData(String title, String url) {}
}

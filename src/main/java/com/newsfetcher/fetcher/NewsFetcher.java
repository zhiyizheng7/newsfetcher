package com.newsfetcher.fetcher;

import com.newsfetcher.config.Config;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;

import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class NewsFetcher {

    // Google News RSS base URL
    private static final String GOOGLE_NEWS_RSS =
            "https://news.google.com/rss/search?q=%s&hl=zh-TW&gl=TW&ceid=TW:zh-Hant";

    public record NewsItem(String title, String url, String topic, String description) {}

    public List<NewsItem> fetchForTopic(Config.Topic topic) {
        List<NewsItem> results = new ArrayList<>();

        String query = topic.regionModifier.isBlank()
                ? topic.keywords[0]
                : topic.keywords[0] + " " + topic.regionModifier;
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String rssUrl = String.format(GOOGLE_NEWS_RSS, encodedQuery);

        try {
            SyndFeedInput input = new SyndFeedInput();
            SyndFeed feed = input.build(new XmlReader(new URL(rssUrl)));
            List<SyndEntry> entries = feed.getEntries();

            for (int i = 0; i < Math.min(Config.NEWS_PER_TOPIC, entries.size()); i++) {
                SyndEntry entry = entries.get(i);
                String title = entry.getTitle();
                String descriptionHtml = entry.getDescription() != null
                        ? entry.getDescription().getValue() : "";
                // Google News RSS embeds the actual article URL in the description HTML
                String url = extractActualUrl(descriptionHtml);
                if (url == null) url = entry.getLink();
                results.add(new NewsItem(title, url, topic.displayName, descriptionHtml));
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch RSS for topic [" + topic.displayName + "]: " + e.getMessage());
        }

        return results;
    }

    /** Extracts the first non-Google href from Google News RSS description HTML. */
    private String extractActualUrl(String descriptionHtml) {
        if (descriptionHtml == null || descriptionHtml.isBlank()) return null;
        try {
            Element a = Jsoup.parse(descriptionHtml).selectFirst("a[href]");
            if (a != null) {
                String href = a.attr("href");
                if (!href.isBlank() && !href.contains("google.com")) return href;
            }
        } catch (Exception ignored) {}
        return null;
    }

    public List<NewsItem> fetchAll() {
        List<NewsItem> all = new ArrayList<>();
        for (Config.Topic topic : Config.ACTIVE_TOPICS) {
            List<NewsItem> items = fetchForTopic(topic);
            all.addAll(items);
            System.out.println("Fetched " + items.size() + " articles for: " + topic.displayName);
        }
        return all;
    }
}

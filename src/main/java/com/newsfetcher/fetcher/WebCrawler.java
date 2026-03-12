package com.newsfetcher.fetcher;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.Random;

public class WebCrawler {

    private static final int TIMEOUT_MS = 10_000;
    private static final int MAX_CHARS = 3000;
    private static final Random RANDOM = new Random();

    private static final String USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
        "(KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36";

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .followRedirects(true)
            .build();

    // CSS selectors for article body content (tried in order)
    private static final String[] CONTENT_SELECTORS = {
        "article",
        "[role=main]",
        ".article-body",
        ".article-content",
        ".article-wrap",
        ".article-detail",
        ".post-content",
        ".entry-content",
        ".content-article",
        ".news-content",
        ".detail-content",
        ".inner-content",
        "#article-content",
        "#article-body",
        "#news-content",
        "main",
    };

    // Resolve Google News redirect URLs to the actual article URL
    private String resolveGoogleNewsUrl(String url) {
        if (!url.contains("news.google.com")) return url;

        try {
            Request req = new Request.Builder()
                    .url(url)
                    .header("User-Agent", USER_AGENT)
                    .build();

            try (Response resp = httpClient.newCall(req).execute()) {
                String finalUrl = resp.request().url().toString();

                // HTTP redirect resolved — done
                if (!finalUrl.contains("google.com")) return finalUrl;

                // JS redirect case: parse the HTML Google serves for the actual link
                if (resp.body() != null) {
                    Document doc = Jsoup.parse(resp.body().string());
                    // Google embeds the target in an <a jsname="tljFtd">
                    Element link = doc.selectFirst("a[jsname=tljFtd]");
                    if (link != null) return link.absUrl("href");
                    // Fallback: meta refresh
                    Element meta = doc.selectFirst("meta[http-equiv=refresh]");
                    if (meta != null) {
                        String content = meta.attr("content");
                        int idx = content.toLowerCase().indexOf("url=");
                        if (idx >= 0) return content.substring(idx + 4);
                    }
                }
                return finalUrl;
            }
        } catch (Exception e) {
            System.err.println("Failed to resolve Google News URL: " + e.getMessage());
            return url;
        }
    }

    public String fetchArticleText(String url) {
        try {
            String resolvedUrl = resolveGoogleNewsUrl(url);
            if (!resolvedUrl.equals(url)) {
                System.out.println("  → Resolved to: " + resolvedUrl);
            }

            // Random delay 2-5s to avoid rate limiting
            Thread.sleep(2000 + RANDOM.nextInt(3000));

            Document doc = Jsoup.connect(resolvedUrl)
                    .userAgent(USER_AGENT)
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                    .header("Accept-Language", "zh-TW,zh;q=0.9,en;q=0.8")
                    .header("Referer", "https://www.google.com/")
                    .timeout(TIMEOUT_MS)
                    .followRedirects(true)
                    .get();

            // Try known article selectors first
            for (String selector : CONTENT_SELECTORS) {
                Element el = doc.selectFirst(selector);
                if (el != null) {
                    String text = el.text().trim();
                    if (text.length() > 200) {
                        return truncate(text);
                    }
                }
            }

            // Fallback: collect all <p> tags
            Elements paragraphs = doc.select("p");
            StringBuilder sb = new StringBuilder();
            for (Element p : paragraphs) {
                String text = p.text().trim();
                if (text.length() > 40) {
                    sb.append(text).append("\n");
                }
            }

            return truncate(sb.toString().trim());

        } catch (Exception e) {
            System.err.println("Failed to crawl [" + url + "]: " + e.getMessage());
            return "";
        }
    }

    private String truncate(String text) {
        if (text.length() <= MAX_CHARS) return text;
        return text.substring(0, MAX_CHARS) + "...";
    }
}

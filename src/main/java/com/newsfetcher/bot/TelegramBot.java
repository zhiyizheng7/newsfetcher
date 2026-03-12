package com.newsfetcher.bot;

import com.newsfetcher.config.Config;
import okhttp3.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class TelegramBot {

    private static final String API_URL =
            "https://api.telegram.org/bot%s/sendMessage?chat_id=%s&text=%s&parse_mode=HTML&disable_web_page_preview=true";

    private static final int MAX_LENGTH = 4096;

    private final OkHttpClient client = new OkHttpClient();

    public void send(String message) {
        List<String> chunks = split(message);
        System.out.println("Sending " + chunks.size() + " Telegram message(s).");
        for (String chunk : chunks) {
            sendChunk(chunk);
        }
    }

    private void sendChunk(String message) {
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8);
        String url = String.format(API_URL,
                Config.TELEGRAM_BOT_TOKEN,
                Config.TELEGRAM_CHAT_ID,
                encoded);

        Request request = new Request.Builder().url(url).get().build();

        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                System.out.println("Telegram message sent successfully.");
            } else {
                System.err.println("Telegram send failed: " + response.code() + " " + response.message());
            }
        } catch (Exception e) {
            System.err.println("Telegram error: " + e.getMessage());
        }
    }

    // Split message into chunks ≤ MAX_LENGTH, breaking at newline boundaries
    private List<String> split(String message) {
        List<String> chunks = new ArrayList<>();
        String[] lines = message.split("\n", -1);
        StringBuilder current = new StringBuilder();

        for (String line : lines) {
            // +1 for the newline we'll append
            if (current.length() + line.length() + 1 > MAX_LENGTH) {
                if (!current.isEmpty()) {
                    chunks.add(current.toString().trim());
                    current = new StringBuilder();
                }
                // Single line longer than limit — hard cut
                if (line.length() > MAX_LENGTH) {
                    chunks.add(line.substring(0, MAX_LENGTH));
                    line = line.substring(MAX_LENGTH);
                }
            }
            current.append(line).append("\n");
        }

        if (!current.isEmpty()) {
            chunks.add(current.toString().trim());
        }
        return chunks;
    }
}

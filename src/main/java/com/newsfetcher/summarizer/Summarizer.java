package com.newsfetcher.summarizer;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.newsfetcher.config.Config;
import okhttp3.*;

public class Summarizer {

    private static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new Gson();

    public String generateHeadline(String articleText, String topicName) {
        if (articleText == null || articleText.isBlank()) {
            return null;
        }

        String prompt = """
                你是新聞標題編輯。請根據以下新聞內容，用繁體中文寫一句讓人一看就懂內容的標題（不超過30字，不要加引號或標點符號結尾）。
                只回覆標題本身，不要其他說明。

                主題分類：%s
                新聞內容：
                %s
                """.formatted(topicName, articleText);

        JsonObject part = new JsonObject();
        part.addProperty("text", prompt);
        JsonArray parts = new JsonArray();
        parts.add(part);
        JsonObject content = new JsonObject();
        content.add("parts", parts);
        JsonArray contents = new JsonArray();
        contents.add(content);
        JsonObject genConfig = new JsonObject();
        genConfig.addProperty("maxOutputTokens", 100);
        JsonObject body = new JsonObject();
        body.add("contents", contents);
        body.add("generationConfig", genConfig);

        Request request = new Request.Builder()
                .url(API_URL + Config.GEMINI_API_KEY)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(gson.toJson(body), JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                String errBody = response.body() != null ? response.body().string() : "(no body)";
                System.err.println("Gemini API error: " + response.code() + " → " + errBody);
                return null;
            }

            String responseBody = response.body().string();
            JsonObject json = gson.fromJson(responseBody, JsonObject.class);
            return json.getAsJsonArray("candidates")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("content")
                    .getAsJsonArray("parts")
                    .get(0).getAsJsonObject()
                    .get("text").getAsString().trim();

        } catch (Exception e) {
            System.err.println("Summarizer error: " + e.getMessage());
            return null;
        }
    }
}

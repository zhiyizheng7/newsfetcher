package com.newsfetcher.config;

import io.github.cdimascio.dotenv.Dotenv;

import java.util.Arrays;
import java.util.List;

public class Config {

    private static final Dotenv dotenv = Dotenv.load();

    // API Keys
    public static final String GEMINI_API_KEY = dotenv.get("GEMINI_API_KEY");
    public static final String TELEGRAM_BOT_TOKEN = dotenv.get("TELEGRAM_BOT_TOKEN");
    public static final String TELEGRAM_CHAT_ID = dotenv.get("TELEGRAM_CHAT_ID");

    // News settings
    public static final int NEWS_PER_TOPIC = 2;
    public static final String LANGUAGE = "zh-TW";
    public static final String FOCUS_REGION = "China";

    // Topics with their Chinese display names and search keywords
    public enum Topic {
        FUNERAL         ("殯葬業",       new String[]{"殯葬", "喪禮", "funeral"},                    "中國 OR 台灣"),
        FUNERAL_INDUSTRY("殯葬產業",     new String[]{"殯葬產業", "殯葬市場", "funeral industry"},    "中國 OR 台灣"),
        ELDERLY_HEALTHCARE("長照與銀髮健康", new String[]{"長照", "銀髮族", "高齡", "elderly care"},  "台灣"),
        TOURISM         ("旅遊業",       new String[]{"旅遊", "觀光", "tourism"},                     ""),
        HOTEL_INDUSTRY  ("飯店業",       new String[]{"飯店", "住宿", "hotel industry"},              "");

        public final String displayName;
        public final String[] keywords;
        public final String regionModifier;

        Topic(String displayName, String[] keywords, String regionModifier) {
            this.displayName = displayName;
            this.keywords = keywords;
            this.regionModifier = regionModifier;
        }
    }

    public static final List<Topic> ACTIVE_TOPICS = Arrays.asList(Topic.values());
}

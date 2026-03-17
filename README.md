# Daily News Fetcher

A personal daily news digest bot that delivers curated news to Telegram every morning.

## Project Overview

Automatically fetches news from multiple sources, summarizes them in Traditional Chinese, and sends a morning digest via Telegram at 8am (GMT+8) — whenever your PC is on.

---

## Requirements

### Topics (Extensible)

| Topic | Focus |
|-------|-------|
| Funeral | 殯葬服務、喪禮 |
| Funeral Industry | 殯葬產業、市場趨勢 |
| Elderly & Healthcare | 長照、銀髮族、高齡化政策、安養院 |
| Tourism | 旅遊業、觀光 |
| Hotel Industry | 飯店業、住宿產業 |

*(more topics can be added anytime)*

### Focus Area
- China news is a priority for all topics

### News Per Topic
- 2 articles per topic

---

## Delivery

| Item | Detail |
|------|--------|
| Platform | Telegram Bot |
| Schedule | Daily 8am GMT+8 (runs when PC is on) |
| Language | Traditional Chinese |
| Format | Headline + short summary |

---

## Tech Stack

| Layer | Tool |
|-------|------|
| Language | Java |
| Build Tool | Maven |
| News Fetching | Google News RSS + Web Crawler |
| Summarization | Claude API (Haiku) |
| Delivery | Telegram Bot (TelegramBots library) |
| Scheduling | cron (Ubuntu / WSL) |
| Hosting | Local PC (WSL on Windows) |

---

## News Sources Per Topic

### Funeral & Funeral Industry
| Site | Language | Focus |
|------|----------|-------|
| chinanews.com.cn | 簡中 | China funeral industry news |
| udn.com | 繁中 | Taiwan funeral / society news |
| funeralwise.com | English | Global funeral industry |

### Elderly & Healthcare
| Site | Language | Focus |
|------|----------|-------|
| ltcpa.org.tw | 繁中 | Taiwan long-term care |
| chinanews.com.cn | 簡中 | China elderly care policy |
| agingcare.com | English | Global elder care news |

### Tourism & Hotel Industry
| Site | Language | Focus |
|------|----------|-------|
| chinanews.com.cn | 簡中 | China tourism & hotel news |
| ttg.com.tw | 繁中 | Taiwan travel trade news |
| hospitalitynet.org | English | Global hotel industry |

---

## Architecture

```
cron (8am)
    │
    ▼
Main.java
    │
    ▼
NewsFetcher.java
  ├── Google News RSS (per topic)
  └── WebCrawler.java (fetch full article from each URL)
    │
    ▼
Summarizer.java
  └── Claude API (Haiku)
      - Translate to Traditional Chinese
      - Summarize headline + short summary
    │
    ▼
TelegramBot.java
  └── Send digest to your chat
```

## Telegram Message Format

```
📰 每日新聞摘要 2026-03-04

🏥 長照與銀髮健康
1. [標題] ...
   摘要：...
   🔗 來源連結

2. [標題] ...
   摘要：...
   🔗 來源連結

⚰️ 殯葬業
1. ...
...
```
<img width="870" height="1882" alt="image" src="https://github.com/user-attachments/assets/075f5fc8-36a4-4614-badf-1398e6d396f3" />

---

## How It Works

1. Cron triggers the Java app at 8am GMT+8
2. App fetches top 2 news articles per topic via Google News RSS
3. Web crawler fetches full article content from each URL
4. Claude API (Haiku) summarizes and translates each article to Traditional Chinese
5. Telegram bot sends the full digest to your chat

---

## Project Structure (Planned)

```
news-fetcher/
├── README.md
├── pom.xml                            # Maven config & dependencies
└── src/
    └── main/
        └── java/
            └── com/newsfetcher/
                ├── Main.java              # Entry point
                ├── config/
                │   └── Config.java        # Topics, API keys, settings
                ├── fetcher/
                │   ├── NewsFetcher.java    # Google News RSS logic
                │   └── WebCrawler.java     # Full article crawler
                ├── summarizer/
                │   └── Summarizer.java    # Claude API summarization
                └── bot/
                    └── TelegramBot.java   # Telegram bot delivery
```

---

## Configuration (Planned)

```java
// Config.java
public class Config {
    public static final List<String> TOPICS = Arrays.asList(
        "funeral",
        "funeral industry",
        "elderly healthcare",
        "tourism",
        "hotel industry"
    );

    public static final String FOCUS_REGION = "China";
    public static final int NEWS_PER_TOPIC = 2;
    public static final String LANGUAGE = "zh-TW"; // Traditional Chinese
}
```

Adding a new topic is as simple as adding a string to the `TOPICS` list.

---

## APIs Needed

| Service | Purpose | Cost |
|---------|---------|------|
| Anthropic (Claude Haiku) | Summarization & translation to Traditional Chinese | ~$0.25 / 1M tokens |
| Telegram Bot API | Message delivery | Free |

*No NewsAPI key needed — using Google News RSS + Web Crawler (free)*

---

## Setup (Planned)

1. Clone this repo
2. Set up API keys in `.env` or `application.properties`
3. Build the project: `mvn clean package`
4. Create a Telegram bot via @BotFather
5. Set up cron job:
   ```
   crontab -e
   0 8 * * * /usr/bin/java -jar /path/to/news-fetcher.jar
   ```
6. Run manually to test: `java -jar target/news-fetcher.jar`

---

## Discussion Notes

- Decided against VPS — runs locally on demand
- WSL (Ubuntu on Windows) used for cron scheduling
- Telegram chosen over Line for simpler bot setup
- Claude Haiku chosen for cost-effective Traditional Chinese summarization
- Extensibility is a core requirement — topics can be added without code changes
- Java + Maven chosen as the tech stack
- NewsAPI dropped in favor of Google News RSS + Web Crawler (free, more flexible)
- Healthcare topic refined to focus on elderly care (長照、銀髮族)
- China news is a priority focus across all topics

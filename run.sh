#!/bin/bash
cd /mnt/d/Projects/news-fetcher
/usr/bin/java -jar target/news-fetcher-1.0-SNAPSHOT.jar >> logs/news-fetcher.log 2>&1

#!/usr/bin/env python3
"""
Quick test: Fetch a small sample to verify everything works
"""

import asyncio
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))

from writeup_miner.core.database import Database
from writeup_miner.core.fetcher import AsyncFetcher
from writeup_miner.sources.medium import MediumSource

async def test_fetch():
    print("Testing fetch with 3 sample URLs...")
    print()

    # Test URLs
    test_urls = [
        "https://medium.com/feed/tag/bug-bounty",
        "https://medium.com/feed/tag/xss",
        "https://medium.com/feed/tag/ctf",
    ]

    # Initialize database
    db = Database("~/.writeup-miner/writeups.db")

    # Fetch
    async with AsyncFetcher(max_concurrent=3) as fetcher:
        results = await fetcher.fetch_multiple(test_urls)

        all_articles = []
        for url, content in results.items():
            if content:
                articles = fetcher.parse_rss_feed(content, url)
                all_articles.extend(articles)
                print(f"✓ Fetched {len(articles)} articles from {url}")
            else:
                print(f"✗ Failed to fetch {url}")

        print()
        print(f"Total articles fetched: {len(all_articles)}")

        # Process with Medium source (paywall bypass)
        medium = MediumSource(paywall_bypass=True)
        all_articles = medium.process_articles(all_articles)

        # Insert into database
        if all_articles:
            inserted = db.bulk_insert(all_articles)
            print(f"Inserted {inserted} new articles")

            # Show samples
            if inserted > 0:
                print("\nSample articles:")
                for article in all_articles[:3]:
                    print(f"  • {article['title']}")
                    print(f"    URL: {article['url']}")
                    print()

if __name__ == "__main__":
    asyncio.run(test_fetch())

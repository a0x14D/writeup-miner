import asyncio
import aiohttp
import feedparser
from typing import List, Dict, Optional
from asyncio_throttle import Throttler
from datetime import datetime


class AsyncFetcher:
    """High-performance async fetcher with rate limiting"""

    def __init__(self, max_concurrent: int = 20, rate_limit: float = 0.1,
                 timeout: int = 10, retry_attempts: int = 3):
        self.max_concurrent = max_concurrent
        self.timeout = aiohttp.ClientTimeout(total=timeout)
        self.retry_attempts = retry_attempts
        self.throttler = Throttler(rate_limit=rate_limit)
        self.session: Optional[aiohttp.ClientSession] = None

    async def __aenter__(self):
        self.session = aiohttp.ClientSession(timeout=self.timeout)
        return self

    async def __aexit__(self, exc_type, exc_val, exc_tb):
        if self.session:
            await self.session.close()

    async def fetch_url(self, url: str) -> Optional[bytes]:
        """Fetch a single URL with retries"""
        if not self.session:
            raise RuntimeError("Fetcher must be used as context manager")

        for attempt in range(self.retry_attempts):
            try:
                async with self.throttler:
                    async with self.session.get(url) as response:
                        if response.status == 200:
                            return await response.read()
                        elif response.status == 429:  # Too Many Requests
                            await asyncio.sleep(2 ** attempt)  # Exponential backoff
                        else:
                            return None
            except asyncio.TimeoutError:
                if attempt == self.retry_attempts - 1:
                    return None
                await asyncio.sleep(1)
            except Exception:
                if attempt == self.retry_attempts - 1:
                    return None
                await asyncio.sleep(1)

        return None

    async def fetch_multiple(self, urls: List[str], progress_callback=None) -> Dict[str, Optional[bytes]]:
        """Fetch multiple URLs concurrently"""
        semaphore = asyncio.Semaphore(self.max_concurrent)

        async def fetch_with_semaphore(url: str) -> tuple:
            async with semaphore:
                content = await self.fetch_url(url)
                if progress_callback:
                    progress_callback()
                return url, content

        tasks = [fetch_with_semaphore(url) for url in urls]
        results = await asyncio.gather(*tasks)

        return dict(results)

    def parse_rss_feed(self, content: bytes, source_url: str) -> List[Dict]:
        """Parse RSS feed content using feedparser"""
        try:
            feed = feedparser.parse(content)
            articles = []

            for entry in feed.entries:
                article = {
                    'title': entry.get('title', 'Untitled'),
                    'author': self._extract_author(entry),
                    'url': entry.get('link', source_url),
                    'published': self._extract_published(entry),
                    'tags': self._extract_tags(entry),
                    'source': 'medium',
                    'content_preview': self._extract_preview(entry)
                }
                articles.append(article)

            return articles
        except Exception:
            return []

    def _extract_author(self, entry) -> str:
        """Extract author from feed entry"""
        if hasattr(entry, 'author'):
            return entry.author
        elif hasattr(entry, 'dc_creator'):
            return entry.dc_creator
        return 'Unknown'

    def _extract_published(self, entry) -> str:
        """Extract published date"""
        if hasattr(entry, 'published'):
            return entry.published
        elif hasattr(entry, 'updated'):
            return entry.updated
        return datetime.now().isoformat()

    def _extract_tags(self, entry) -> List[str]:
        """Extract tags from entry"""
        if hasattr(entry, 'tags'):
            return [tag.term for tag in entry.tags if hasattr(tag, 'term')]
        return []

    def _extract_preview(self, entry) -> str:
        """Extract content preview"""
        if hasattr(entry, 'summary'):
            # Strip HTML tags and limit length
            from html.parser import HTMLParser

            class MLStripper(HTMLParser):
                def __init__(self):
                    super().__init__()
                    self.strict = False
                    self.convert_charrefs = True
                    self.text = []

                def handle_data(self, d):
                    self.text.append(d)

                def get_data(self):
                    return ''.join(self.text)

            stripper = MLStripper()
            stripper.feed(entry.summary)
            text = stripper.get_data()
            return text[:500] if len(text) > 500 else text

        return ''

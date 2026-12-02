import asyncio
from typing import List, Dict
from datetime import datetime


class GitHubSource:
    """GitHub repository scraper for security writeups"""

    def __init__(self, repositories: List[str] = None):
        self.repositories = repositories or []

    async def fetch_repo_feeds(self, fetcher) -> List[Dict]:
        """Fetch commits/releases from GitHub repos as RSS"""
        articles = []

        for repo in self.repositories:
            # GitHub provides RSS feeds for commits and releases
            feeds = [
                f"https://github.com/{repo}/commits/main.atom",
                f"https://github.com/{repo}/commits/master.atom",
                f"https://github.com/{repo}/releases.atom",
            ]

            for feed_url in feeds:
                content = await fetcher.fetch_url(feed_url)
                if content:
                    parsed = fetcher.parse_rss_feed(content, feed_url)
                    for article in parsed:
                        article['source'] = 'github'
                        article['url'] = article.get('url', feed_url)
                    articles.extend(parsed)
                    break  # Only use first successful feed

        return articles

    @staticmethod
    def search_writeup_repos(query: str = "security writeup") -> List[str]:
        """
        Search GitHub for writeup repositories
        Note: Requires GitHub API token for real implementation
        Returns placeholder for now
        """
        # Curated list of popular security writeup repos
        default_repos = [
            "infosecwriteups/infosecwriteups.github.io",
            "swisskyrepo/PayloadsAllTheThings",
        ]
        return default_repos

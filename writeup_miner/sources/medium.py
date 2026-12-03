from typing import List, Dict
import re


class MediumSource:
    """Medium-specific processing with paywall bypass"""

    def __init__(self, paywall_bypass: bool = True,
                 freedium_mirror: str = "https://freedium-mirror.cfd"):
        self.paywall_bypass = paywall_bypass
        self.freedium_mirror = freedium_mirror.rstrip('/')

    def process_articles(self, articles: List[Dict]) -> List[Dict]:
        """Process Medium articles with paywall bypass"""
        processed = []

        for article in articles:
            # Add source
            article['source'] = 'medium'

            # Apply paywall bypass if enabled
            if self.paywall_bypass and self._is_medium_url(article.get('url')):
                article['url'] = self._bypass_paywall(article['url'])

            processed.append(article)

        return processed

    def _is_medium_url(self, url: str) -> bool:
        """Check if URL is a Medium article"""
        if not url:
            return False

        medium_patterns = [
            r'https?://.*\.medium\.com/',
            r'https?://medium\.com/',
        ]

        for pattern in medium_patterns:
            if re.match(pattern, url):
                return True

        return False

    def _bypass_paywall(self, url: str) -> str:
        """Convert Medium URL to Freedium mirror URL"""
        # Remove any existing protocol
        clean_url = url.replace('http://', '').replace('https://', '')

        # Build Freedium URL
        return f"{self.freedium_mirror}/{clean_url}"

    @staticmethod
    def extract_username_from_url(url: str) -> str:
        """Extract Medium username from URL"""
        patterns = [
            r'https?://([^.]+)\.medium\.com/',
            r'https?://medium\.com/@([^/]+)/',
        ]

        for pattern in patterns:
            match = re.search(pattern, url)
            if match:
                return match.group(1)

        return 'unknown'

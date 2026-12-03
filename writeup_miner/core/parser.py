from typing import List, Dict
from pathlib import Path


class FilterEngine:
    """Smart filtering with keyword and scoring"""

    def __init__(self, keywords_file: str = None, min_score: int = 0):
        self.blocked_keywords = set()
        self.min_score = min_score

        if keywords_file and Path(keywords_file).exists():
            self.load_keywords(keywords_file)

    def load_keywords(self, filepath: str):
        """Load filter keywords from file"""
        try:
            with open(filepath, 'r', encoding='utf-8') as f:
                for line in f:
                    keyword = line.strip().lower()
                    if keyword and not keyword.startswith('#'):
                        self.blocked_keywords.add(keyword)
        except Exception:
            pass

    def should_filter(self, article: Dict) -> bool:
        """Check if article should be filtered out"""
        # Check title
        title_lower = str(article.get('title') or '').lower()
        for keyword in self.blocked_keywords:
            if keyword in title_lower:
                return True

        # Check author
        author_lower = str(article.get('author') or '').lower()
        for keyword in self.blocked_keywords:
            if keyword in author_lower:
                return True

        return False

    def filter_articles(self, articles: List[Dict]) -> List[Dict]:
        """Filter list of articles"""
        return [
            article for article in articles
            if not self.should_filter(article)
        ]

    def calculate_score(self, article: Dict, boost_keywords: List[str] = None) -> int:
        """Calculate relevance score for article"""
        score = 0

        # Basic score
        score += 1

        # Boost for certain tags
        security_tags = {'xss', 'sqli', 'rce', 'ssrf', 'bug-bounty', 'ctf'}
        article_tags = {str(tag).lower() for tag in (article.get('tags') or [])}
        score += len(security_tags & article_tags) * 2

        # Boost for custom keywords
        if boost_keywords:
            title_lower = str(article.get('title') or '').lower()
            for keyword in boost_keywords:
                if keyword.lower() in title_lower:
                    score += 3

        return score


def load_urls_from_file(filepath: str) -> List[str]:
    """Load RSS URLs from file"""
    urls = []
    try:
        with open(filepath, 'r', encoding='utf-8') as f:
            for line in f:
                line = line.strip()
                # Skip comments and empty lines
                if line and not line.startswith('#'):
                    urls.append(line)
    except Exception:
        pass

    return urls

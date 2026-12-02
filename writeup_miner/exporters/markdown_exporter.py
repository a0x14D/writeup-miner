from typing import List, Dict
from pathlib import Path
from datetime import datetime


class MarkdownExporter:
    """Export articles to Markdown format"""

    @staticmethod
    def export_report(articles: List[Dict], output_path: str, title: str = "Security Writeups Report"):
        """Export articles as Markdown report"""
        output_file = Path(output_path)
        output_file.parent.mkdir(parents=True, exist_ok=True)

        with open(output_file, 'w', encoding='utf-8') as f:
            # Header
            f.write(f"# {title}\n\n")
            f.write(f"**Generated:** {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}\n\n")
            f.write(f"**Total Articles:** {len(articles)}\n\n")
            f.write("---\n\n")

            # Group by date
            by_date = {}
            for article in articles:
                date = article['published'][:10] if len(article['published']) > 10 else article['published']
                if date not in by_date:
                    by_date[date] = []
                by_date[date].append(article)

            # Write articles grouped by date
            for date in sorted(by_date.keys(), reverse=True):
                f.write(f"## {date}\n\n")

                for article in by_date[date]:
                    f.write(f"### [{article['title']}]({article['url']})\n\n")
                    f.write(f"**Author:** {article['author']}  \n")
                    f.write(f"**Source:** {article['source']}  \n")

                    if article.get('tags'):
                        tags = ', '.join([f"`{tag}`" for tag in article['tags']])
                        f.write(f"**Tags:** {tags}  \n")

                    if article.get('content_preview'):
                        f.write(f"\n{article['content_preview']}\n")

                    f.write("\n---\n\n")

    @staticmethod
    def export_list(articles: List[Dict], output_path: str):
        """Export articles as simple markdown list"""
        output_file = Path(output_path)
        output_file.parent.mkdir(parents=True, exist_ok=True)

        with open(output_file, 'w', encoding='utf-8') as f:
            f.write("# Security Writeups\n\n")

            for article in articles:
                tags = f" ({', '.join(article['tags'][:3])})" if article.get('tags') else ""
                f.write(f"- [{article['title']}]({article['url']}) by {article['author']}{tags}\n")

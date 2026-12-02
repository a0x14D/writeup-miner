from typing import List, Dict
from pathlib import Path
from datetime import datetime
import html


class HTMLExporter:
    """Export articles to HTML dashboard"""

    @staticmethod
    def export(articles: List[Dict], output_path: str, title: str = "Writeup Miner Dashboard"):
        """Export articles as interactive HTML dashboard"""
        output_file = Path(output_path)
        output_file.parent.mkdir(parents=True, exist_ok=True)

        # Group by source
        by_source = {}
        for article in articles:
            source = article.get('source', 'unknown')
            if source not in by_source:
                by_source[source] = []
            by_source[source].append(article)

        html_content = f"""<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>{html.escape(title)}</title>
    <style>
        * {{ margin: 0; padding: 0; box-sizing: border-box; }}
        body {{
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
            background: #0f0f0f;
            color: #e0e0e0;
            line-height: 1.6;
        }}
        .container {{
            max-width: 1200px;
            margin: 0 auto;
            padding: 20px;
        }}
        header {{
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            padding: 30px 20px;
            margin-bottom: 30px;
            border-radius: 10px;
        }}
        h1 {{
            font-size: 2.5em;
            margin-bottom: 10px;
        }}
        .meta {{
            opacity: 0.9;
            font-size: 0.95em;
        }}
        .search-box {{
            margin-bottom: 20px;
            padding: 12px;
            width: 100%;
            font-size: 1em;
            border: 2px solid #333;
            border-radius: 8px;
            background: #1a1a1a;
            color: #e0e0e0;
        }}
        .search-box:focus {{
            outline: none;
            border-color: #667eea;
        }}
        .source-tabs {{
            display: flex;
            gap: 10px;
            margin-bottom: 20px;
            flex-wrap: wrap;
        }}
        .tab {{
            padding: 10px 20px;
            background: #1a1a1a;
            border: 2px solid #333;
            border-radius: 8px;
            cursor: pointer;
            transition: all 0.3s;
        }}
        .tab:hover {{
            border-color: #667eea;
        }}
        .tab.active {{
            background: #667eea;
            border-color: #667eea;
        }}
        .article {{
            background: #1a1a1a;
            border: 1px solid #333;
            border-radius: 10px;
            padding: 20px;
            margin-bottom: 20px;
            transition: transform 0.2s, box-shadow 0.2s;
        }}
        .article:hover {{
            transform: translateY(-2px);
            box-shadow: 0 5px 20px rgba(102, 126, 234, 0.3);
        }}
        .article-title {{
            font-size: 1.4em;
            margin-bottom: 10px;
        }}
        .article-title a {{
            color: #667eea;
            text-decoration: none;
        }}
        .article-title a:hover {{
            color: #764ba2;
        }}
        .article-meta {{
            color: #888;
            font-size: 0.9em;
            margin-bottom: 10px;
        }}
        .tags {{
            display: flex;
            flex-wrap: wrap;
            gap: 5px;
            margin-top: 10px;
        }}
        .tag {{
            background: #667eea;
            padding: 4px 10px;
            border-radius: 15px;
            font-size: 0.85em;
        }}
        .content-preview {{
            margin-top: 10px;
            color: #aaa;
            font-size: 0.95em;
            line-height: 1.5;
        }}
        .source-badge {{
            display: inline-block;
            padding: 4px 10px;
            background: #764ba2;
            border-radius: 5px;
            font-size: 0.85em;
            font-weight: bold;
        }}
    </style>
</head>
<body>
    <div class="container">
        <header>
            <h1>🔒 {html.escape(title)}</h1>
            <div class="meta">
                Generated: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')} |
                Total Articles: {len(articles)}
            </div>
        </header>

        <input type="text" class="search-box" id="searchBox" placeholder="Search articles by title, author, or tags...">

        <div class="source-tabs" id="sourceTabs">
            <div class="tab active" data-source="all">All ({len(articles)})</div>
"""

        for source, source_articles in by_source.items():
            html_content += f'            <div class="tab" data-source="{html.escape(source)}">{html.escape(source.title())} ({len(source_articles)})</div>\n'

        html_content += """        </div>

        <div id="articles">
"""

        for article in articles:
            tags_html = ""
            if article.get('tags'):
                tags_html = '<div class="tags">'
                for tag in article['tags'][:8]:  # Limit to 8 tags
                    tags_html += f'<span class="tag">{html.escape(tag)}</span>'
                tags_html += '</div>'

            preview_html = ""
            if article.get('content_preview'):
                preview = article['content_preview'][:300] + "..." if len(article['content_preview']) > 300 else article['content_preview']
                preview_html = f'<div class="content-preview">{html.escape(preview)}</div>'

            html_content += f"""            <div class="article" data-source="{html.escape(article.get('source', 'unknown'))}">
                <div class="article-title">
                    <a href="{html.escape(article['url'])}" target="_blank">{html.escape(article['title'])}</a>
                </div>
                <div class="article-meta">
                    <span class="source-badge">{html.escape(article.get('source', 'unknown').upper())}</span>
                    By {html.escape(article['author'])} |
                    {html.escape(article['published'][:10] if len(article['published']) > 10 else article['published'])}
                </div>
                {tags_html}
                {preview_html}
            </div>
"""

        html_content += """        </div>
    </div>

    <script>
        // Search functionality
        const searchBox = document.getElementById('searchBox');
        const articles = document.querySelectorAll('.article');

        searchBox.addEventListener('input', function(e) {
            const query = e.target.value.toLowerCase();

            articles.forEach(article => {
                const text = article.textContent.toLowerCase();
                if (text.includes(query)) {
                    article.style.display = 'block';
                } else {
                    article.style.display = 'none';
                }
            });
        });

        // Source filter tabs
        const tabs = document.querySelectorAll('.tab');
        let activeSource = 'all';

        tabs.forEach(tab => {
            tab.addEventListener('click', function() {
                tabs.forEach(t => t.classList.remove('active'));
                this.classList.add('active');

                activeSource = this.dataset.source;
                filterBySource(activeSource);
            });
        });

        function filterBySource(source) {
            articles.forEach(article => {
                if (source === 'all' || article.dataset.source === source) {
                    article.style.display = 'block';
                } else {
                    article.style.display = 'none';
                }
            });
        }
    </script>
</body>
</html>
"""

        with open(output_file, 'w', encoding='utf-8') as f:
            f.write(html_content)

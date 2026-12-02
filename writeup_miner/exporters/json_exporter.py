import json
from typing import List, Dict
from pathlib import Path


class JSONExporter:
    """Export articles to JSON format"""

    @staticmethod
    def export(articles: List[Dict], output_path: str, pretty: bool = True):
        """Export articles to JSON file"""
        output_file = Path(output_path)
        output_file.parent.mkdir(parents=True, exist_ok=True)

        with open(output_file, 'w', encoding='utf-8') as f:
            if pretty:
                json.dump(articles, f, indent=2, ensure_ascii=False)
            else:
                json.dump(articles, f, ensure_ascii=False)

    @staticmethod
    def export_stats(stats: Dict, output_path: str):
        """Export statistics to JSON"""
        output_file = Path(output_path)
        output_file.parent.mkdir(parents=True, exist_ok=True)

        with open(output_file, 'w', encoding='utf-8') as f:
            json.dump(stats, f, indent=2, ensure_ascii=False)

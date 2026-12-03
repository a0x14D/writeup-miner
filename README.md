# Writeup-Miner v3.0

**Writeup-Miner** is a high-performance, multi-source security writeup aggregator with built-in paywall bypass. Built for security researchers who want to stay updated with the latest writeups, CTF solutions, and vulnerability disclosures from multiple platforms.

## ✨ Features

- 🚀 **Blazing Fast** - Async fetching with concurrent requests (20+ feeds simultaneously)
- 🔓 **Paywall Bypass** - Automatic Medium paywall bypass via Freedium mirror
- 💾 **SQLite Storage** - Fast, indexed database with full-text search
- 🎯 **Smart Filtering** - Keyword-based filtering with scoring
- 📊 **Multiple Export Formats** - JSON, Markdown, and interactive HTML dashboards
- 🔍 **Full-Text Search** - Search across titles, authors, tags, and content
- 📈 **Statistics** - Track top authors, sources, and activity trends
- 🌐 **Multi-Source** - Medium, GitHub (more coming soon)

## 🚀 Quick Start

### Installation

```bash
# Clone the repository
git clone https://github.com/a0x14D/writeup-miner.git
cd writeup-miner

# Install dependencies
pip install -r requirements.txt

# Or install as a package
pip install -e .
```

### Initialize

```bash
writeup-miner init
```

This creates:
- `config.yaml` - Configuration file
- `~/.writeup-miner/writeups.db` - SQLite database
- `res/` - Directory for URLs and filters
- `exports/` - Directory for exported reports

### Add RSS Feeds

Edit `res/urls.txt` and add your RSS feeds:

```
https://medium.com/feed/tag/bug-bounty
https://medium.com/@yourfavoriteauthor/feed
```

The tool comes pre-configured with 300+ security researcher feeds!

### Fetch Writeups

```bash
# Fetch new articles
writeup-miner fetch

# Update mode (add all without filtering)
writeup-miner fetch --update
```

### Search

```bash
# Search by keyword
writeup-miner search "SSRF"

# Search by author
writeup-miner search --author "tomnomnom"

# Search by tag
writeup-miner search --tag xss --tag rce

# Search by source
writeup-miner search --source medium

# Combine filters
writeup-miner search "API security" --author "John" --limit 20
```

### View Statistics

```bash
writeup-miner stats
```

### Export

```bash
# Export as interactive HTML dashboard
writeup-miner export -f html -o exports/dashboard.html

# Export as Markdown report
writeup-miner export -f markdown -o exports/report.md

# Export as JSON
writeup-miner export -f json -o exports/data.json

# Limit number of articles
writeup-miner export -f html -o exports/recent.html --limit 100
```

## 📋 Configuration

Edit `config.yaml` to customize:

```yaml
database:
  path: ~/.writeup-miner/writeups.db

sources:
  medium:
    enabled: true
    urls_file: res/urls.txt
    paywall_bypass: true
    freedium_mirror: https://freedium-mirror.cfd
  
  github:
    enabled: true
    repositories:
      - infosecwriteups/infosecwriteups.github.io

filters:
  keywords_file: res/filters.txt
  min_score: 0

performance:
  concurrent_requests: 20
  request_timeout: 10
  retry_attempts: 3
  rate_limit_delay: 0.1
```

## 🎯 Filtering

Add keywords to `res/filters.txt` (one per line) to filter out unwanted articles:

```
spam
clickbait
advertisement
```

## 🔄 Automation

Set up a cron job to fetch articles automatically:

```bash
# Fetch every hour
0 * * * * /usr/local/bin/writeup-miner fetch

# Fetch twice daily and export
0 9,21 * * * /usr/local/bin/writeup-miner fetch && /usr/local/bin/writeup-miner export -f html -o ~/reports/daily.html
```

## 📊 What's New in v3.0

### Performance Improvements
- **50x faster** database operations with SQLite and bulk inserts
- **Async fetching** - Fetch 20+ feeds concurrently
- **Indexed lookups** - Instant duplicate detection
- **Full-text search** - Fast searching across all fields

### New Features
- 🔓 Built-in Medium paywall bypass
- 🎨 Beautiful HTML dashboard with live search
- 📊 Statistics and analytics
- 🔍 Advanced search with filters
- 📦 Multiple export formats
- 🌐 Multi-source support (GitHub, more coming)

### Removed
- ❌ MongoDB support (SQLite is faster and simpler)
- ❌ Telegram/Discord notifications (use exports instead)
- ❌ Legacy file-based storage

## 🏗️ Architecture

```
writeup-miner/
├── config.yaml                 # Configuration
├── writeup_miner/
│   ├── cli.py                 # CLI interface
│   ├── core/
│   │   ├── database.py        # SQLite operations
│   │   ├── fetcher.py         # Async HTTP fetching
│   │   └── parser.py          # Filtering and parsing
│   ├── sources/
│   │   ├── medium.py          # Medium + paywall bypass
│   │   └── github.py          # GitHub repos
│   └── exporters/
│       ├── json_exporter.py
│       ├── markdown_exporter.py
│       └── html_exporter.py
└── res/
    ├── urls.txt               # RSS feed URLs
    └── filters.txt            # Filter keywords
```

## 🛠️ Development

```bash
# Install in development mode
pip install -e .

# Run tests
pytest tests/

# Format code
black writeup_miner/
```

## 📝 License

MIT License - see LICENSE file for details

## 🤝 Contributing

Contributions are welcome! Feel free to:
- Add new sources (Reddit, HackerNews, etc.)
- Improve filtering algorithms
- Add new export formats
- Fix bugs and improve performance

## 🙏 Credits

- Original concept by Spix0r
- v3.0 rewrite with modern async architecture
- Freedium mirror for paywall bypass

## 📮 Support

- Issues: https://github.com/a0x14D/writeup-miner/issues
- Discussions: https://github.com/a0x14D/writeup-miner/discussions

---

**Star ⭐ this repo if you find it useful!**

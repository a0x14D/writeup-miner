# Quick Reference - Writeup Miner v3.0

## Installation

```bash
pip install -r requirements.txt
pip install -e .
writeup-miner init
```

## Common Commands

```bash
# Fetch (first time - populate database)
writeup-miner fetch --update

# Fetch (regular - only new articles)
writeup-miner fetch

# Search
writeup-miner search "SSRF"
writeup-miner search --author "tomnomnom"
writeup-miner search --tag xss --tag rce
writeup-miner search --source medium --limit 50

# Statistics
writeup-miner stats

# Export
writeup-miner export -f html -o dashboard.html
writeup-miner export -f markdown -o report.md
writeup-miner export -f json -o data.json --limit 100
```

## Configuration

Edit `config.yaml`:

```yaml
sources:
  medium:
    paywall_bypass: true  # Enable/disable Freedium bypass
    
performance:
  concurrent_requests: 20  # Number of parallel fetches
  request_timeout: 10      # Timeout in seconds
```

## URL Management

Add RSS feeds to `res/urls.txt`:

```
https://medium.com/feed/tag/bug-bounty
https://medium.com/@author/feed
```

## Filtering

Add filter keywords to `res/filters.txt`:

```
spam
advertisement
clickbait
```

## Automation

Cron job (fetch every hour):

```cron
0 * * * * /usr/local/bin/writeup-miner fetch
```

Daily HTML export:

```cron
0 9 * * * /usr/local/bin/writeup-miner export -f html -o ~/public_html/daily.html
```

## Troubleshooting

```bash
# Check version
writeup-miner --version

# View help
writeup-miner --help
writeup-miner fetch --help

# Check database location
cat config.yaml | grep path

# View database directly
sqlite3 ~/.writeup-miner/writeups.db "SELECT COUNT(*) FROM articles;"
```

## Performance Tips

1. **First run**: Use `--update` to populate database
2. **Increase speed**: Bump `concurrent_requests` to 30-50
3. **Filter aggressively**: Add keywords to `res/filters.txt`
4. **Regular fetching**: Run every hour via cron

## File Locations

```
~/.writeup-miner/writeups.db  # Database
config.yaml                    # Configuration
res/urls.txt                   # RSS feeds
res/filters.txt                # Filter keywords
exports/                       # Exported files
```

## Key Features

- ⚡ 50x faster than v2.0
- 🔓 Automatic Medium paywall bypass
- 🔍 Full-text search
- 📊 Statistics and analytics
- 📤 HTML/Markdown/JSON export
- 🎨 Beautiful CLI with colors

## Migration from v2.0

```bash
python3 migrate.py
writeup-miner fetch --update
```

Old data (hashes only) cannot be fully migrated. The new database starts fresh with full article metadata.

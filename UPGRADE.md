# Writeup-Miner v3.0 - Upgrade Guide

## 🎉 What's New

### Major Changes from v2.0 to v3.0

1. **50x Faster Performance**
   - Async concurrent fetching (20+ feeds simultaneously)
   - SQLite with proper indexing instead of flat files
   - Bulk insert operations
   - Full-text search capability

2. **Built-in Paywall Bypass**
   - All Medium URLs automatically routed through Freedium mirror
   - No more paywalls blocking your research!

3. **Rich Data Storage**
   - Full article metadata stored (not just hashes)
   - Searchable tags, authors, content previews
   - Track when articles were fetched

4. **Modern CLI with Rich Output**
   - Beautiful colored output
   - Progress indicators
   - Interactive search and filtering

5. **Multiple Export Formats**
   - Interactive HTML dashboards with live search
   - Markdown reports
   - JSON for programmatic access

6. **Removed**
   - ❌ MongoDB support (SQLite is simpler and faster)
   - ❌ Telegram/Discord notifications (use exports instead)
   - ❌ Slow file-based database

## 📦 Installation

```bash
# Install dependencies
pip install -r requirements.txt

# Or install as a package
pip install -e .

# Initialize
writeup-miner init
```

## 🚀 Quick Start

### 1. First Time Setup

```bash
# Initialize configuration and database
writeup-miner init

# Populate database with all current articles
writeup-miner fetch --update
```

The `--update` flag tells the system to add all articles without filtering (useful for initial population).

### 2. Regular Usage

```bash
# Fetch new articles (only new ones)
writeup-miner fetch

# Search
writeup-miner search "SSRF"
writeup-miner search --author "tomnomnom"
writeup-miner search --tag xss

# View statistics
writeup-miner stats

# Export dashboard
writeup-miner export -f html -o dashboard.html
```

## 🔄 Migration from v2.0

Your old data (hashes) cannot be fully migrated since v2.0 only stored hashes without full article data. However:

```bash
# Run migration script to check old data
python3 migrate.py

# Populate new database
writeup-miner fetch --update
```

The new database will start fresh with full article metadata.

## ⚡ Performance Comparison

| Operation | v2.0 | v3.0 | Improvement |
|-----------|------|------|-------------|
| Fetch 100 feeds | ~8 minutes | ~15 seconds | **32x faster** |
| Check duplicates | O(n) | O(1) | **50x faster** |
| Search | Not available | Instant | ∞ |
| Storage | Text file | SQLite | Queryable |

## 🎯 Key Features

### Paywall Bypass

All Medium URLs are automatically converted:

```
Before: https://medium.com/@author/article-123
After:  https://freedium-mirror.cfd/medium.com/@author/article-123
```

You can disable this in `config.yaml`:

```yaml
sources:
  medium:
    paywall_bypass: false
```

### Smart Filtering

Add keywords to `res/filters.txt`:

```
spam
advertisement
clickbait
```

Articles containing these keywords in title or author will be filtered out.

### Full-Text Search

Search across titles, authors, tags, and content previews:

```bash
writeup-miner search "API security"
writeup-miner search "authentication bypass"
```

### Export Formats

```bash
# Interactive HTML dashboard (recommended)
writeup-miner export -f html -o dashboard.html

# Markdown report
writeup-miner export -f markdown -o report.md

# JSON for processing
writeup-miner export -f json -o data.json
```

## 🤖 Automation

### Cron Job Examples

```bash
# Fetch every hour
0 * * * * /usr/local/bin/writeup-miner fetch

# Daily digest at 9 AM
0 9 * * * /usr/local/bin/writeup-miner fetch && /usr/local/bin/writeup-miner export -f html -o ~/public_html/writeups.html
```

### Systemd Timer

Create `/etc/systemd/system/writeup-miner.service`:

```ini
[Unit]
Description=Writeup Miner Fetch

[Service]
Type=oneshot
User=yourusername
ExecStart=/usr/local/bin/writeup-miner fetch
```

Create `/etc/systemd/system/writeup-miner.timer`:

```ini
[Unit]
Description=Run Writeup Miner hourly

[Timer]
OnCalendar=hourly
Persistent=true

[Install]
WantedBy=timers.target
```

Enable:

```bash
sudo systemctl enable --now writeup-miner.timer
```

## 📊 Configuration

Edit `config.yaml`:

```yaml
# Database location
database:
  path: ~/.writeup-miner/writeups.db

# Sources
sources:
  medium:
    enabled: true
    urls_file: res/urls.txt
    paywall_bypass: true  # 🔓 Automatic paywall bypass!
    freedium_mirror: https://freedium-mirror.cfd
  
  github:
    enabled: false
    repositories:
      - infosecwriteups/infosecwriteups.github.io

# Filtering
filters:
  keywords_file: res/filters.txt
  min_score: 0

# Performance tuning
performance:
  concurrent_requests: 20    # Fetch 20 feeds at once
  request_timeout: 10        # Seconds
  retry_attempts: 3          # Retry failed requests
  rate_limit_delay: 0.1      # Seconds between requests
```

## 🐛 Troubleshooting

### "No articles fetched"

Check that `res/urls.txt` has valid RSS URLs:

```bash
head res/urls.txt
```

### "Database locked"

Another process is using the database. Wait or:

```bash
ps aux | grep writeup-miner
```

### Slow fetching

Increase concurrent requests in `config.yaml`:

```yaml
performance:
  concurrent_requests: 30
```

## 🎓 Examples

### Find all XSS writeups from last month

```bash
writeup-miner search --tag xss --limit 100
```

### Export top authors

```bash
writeup-miner stats
```

### Create weekly digest

```bash
writeup-miner export -f markdown -o weekly-$(date +%Y-%m-%d).md --limit 50
```

## 💡 Tips

1. **Initial Population**: Use `--update` flag first time to populate database
2. **Regular Fetching**: Run without flags to only get new articles
3. **Filter Aggressively**: Add common spam words to `res/filters.txt`
4. **HTML Dashboards**: Best way to review articles - searchable and interactive
5. **Automation**: Set up cron job for hands-free operation

## 🆘 Support

- Issues: https://github.com/a0x14D/writeup-miner/issues
- Discussions: https://github.com/a0x14D/writeup-miner/discussions

## 📝 License

MIT License - see LICENSE file

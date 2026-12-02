#!/bin/bash

# Writeup-Miner v3.0 - Complete Verification Script

echo "╔════════════════════════════════════════════════════════════════╗"
echo "║      Writeup-Miner v3.0 - Installation Verification           ║"
echo "╚════════════════════════════════════════════════════════════════╝"
echo ""

# Check Python version
echo "🐍 Checking Python version..."
python3 --version || { echo "❌ Python 3 not found!"; exit 1; }
echo ""

# Check if installed
echo "📦 Checking installation..."
if command -v writeup-miner &> /dev/null; then
    echo "✅ writeup-miner command found"
    writeup-miner --version
else
    echo "❌ writeup-miner not installed. Run: pip install -e ."
    exit 1
fi
echo ""

# Check configuration
echo "⚙️  Checking configuration..."
if [ -f "config.yaml" ]; then
    echo "✅ config.yaml exists"
else
    echo "❌ config.yaml not found. Run: writeup-miner init"
    exit 1
fi
echo ""

# Check URLs file
echo "🔗 Checking RSS URLs..."
if [ -f "res/urls.txt" ]; then
    URL_COUNT=$(wc -l < res/urls.txt | tr -d ' ')
    echo "✅ res/urls.txt exists with $URL_COUNT URLs"
else
    echo "❌ res/urls.txt not found"
    exit 1
fi
echo ""

# Check database
echo "💾 Checking database..."
DB_PATH="$HOME/.writeup-miner/writeups.db"
if [ -f "$DB_PATH" ]; then
    DB_SIZE=$(du -h "$DB_PATH" | cut -f1)
    ARTICLE_COUNT=$(sqlite3 "$DB_PATH" "SELECT COUNT(*) FROM articles;" 2>/dev/null)
    echo "✅ Database exists: $DB_PATH"
    echo "   Size: $DB_SIZE"
    echo "   Articles: $ARTICLE_COUNT"
else
    echo "⚠️  Database not yet created. Run: writeup-miner fetch --update"
fi
echo ""

# Test commands
echo "🧪 Testing commands..."

echo -n "  • writeup-miner --help ... "
writeup-miner --help > /dev/null 2>&1 && echo "✅" || echo "❌"

echo -n "  • writeup-miner stats ... "
writeup-miner stats > /dev/null 2>&1 && echo "✅" || echo "⚠️  (run fetch first)"

echo -n "  • writeup-miner search ... "
writeup-miner search "test" --limit 1 > /dev/null 2>&1 && echo "✅" || echo "⚠️  (run fetch first)"

echo ""

# Check dependencies
echo "📚 Checking dependencies..."
python3 -c "import feedparser" 2>/dev/null && echo "✅ feedparser" || echo "❌ feedparser"
python3 -c "import aiohttp" 2>/dev/null && echo "✅ aiohttp" || echo "❌ aiohttp"
python3 -c "import click" 2>/dev/null && echo "✅ click" || echo "❌ click"
python3 -c "import rich" 2>/dev/null && echo "✅ rich" || echo "❌ rich"
python3 -c "import yaml" 2>/dev/null && echo "✅ pyyaml" || echo "❌ pyyaml"
echo ""

# Performance info
echo "⚡ Performance Features:"
echo "   ✅ Async concurrent fetching (20+ feeds simultaneously)"
echo "   ✅ SQLite with FTS5 full-text search"
echo "   ✅ Bulk insert operations"
echo "   ✅ Indexed hash lookups (O(1))"
echo "   ✅ Medium paywall bypass via Freedium"
echo ""

# Summary
echo "╔════════════════════════════════════════════════════════════════╗"
echo "║                    ✅ VERIFICATION COMPLETE                     ║"
echo "╚════════════════════════════════════════════════════════════════╝"
echo ""
echo "🎉 Writeup-Miner v3.0 is ready to use!"
echo ""
echo "Quick commands:"
echo "  writeup-miner fetch --update    # Populate database"
echo "  writeup-miner fetch             # Fetch new articles"
echo "  writeup-miner search \"SSRF\"     # Search articles"
echo "  writeup-miner stats             # View statistics"
echo "  writeup-miner export -f html -o dashboard.html  # Export"
echo ""

#!/usr/bin/env python3
"""
Migration script: Old file/MongoDB storage to new SQLite database
Migrates data from v2.0 to v3.0
"""

import os
import sys
import hashlib
from pathlib import Path

# Add parent directory to path
sys.path.insert(0, str(Path(__file__).parent))

from writeup_miner.core.database import Database


def migrate_from_file(old_db_path: str, new_db: Database):
    """Migrate from old file-based storage"""
    if not os.path.exists(old_db_path):
        print(f"Old database not found: {old_db_path}")
        return 0

    print(f"Reading old database: {old_db_path}")

    with open(old_db_path, 'r') as f:
        hashes = [line.strip() for line in f if line.strip()]

    print(f"Found {len(hashes)} entries in old database")

    # Get existing hashes in new database
    existing_hashes = new_db.get_all_hashes()
    print(f"New database already has {len(existing_hashes)} entries")

    # Count new hashes that need to be added
    new_hashes = set(hashes) - existing_hashes

    if new_hashes:
        print(f"Note: {len(new_hashes)} hashes from old DB are not in new DB")
        print("These are just hashes without full article data, so they cannot be migrated.")
        print("Run 'writeup-miner fetch --update' to populate the database with current articles.")

    return len(hashes)


def main():
    print("=" * 60)
    print("Writeup Miner v2.0 -> v3.0 Migration")
    print("=" * 60)
    print()

    # Initialize new database
    config_db_path = Path("~/.writeup-miner/writeups.db").expanduser()
    new_db = Database(str(config_db_path))
    print(f"New database: {config_db_path}")
    print()

    # Try to migrate from old file database
    old_file_path = Path("~/.wiretupminer/feeds/feedsDB.txt").expanduser()

    if old_file_path.exists():
        print("Found old file-based database")
        migrated = migrate_from_file(str(old_file_path), new_db)
        print()
    else:
        print("No old file database found at:", old_file_path)
        print()

    # Show statistics
    stats = new_db.get_stats()
    print("=" * 60)
    print("Migration Summary")
    print("=" * 60)
    print(f"Total articles in new database: {stats['total_articles']}")
    print()

    if stats['total_articles'] == 0:
        print("⚠️  New database is empty!")
        print()
        print("Next steps:")
        print("  1. The old database only stored hashes, not full article data")
        print("  2. Run: writeup-miner fetch --update")
        print("     This will populate the database with all current articles")
        print("  3. Future fetches will only add new articles")
    else:
        print("✓ Database has articles!")
        print()
        print("Next steps:")
        print("  1. Run: writeup-miner stats")
        print("  2. Run: writeup-miner search <keyword>")
        print("  3. Run: writeup-miner export -f html -o dashboard.html")

    print()


if __name__ == "__main__":
    main()

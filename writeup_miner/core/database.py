import sqlite3
import hashlib
import json
from datetime import datetime
from pathlib import Path
from typing import List, Dict, Optional, Tuple
from contextlib import contextmanager


class Database:
    """Fast SQLite-based storage with proper indexing"""

    def __init__(self, db_path: str):
        self.db_path = Path(db_path).expanduser()
        self.db_path.parent.mkdir(parents=True, exist_ok=True)
        self._init_database()

    @contextmanager
    def _get_connection(self):
        """Context manager for database connections"""
        conn = sqlite3.connect(str(self.db_path))
        conn.row_factory = sqlite3.Row
        try:
            yield conn
        finally:
            conn.close()

    def _init_database(self):
        """Initialize database schema with proper indexes"""
        with self._get_connection() as conn:
            cursor = conn.cursor()

            # Main articles table
            cursor.execute("""
                CREATE TABLE IF NOT EXISTS articles (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    hash TEXT UNIQUE NOT NULL,
                    title TEXT NOT NULL,
                    author TEXT,
                    url TEXT NOT NULL,
                    published TEXT NOT NULL,
                    fetched_at TEXT NOT NULL,
                    tags TEXT,
                    source TEXT NOT NULL,
                    content_preview TEXT
                )
            """)

            # Create indexes for fast lookups
            cursor.execute("""
                CREATE INDEX IF NOT EXISTS idx_hash ON articles(hash)
            """)
            cursor.execute("""
                CREATE INDEX IF NOT EXISTS idx_published ON articles(published DESC)
            """)
            cursor.execute("""
                CREATE INDEX IF NOT EXISTS idx_source ON articles(source)
            """)
            cursor.execute("""
                CREATE INDEX IF NOT EXISTS idx_author ON articles(author)
            """)
            cursor.execute("""
                CREATE INDEX IF NOT EXISTS idx_fetched ON articles(fetched_at DESC)
            """)

            # Full-text search table
            cursor.execute("""
                CREATE VIRTUAL TABLE IF NOT EXISTS articles_fts USING fts5(
                    title, author, tags, content_preview,
                    content='articles',
                    content_rowid='id'
                )
            """)

            # Triggers to keep FTS in sync
            cursor.execute("""
                CREATE TRIGGER IF NOT EXISTS articles_ai AFTER INSERT ON articles BEGIN
                    INSERT INTO articles_fts(rowid, title, author, tags, content_preview)
                    VALUES (new.id, new.title, new.author, new.tags, new.content_preview);
                END
            """)

            cursor.execute("""
                CREATE TRIGGER IF NOT EXISTS articles_ad AFTER DELETE ON articles BEGIN
                    DELETE FROM articles_fts WHERE rowid = old.id;
                END
            """)

            cursor.execute("""
                CREATE TRIGGER IF NOT EXISTS articles_au AFTER UPDATE ON articles BEGIN
                    UPDATE articles_fts SET
                        title = new.title,
                        author = new.author,
                        tags = new.tags,
                        content_preview = new.content_preview
                    WHERE rowid = new.id;
                END
            """)

            conn.commit()

    def _compute_hash(self, title: str, published: str) -> str:
        """Compute MD5 hash for deduplication"""
        return hashlib.md5(f"{title}{published}".encode()).hexdigest()

    def bulk_check_exists(self, items: List[Tuple[str, str]]) -> set:
        """
        Fast bulk existence check using IN clause
        Returns set of hashes that already exist
        """
        if not items:
            return set()

        # Deduplicate and chunk the query. Older SQLite builds cap the number
        # of bound variables (often 999), so a single giant IN (...) query can
        # fail when the feed list grows.
        hashes = list({self._compute_hash(title, published)
                       for title, published in items})
        existing = set()
        chunk_size = 500

        with self._get_connection() as conn:
            cursor = conn.cursor()
            for start in range(0, len(hashes), chunk_size):
                chunk = hashes[start:start + chunk_size]
                placeholders = ','.join('?' * len(chunk))
                cursor.execute(f"""
                    SELECT hash FROM articles WHERE hash IN ({placeholders})
                """, chunk)
                existing.update(row['hash'] for row in cursor.fetchall())

        return existing

    def insert_article(self, article: Dict) -> bool:
        """Insert a single article, return True if new"""
        article_hash = self._compute_hash(article['title'], article['published'])

        with self._get_connection() as conn:
            cursor = conn.cursor()
            try:
                cursor.execute("""
                    INSERT INTO articles
                    (hash, title, author, url, published, fetched_at, tags, source, content_preview)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, (
                    article_hash,
                    article['title'],
                    article.get('author', 'Unknown'),
                    article['url'],
                    article['published'],
                    datetime.now().isoformat(),
                    json.dumps(article.get('tags', [])),
                    article.get('source', 'medium'),
                    article.get('content_preview', '')
                ))
                conn.commit()
                return True
            except sqlite3.IntegrityError:
                # Already exists
                return False

    def bulk_insert(self, articles: List[Dict]) -> int:
        """
        Fast bulk insert using executemany
        Returns count of new articles inserted
        """
        if not articles:
            return 0

        # Prepare data
        data = []
        for article in articles:
            article_hash = self._compute_hash(article['title'], article['published'])
            data.append((
                article_hash,
                article['title'],
                article.get('author', 'Unknown'),
                article['url'],
                article['published'],
                datetime.now().isoformat(),
                json.dumps(article.get('tags', [])),
                article.get('source', 'medium'),
                article.get('content_preview', '')
            ))

        with self._get_connection() as conn:
            cursor = conn.cursor()
            # Use INSERT OR IGNORE for fast bulk insert
            cursor.executemany("""
                INSERT OR IGNORE INTO articles
                (hash, title, author, url, published, fetched_at, tags, source, content_preview)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """, data)
            inserted = cursor.rowcount
            conn.commit()
            return inserted

    @staticmethod
    def _escape_fts_query(query: str) -> str:
        """Quote each term so FTS5 treats punctuation as literal text."""
        terms = [term for term in query.split() if term]
        return ' '.join('"' + term.replace('"', '""') + '"' for term in terms)

    def search(self, query: str = None, author: str = None,
               tags: List[str] = None, source: str = None,
               limit: int = 100, offset: int = 0) -> List[Dict]:
        """Search articles with various filters"""
        with self._get_connection() as conn:
            cursor = conn.cursor()

            if query and query.strip():
                # Full-text search
                sql = """
                    SELECT a.* FROM articles a
                    JOIN articles_fts fts ON a.id = fts.rowid
                    WHERE articles_fts MATCH ?
                """
                params = [self._escape_fts_query(query)]
            else:
                sql = "SELECT * FROM articles WHERE 1=1"
                params = []

            if author:
                sql += " AND author LIKE ?"
                params.append(f"%{author}%")

            if source:
                sql += " AND source = ?"
                params.append(source)

            if tags:
                for tag in tags:
                    sql += " AND tags LIKE ?"
                    params.append(f"%{tag}%")

            sql += " ORDER BY published DESC LIMIT ? OFFSET ?"
            params.extend([limit, offset])

            try:
                cursor.execute(sql, params)
            except sqlite3.OperationalError:
                if not query or not query.strip():
                    raise

                # FTS5 can still reject unusual queries; fall back to LIKE.
                sql = """
                    SELECT * FROM articles
                    WHERE (title LIKE ? OR author LIKE ? OR tags LIKE ?
                           OR content_preview LIKE ?)
                """
                like = f"%{query}%"
                params = [like, like, like, like]

                if author:
                    sql += " AND author LIKE ?"
                    params.append(f"%{author}%")
                if source:
                    sql += " AND source = ?"
                    params.append(source)
                if tags:
                    for tag in tags:
                        sql += " AND tags LIKE ?"
                        params.append(f"%{tag}%")

                sql += " ORDER BY published DESC LIMIT ? OFFSET ?"
                params.extend([limit, offset])
                cursor.execute(sql, params)

            results = []
            for row in cursor.fetchall():
                results.append({
                    'id': row['id'],
                    'title': row['title'],
                    'author': row['author'],
                    'url': row['url'],
                    'published': row['published'],
                    'fetched_at': row['fetched_at'],
                    'tags': json.loads(row['tags']),
                    'source': row['source'],
                    'content_preview': row['content_preview']
                })

            return results

    def get_stats(self) -> Dict:
        """Get database statistics"""
        with self._get_connection() as conn:
            cursor = conn.cursor()

            stats = {}

            # Total count
            cursor.execute("SELECT COUNT(*) as total FROM articles")
            stats['total_articles'] = cursor.fetchone()['total']

            # By source
            cursor.execute("""
                SELECT source, COUNT(*) as count
                FROM articles
                GROUP BY source
            """)
            stats['by_source'] = {row['source']: row['count'] for row in cursor.fetchall()}

            # Top authors
            cursor.execute("""
                SELECT author, COUNT(*) as count
                FROM articles
                GROUP BY author
                ORDER BY count DESC
                LIMIT 10
            """)
            stats['top_authors'] = [(row['author'], row['count']) for row in cursor.fetchall()]

            # Recent activity
            cursor.execute("""
                SELECT DATE(fetched_at) as date, COUNT(*) as count
                FROM articles
                WHERE fetched_at >= date('now', '-7 days')
                GROUP BY date
                ORDER BY date DESC
            """)
            stats['recent_activity'] = {row['date']: row['count'] for row in cursor.fetchall()}

            return stats

    def get_all_hashes(self) -> set:
        """Get all existing hashes - for migration/update mode"""
        with self._get_connection() as conn:
            cursor = conn.cursor()
            cursor.execute("SELECT hash FROM articles")
            return {row['hash'] for row in cursor.fetchall()}

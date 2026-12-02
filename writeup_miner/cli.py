#!/usr/bin/env python3
import click
import asyncio
import yaml
from pathlib import Path
from rich.console import Console
from rich.table import Table
from rich.progress import Progress, SpinnerColumn, TextColumn
from rich.panel import Panel
from rich import box

from writeup_miner.core.database import Database
from writeup_miner.core.fetcher import AsyncFetcher
from writeup_miner.core.parser import FilterEngine, load_urls_from_file
from writeup_miner.sources.medium import MediumSource
from writeup_miner.sources.github import GitHubSource
from writeup_miner.exporters.json_exporter import JSONExporter
from writeup_miner.exporters.markdown_exporter import MarkdownExporter
from writeup_miner.exporters.html_exporter import HTMLExporter

console = Console()

DEFAULT_CONFIG = {
    'database': {'path': '~/.writeup-miner/writeups.db'},
    'sources': {
        'medium': {
            'enabled': True,
            'urls_file': 'res/urls.txt',
            'paywall_bypass': True,
            'freedium_mirror': 'https://freedium-mirror.cfd'
        },
        'github': {
            'enabled': False,
            'repositories': []
        }
    },
    'filters': {
        'keywords_file': 'res/filters.txt',
        'min_score': 0
    },
    'performance': {
        'concurrent_requests': 20,
        'request_timeout': 10,
        'retry_attempts': 3,
        'rate_limit_delay': 0.1
    },
    'export': {
        'output_dir': 'exports',
        'date_format': '%Y-%m-%d %H:%M:%S'
    }
}


def load_config(config_path: str = None) -> dict:
    """Load configuration from YAML file"""
    if config_path:
        config_file = Path(config_path)
    else:
        config_file = Path('config.yaml')

    if config_file.exists():
        with open(config_file, 'r') as f:
            user_config = yaml.safe_load(f)
            # Merge with defaults
            config = DEFAULT_CONFIG.copy()
            if user_config:
                config.update(user_config)
            return config

    return DEFAULT_CONFIG


@click.group()
@click.version_option(version="3.0.0")
def cli():
    """
    Writeup Miner - Multi-source security writeup aggregator

    Fast, modern tool for collecting security writeups from multiple sources.
    """
    pass


@cli.command()
@click.option('--config', '-c', help='Path to config file', default=None)
@click.option('--update', '-u', is_flag=True, help='Update mode: add all feeds without filtering')
def fetch(config, update):
    """Fetch new writeups from all configured sources"""
    asyncio.run(_fetch_articles(config, update))


async def _fetch_articles(config_path, update_mode):
    """Async fetch implementation"""
    config = load_config(config_path)

    # Initialize database
    db_path = Path(config['database']['path']).expanduser()
    db = Database(str(db_path))

    # Banner
    console.print(Panel.fit(
        "[bold cyan]Writeup Miner v3.0[/bold cyan]\n"
        "[dim]Multi-source security writeup aggregator[/dim]",
        border_style="cyan"
    ))

    # Initialize components
    perf = config['performance']
    fetcher_config = {
        'max_concurrent': perf['concurrent_requests'],
        'rate_limit': perf['rate_limit_delay'],
        'timeout': perf['request_timeout'],
        'retry_attempts': perf['retry_attempts']
    }

    all_articles = []

    with Progress(
        SpinnerColumn(),
        TextColumn("[progress.description]{task.description}"),
        console=console
    ) as progress:

        # Fetch from Medium
        if config['sources']['medium']['enabled']:
            medium_config = config['sources']['medium']
            urls_file = medium_config['urls_file']
            urls = load_urls_from_file(urls_file)

            if not urls:
                console.print("[yellow]⚠ No URLs found in urls file![/yellow]")
            else:
                console.print(f"[dim]Loaded {len(urls)} RSS feeds[/dim]")
                task = progress.add_task("[cyan]Fetching Medium feeds...", total=len(urls))

                async with AsyncFetcher(**fetcher_config) as fetcher:
                    # Fetch all URLs concurrently with progress tracking
                    results = await fetcher.fetch_multiple(urls, progress_callback=lambda: progress.advance(task))

                    # Parse feeds
                    for url, content in results.items():
                        if content:
                            articles = fetcher.parse_rss_feed(content, url)
                            all_articles.extend(articles)

                # Process with Medium source
                medium_source = MediumSource(
                    paywall_bypass=medium_config['paywall_bypass'],
                    freedium_mirror=medium_config['freedium_mirror']
                )
                all_articles = medium_source.process_articles(all_articles)

                progress.update(task, completed=True)
                console.print(f"[green]✓[/green] Fetched {len(all_articles)} articles from Medium")

        # Fetch from GitHub (if enabled)
        if config['sources']['github']['enabled']:
            task = progress.add_task("[cyan]Fetching GitHub repos...", total=None)

            github_source = GitHubSource(config['sources']['github']['repositories'])

            async with AsyncFetcher(**fetcher_config) as fetcher:
                github_articles = await github_source.fetch_repo_feeds(fetcher)
                all_articles.extend(github_articles)

            progress.update(task, completed=True)
            console.print(f"[green]✓[/green] Fetched {len(github_articles)} articles from GitHub")

    if not all_articles:
        console.print("[yellow]No articles fetched.[/yellow]")
        return

    # Apply filters (unless in update mode)
    if not update_mode:
        filter_engine = FilterEngine(
            keywords_file=config['filters']['keywords_file'],
            min_score=config['filters']['min_score']
        )
        filtered_count = len(all_articles)
        all_articles = filter_engine.filter_articles(all_articles)
        filtered_out = filtered_count - len(all_articles)

        if filtered_out > 0:
            console.print(f"[dim]Filtered out {filtered_out} articles[/dim]")

    # Check for new articles and insert
    console.print("[cyan]Checking for new articles...[/cyan]")

    # Fast bulk check
    items = [(a['title'], a['published']) for a in all_articles]
    existing_hashes = db.bulk_check_exists(items)

    # Filter to only new articles
    new_articles = []
    for article in all_articles:
        from hashlib import md5
        article_hash = md5(f"{article['title']}{article['published']}".encode()).hexdigest()
        if article_hash not in existing_hashes:
            new_articles.append(article)

    if new_articles:
        # Bulk insert
        inserted = db.bulk_insert(new_articles)

        console.print(f"\n[bold green]✓ Found {len(new_articles)} new articles![/bold green]")

        # Show sample
        if len(new_articles) > 0:
            console.print("\n[bold]Recent additions:[/bold]")
            for article in new_articles[:5]:
                console.print(f"  • [cyan]{article['title']}[/cyan]")
                console.print(f"    by {article['author']} | {article['source']}")
                console.print(f"    {article['url']}\n")

            if len(new_articles) > 5:
                console.print(f"[dim]...and {len(new_articles) - 5} more[/dim]\n")
    else:
        console.print("[yellow]No new articles found.[/yellow]")


@cli.command()
@click.argument('query', required=False)
@click.option('--author', '-a', help='Filter by author')
@click.option('--tag', '-t', multiple=True, help='Filter by tags')
@click.option('--source', '-s', help='Filter by source')
@click.option('--limit', '-l', default=50, help='Number of results')
@click.option('--config', '-c', help='Path to config file', default=None)
def search(query, author, tag, source, limit, config):
    """Search stored articles"""
    config_data = load_config(config)
    db_path = Path(config_data['database']['path']).expanduser()
    db = Database(str(db_path))

    # Search
    results = db.search(
        query=query,
        author=author,
        tags=list(tag) if tag else None,
        source=source,
        limit=limit
    )

    if not results:
        console.print("[yellow]No results found.[/yellow]")
        return

    console.print(f"\n[bold]Found {len(results)} articles:[/bold]\n")

    for article in results:
        console.print(f"[bold cyan]{article['title']}[/bold cyan]")
        console.print(f"  By: {article['author']} | Source: {article['source']}")
        console.print(f"  URL: {article['url']}")

        if article['tags']:
            tags_str = ', '.join(article['tags'][:5])
            console.print(f"  Tags: {tags_str}")

        console.print()


@cli.command()
@click.option('--config', '-c', help='Path to config file', default=None)
def stats(config):
    """Show database statistics"""
    config_data = load_config(config)
    db_path = Path(config_data['database']['path']).expanduser()
    db = Database(str(db_path))

    stats_data = db.get_stats()

    # Main stats
    console.print("\n[bold cyan]Database Statistics[/bold cyan]\n")
    console.print(f"[bold]Total Articles:[/bold] {stats_data['total_articles']}")

    # By source
    if stats_data['by_source']:
        console.print("\n[bold]By Source:[/bold]")
        for source, count in stats_data['by_source'].items():
            console.print(f"  {source}: {count}")

    # Top authors
    if stats_data['top_authors']:
        console.print("\n[bold]Top Authors:[/bold]")
        table = Table(show_header=True, header_style="bold cyan", box=box.SIMPLE)
        table.add_column("Author", style="cyan")
        table.add_column("Articles", justify="right")

        for author, count in stats_data['top_authors'][:10]:
            table.add_row(author, str(count))

        console.print(table)

    # Recent activity
    if stats_data['recent_activity']:
        console.print("\n[bold]Recent Activity (Last 7 Days):[/bold]")
        for date, count in sorted(stats_data['recent_activity'].items(), reverse=True):
            console.print(f"  {date}: {count} articles")

    console.print()


@cli.command()
@click.option('--format', '-f', type=click.Choice(['json', 'markdown', 'html']), default='html', help='Export format')
@click.option('--output', '-o', required=True, help='Output file path')
@click.option('--limit', '-l', default=1000, help='Number of articles to export')
@click.option('--config', '-c', help='Path to config file', default=None)
def export(format, output, limit, config):
    """Export articles to various formats"""
    config_data = load_config(config)
    db_path = Path(config_data['database']['path']).expanduser()
    db = Database(str(db_path))

    console.print(f"[cyan]Exporting articles to {format}...[/cyan]")

    # Get articles
    articles = db.search(limit=limit)

    if not articles:
        console.print("[yellow]No articles to export.[/yellow]")
        return

    # Export based on format
    if format == 'json':
        JSONExporter.export(articles, output)
    elif format == 'markdown':
        MarkdownExporter.export_report(articles, output)
    elif format == 'html':
        HTMLExporter.export(articles, output)

    console.print(f"[green]✓ Exported {len(articles)} articles to {output}[/green]")


@cli.command()
@click.option('--config', '-c', help='Path to config file', default=None)
def init(config):
    """Initialize configuration and database"""
    # Create config file
    config_path = Path(config) if config else Path('config.yaml')

    if config_path.exists():
        console.print(f"[yellow]Config file already exists: {config_path}[/yellow]")
    else:
        with open(config_path, 'w') as f:
            yaml.dump(DEFAULT_CONFIG, f, default_flow_style=False, sort_keys=False)
        console.print(f"[green]✓ Created config file: {config_path}[/green]")

    # Create directories
    Path('res').mkdir(exist_ok=True)
    Path('exports').mkdir(exist_ok=True)

    # Create database
    config_data = load_config(str(config_path))
    db_path = Path(config_data['database']['path']).expanduser()
    db = Database(str(db_path))

    console.print(f"[green]✓ Initialized database: {db_path}[/green]")
    console.print("\n[bold cyan]Setup complete![/bold cyan]")
    console.print("\nNext steps:")
    console.print("  1. Add RSS URLs to res/urls.txt")
    console.print("  2. Add filter keywords to res/filters.txt (optional)")
    console.print("  3. Run: writeup-miner fetch")


def main():
    """Entry point"""
    cli()


if __name__ == '__main__':
    main()

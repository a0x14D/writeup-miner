from setuptools import setup, find_packages

with open("README.md", "r", encoding="utf-8") as fh:
    long_description = fh.read()

setup(
    name="writeup-miner",
    version="3.0.0",
    author="Spix0r",
    description="Multi-source security writeup aggregator with paywall bypass",
    long_description=long_description,
    long_description_content_type="text/markdown",
    url="https://github.com/Spix0r/writeup-miner",
    packages=find_packages(),
    classifiers=[
        "Development Status :: 4 - Beta",
        "Intended Audience :: Information Technology",
        "Topic :: Security",
        "License :: OSI Approved :: MIT License",
        "Programming Language :: Python :: 3",
        "Programming Language :: Python :: 3.8",
        "Programming Language :: Python :: 3.9",
        "Programming Language :: Python :: 3.10",
        "Programming Language :: Python :: 3.11",
        "Programming Language :: Python :: 3.12",
    ],
    python_requires=">=3.8",
    install_requires=[
        "feedparser>=6.0.11",
        "aiohttp>=3.9.0",
        "asyncio-throttle>=1.0.2",
        "click>=8.1.7",
        "rich>=13.7.0",
        "pyyaml>=6.0.1",
        "beautifulsoup4>=4.12.3",
        "jinja2>=3.1.3",
        "markdown>=3.5.2",
    ],
    entry_points={
        "console_scripts": [
            "writeup-miner=writeup_miner.cli:main",
        ],
    },
)

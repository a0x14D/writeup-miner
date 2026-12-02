package com.writeup.miner.data.remote

import com.writeup.miner.data.local.entity.ArticleEntity

object SampleArticles {
    fun getInitialArticles(): List<ArticleEntity> {
        return listOf(
            ArticleEntity.create(
                title = "Voucher Reuse Vulnerability: How a Single Promotional QR Code Could Credit Multiple Wallets",
                author = "Sneha Choudhary",
                url = "https://medium.com/@neh_7/voucher-reuse-vulnerability-how-a-single-promotional-qr-code-could-credit-multiple-wallets-03222fea52d2",
                publishedDate = "2026-12-02 17:24:00",
                fetchedAt = "2026-12-02 18:00:00",
                tags = "application-security,cybersecurity,business-logic,bug-bounty",
                source = "medium",
                contentPreview = "An Application Security perspective on QR-based voucher redemption, replay attacks, and business logic vulnerabilities in payment systems."
            ),
            ArticleEntity.create(
                title = "My first bug bounty report was a duplicate. Here is what I changed.",
                author = "Chetan Biranje",
                url = "https://chetanbiranje.medium.com/my-first-bug-bounty-report-was-a-duplicate-here-is-what-i-changed-0ca0e3d234ed",
                publishedDate = "2026-12-02 18:02:42",
                fetchedAt = "2026-12-02 18:00:00",
                tags = "bug-bounty,infosec,cybersecurity",
                source = "medium",
                contentPreview = "I am a cybersecurity researcher. I started bug bounty research a few weeks ago on HackerOne and learned valuable lessons from duplicate reports."
            ),
            ArticleEntity.create(
                title = "Bug Bounty Recon for Beginners: A Simple Pipeline from Subdomain Enumeration to Manual Testing",
                author = "Maviya Akhtar",
                url = "https://medium.com/@maviyaakhtar8/bug-bounty-recon-for-beginners-a-simple-pipeline-from-subdomain-enumeration-to-manual-testing-36ac8a5d0e07",
                publishedDate = "2026-12-02 16:30:00",
                fetchedAt = "2026-12-02 18:00:00",
                tags = "bug-bounty,recon,subdomains,pentesting",
                source = "medium",
                contentPreview = "A beginner-friendly, step-by-step guide to discovering subdomains, resolving DNS, identifying attack surfaces, and finding vulnerabilities."
            ),
            ArticleEntity.create(
                title = "Account Takeover via OAuth Misconfiguration and Redirect URI Manipulation",
                author = "Alex Rivera",
                url = "https://medium.com/@alexrivera/account-takeover-via-oauth-misconfiguration-redirect-uri-manipulation-912a7711",
                publishedDate = "2026-12-01 14:15:00",
                fetchedAt = "2026-12-02 18:00:00",
                tags = "oauth,account-takeover,web-security,bug-bounty",
                source = "medium",
                contentPreview = "How a flaw in wildcard URI matching permitted token leakage and resulted in a $5,000 bounty award on a top target."
            ),
            ArticleEntity.create(
                title = "Bypassing WAF Rules for Stored XSS in Modern React Applications",
                author = "David Sec",
                url = "https://medium.com/@davidsec/bypassing-waf-rules-for-stored-xss-in-modern-react-applications-f88a992",
                publishedDate = "2026-11-30 11:45:00",
                fetchedAt = "2026-12-02 18:00:00",
                tags = "xss,waf-bypass,react,bug-bounty",
                source = "medium",
                contentPreview = "Analyzing how subtle character encodings and DOM innerHTML assignments bypassed Cloudflare WAF protections."
            )
        )
    }
}

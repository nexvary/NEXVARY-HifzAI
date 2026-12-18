import re
from html.parser import HTMLParser
from pathlib import Path
import unittest


class Page(HTMLParser):
    def __init__(self):
        super().__init__()
        self.tags = []

    def handle_starttag(self, tag, attrs):
        self.tags.append((tag, dict(attrs)))


class PreviewTest(unittest.TestCase):
    def test_no_download_external_resources_or_submission(self):
        raw = Path('docs/preview/index.html').read_text()
        page = Page()
        page.feed(raw)
        self.assertIn("default-src 'none'", raw)
        self.assertNotRegex(raw.lower(), r'url\(|@import|https?:')
        ids = {attrs.get('id') for tag, attrs in page.tags}
        for tag, attrs in page.tags:
            self.assertNotIn(tag, ('form','script','object','iframe','embed'))
            self.assertFalse(any(key.startswith('on') or key in ('src','download') for key in attrs))
            if 'href' in attrs:
                self.assertTrue(attrs['href'].startswith('#') and attrs['href'][1:] in ids)
        version = re.search(r'versionName = "([^"]+)"', Path('app/build.gradle.kts').read_text())[1]
        self.assertIn(version, raw)
        self.assertIn('lang="ar" dir="rtl"', raw)
        self.assertIn('lang="en" dir="ltr"', raw)

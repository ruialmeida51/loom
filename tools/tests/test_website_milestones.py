import io
import json
from pathlib import Path
import sys
import tempfile
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from build_legal_site import build
from website_milestones import fetch_milestones


def answering(value):
    return lambda request, timeout: io.BytesIO(json.dumps(value).encode())


class WebsiteMilestonesTest(unittest.TestCase):
    def home(self, milestones):
        with tempfile.TemporaryDirectory() as folder:
            build(Path(folder), milestones=milestones)
            return (Path(folder) / 'index.html').read_text()

    def test_reads_rounded_totals(self):
        totals = {'households': 10, 'people': 20}
        self.assertEqual(totals, fetch_milestones(answering([totals])))

    def test_shows_nothing_without_usable_totals(self):
        for answer in ([], {}, [{'households': 9, 'people': 20}], [{'households': 10}], [{'households': '<b>', 'people': 20}]):
            self.assertIsNone(fetch_milestones(answering(answer)), answer)

    def test_a_failed_request_still_builds_the_site(self):
        def offline(request, timeout):
            raise OSError('offline')
        self.assertIsNone(fetch_milestones(offline))
        self.assertNotIn('class="milestones"', self.home(None))

    def test_home_page_words_the_milestones(self):
        page = self.home({'households': 1500, 'people': 3000})
        self.assertIn('<strong>1,500+</strong><span>households run on Loom</span>', page)
        self.assertIn('<strong>3,000+</strong><span>people sharing a home</span>', page)


if __name__ == '__main__':
    unittest.main()

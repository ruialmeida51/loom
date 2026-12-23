from pathlib import Path
import sys
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from plan_ci import JOBS, plan, was_tested


class PlanCiTest(unittest.TestCase):
    def jobs(self, *paths, **options):
        return {job for job, needed in plan(paths, **options).items() if needed}

    def test_documents_and_the_website_need_only_fast_checks(self):
        self.assertEqual(set(), self.jobs('README.md', 'docs/a/b.md', 'legal-site/README.md', 'tools/build_legal_site.py'))

    def test_each_area_runs_its_own_jobs(self):
        self.assertEqual({'backend'}, self.jobs('supabase/migrations/1.sql', 'docs/backend.md'))
        self.assertEqual({'android'}, self.jobs('androidApp/src/Main.kt'))
        self.assertEqual({'ios', 'ios_release'}, self.jobs('iosApp/iosApp/App.swift'))
        self.assertEqual({'android', 'ios'}, self.jobs('shared/core/src/A.kt'))
        self.assertEqual({'android', 'ios', 'ios_release'}, self.jobs('shared/core/build.gradle.kts'))
        self.assertEqual({'android'}, self.jobs('androidApp/build.gradle.kts'))

    def test_unknown_files_and_ci_changes_are_tested(self):
        self.assertEqual({'android', 'ios'}, self.jobs('something/new.bin'))
        self.assertEqual({'android', 'ios'}, self.jobs('config/loom-legal.properties'))
        self.assertEqual(set(JOBS), self.jobs('README.md', '.github/workflows/ci.yml'))

    def test_main_builds_the_ios_release_without_repeating_the_pull_request(self):
        self.assertEqual({'android', 'ios', 'ios_release'}, self.jobs('shared/core/src/A.kt', on_main=True))
        self.assertEqual({'ios_release'}, self.jobs('shared/core/src/A.kt', on_main=True, already_tested=True))
        self.assertEqual(set(), self.jobs('README.md', on_main=True))

    def test_only_identical_files_with_a_green_run_count_as_tested(self):
        def api(head_tree, runs):
            answers = {
                'commits/merge': {'commit': {'tree': {'sha': 'tree'}}},
                'commits/merge/pulls': [{'head': {'sha': 'head'}}],
                'commits/head': {'commit': {'tree': {'sha': head_tree}}},
            }
            return lambda path: answers.get(path, {'total_count': runs})
        self.assertTrue(was_tested('merge', api('tree', 1)))
        self.assertFalse(was_tested('merge', api('tree', 0)))
        self.assertFalse(was_tested('merge', api('other', 1)))


if __name__ == '__main__':
    unittest.main()

import shutil
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
NOTES = Path('shared/features/notes/src/commonMain')
PRESENTATION = NOTES / 'kotlin/com/eyther/lumbridge/features/notes/presentation'


class AuditProjectTest(unittest.TestCase):
    """Runs the audit on a copy of the tracked sources with one thing broken in it."""

    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.copy = Path(folder.name)
        tracked = subprocess.run(
            ['git', 'ls-files', '-co', '--exclude-standard', '--',
             '*.kt', '*.kts', '*.xml', '*.plist', 'tools'],
            cwd=ROOT, check=True, capture_output=True, text=True,
        ).stdout.splitlines()
        for name in tracked:
            if (ROOT / name).is_file():
                (self.copy / name).parent.mkdir(parents=True, exist_ok=True)
                shutil.copyfile(ROOT / name, self.copy / name)

    def audit(self):
        script = self.copy / 'tools/audit_project.py'
        run = subprocess.run([sys.executable, str(script)], capture_output=True, text=True)
        return run.stdout + run.stderr

    def add_component(self, line):
        path = self.copy / PRESENTATION / 'components/AuditSample.kt'
        path.write_text(
            'package com.eyther.lumbridge.features.notes.presentation.components\n\n'
            f'private fun sample() {{\n    {line}\n}}\n'
        )

    def test_copy_named_in_an_argument_is_found(self):
        for argument in ('text', 'title', 'label', 'contentDescription'):
            self.add_component(f'Row({argument} = "Save it")')
            self.assertIn('Hardcoded UI copy', self.audit(), argument)

    def test_copy_around_a_value_is_found(self):
        for value in ('$count items', '${list.size} items', 'Hello $name'):
            self.add_component(f'Row(text = "{value}")')
            self.assertIn('Hardcoded UI copy', self.audit(), value)

    def test_symbols_and_data_in_an_argument_are_not_copy(self):
        self.add_component('Row(text = "·", label = "$name, ${day.month}", title = "")')
        self.assertNotIn('Hardcoded UI copy', self.audit())

    def test_a_module_without_a_portuguese_catalog_is_found(self):
        (self.copy / NOTES / 'composeResources/values-pt/strings.xml').unlink()
        self.assertIn('No Portuguese catalog beside', self.audit())


if __name__ == '__main__':
    unittest.main()

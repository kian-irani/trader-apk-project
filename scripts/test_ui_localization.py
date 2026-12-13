#!/usr/bin/env python3
"""Regression tests for the incremental Kotlin UI localization guard."""
from __future__ import annotations

import unittest

from ui_localization_policy import kotlin_persian_string_lines


class KotlinPersianStringScannerTests(unittest.TestCase):
    def test_detects_persian_in_regular_and_raw_string_literals(self) -> None:
        source = (
            'val title = "امروز"\n'
            'val description = """\n'
            '    خواب و عادت‌ها\n'
            '"""\n'
        )
        self.assertEqual([(1, 5), (2, 11)], kotlin_persian_string_lines(source))

    def test_ignores_line_block_and_nested_block_comments(self) -> None:
        source = (
            '// "امروز"\n'
            '/* "خواب" /* "ترید" */ still comment */\n'
            'val label = "Today"\n'
        )
        self.assertEqual([], kotlin_persian_string_lines(source))

    def test_ignores_character_literals(self) -> None:
        source = "val letter = 'م'\nval ascii = 'A'\n"
        self.assertEqual([], kotlin_persian_string_lines(source))

    def test_decodes_unicode_escapes_before_checking(self) -> None:
        source = r'val label = "\u0645\u0631\u062D\u0628\u0627"'
        self.assertEqual([(1, 5)], kotlin_persian_string_lines(source))

    def test_does_not_treat_escaped_backslash_as_unicode_escape(self) -> None:
        source = r'val label = "\\u0645"'
        self.assertEqual([], kotlin_persian_string_lines(source))

    def test_reports_the_opening_line_of_multiline_raw_string(self) -> None:
        source = 'val label = """first line\nsecond line\nسلام\n"""\n'
        self.assertEqual([(1, 4)], kotlin_persian_string_lines(source))

    def test_tracks_physical_lines_after_escaped_newline(self) -> None:
        source = 'val label = "first\\\n second"\nval greeting = "سلام"\n'
        self.assertEqual([(3, 4)], kotlin_persian_string_lines(source))

    def test_accepts_english_ui_strings(self) -> None:
        source = 'Text("Today")\nText("Trading performance")\n'
        self.assertEqual([], kotlin_persian_string_lines(source))


if __name__ == "__main__":
    unittest.main()

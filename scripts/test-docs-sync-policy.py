#!/usr/bin/env python3
"""Regression tests for the documentation rules in OPERATING_MANUAL section 4."""
from __future__ import annotations

import unittest

from docs_sync_policy import milestone_table_errors, offline_first_errors, schema_version_errors


ROOM_SOURCE = "abstract class TraderDatabase : RoomDatabase() { companion object { const val SCHEMA_VERSION = 10 } }"
BACKUP_SOURCE = "object FullAppBackupCodec { const val SCHEMA_VERSION = 7 }"
CURRENT_DOCUMENTS = {
    "README.md": "Room schema v10; full-app backup codec v7.",
    "README.fa.md": "Room schema v10؛ full-app backup codec v7.",
    "docs/FEATURES.md": "Room schema فعلی v10؛ Backup codec v7.",
    "docs/STATUS.md": "Room schema فعلی v10؛ full-app backup codec v7.",
}


class SchemaParityTests(unittest.TestCase):
    def test_matching_source_and_all_public_schema_versions_pass(self) -> None:
        self.assertEqual([], schema_version_errors(ROOM_SOURCE, BACKUP_SOURCE, CURRENT_DOCUMENTS))

    def test_stale_room_schema_is_reported_for_its_document(self) -> None:
        documents = dict(CURRENT_DOCUMENTS)
        documents["README.fa.md"] = "Room schema v8؛ full-app backup codec v7."
        errors = schema_version_errors(ROOM_SOURCE, BACKUP_SOURCE, documents)
        self.assertTrue(any("README.fa.md" in error and "Room schema" in error for error in errors))

    def test_stale_backup_codec_is_reported_for_its_document(self) -> None:
        documents = dict(CURRENT_DOCUMENTS)
        documents["docs/FEATURES.md"] = "Room schema v10؛ Backup codec v5."
        errors = schema_version_errors(ROOM_SOURCE, BACKUP_SOURCE, documents)
        self.assertTrue(any("FEATURES.md" in error and "backup codec" in error for error in errors))

    def test_missing_or_conflicting_document_versions_fail_closed(self) -> None:
        documents = dict(CURRENT_DOCUMENTS)
        documents["README.md"] = "This release is offline-first."
        errors = schema_version_errors(ROOM_SOURCE, BACKUP_SOURCE, documents)
        self.assertTrue(any("README.md" in error and "Room schema" in error for error in errors))
        self.assertTrue(any("README.md" in error and "backup codec" in error for error in errors))
        documents["README.md"] = "Room schema v10 and Room schema v8; backup codec v7."
        errors = schema_version_errors(ROOM_SOURCE, BACKUP_SOURCE, documents)
        self.assertTrue(any("README.md" in error and "Room schema" in error for error in errors))

    def test_missing_or_ambiguous_source_constant_fails_closed(self) -> None:
        errors = schema_version_errors(
            "abstract class TraderDatabase : RoomDatabase()",
            BACKUP_SOURCE,
            CURRENT_DOCUMENTS,
        )
        self.assertTrue(any("RoomStorage.kt" in error for error in errors))


class MilestoneTableTests(unittest.TestCase):
    VALID = """| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| NATIVE-10 | Partial | persistence is open |
| NATIVE-11 | Implemented | physical SAF acceptance remains |
"""

    def test_canonical_table_with_normalized_states_passes(self) -> None:
        self.assertEqual([], milestone_table_errors(self.VALID))

    def test_missing_table_fails(self) -> None:
        self.assertTrue(milestone_table_errors("No milestone information."))

    def test_wrong_column_count_fails(self) -> None:
        document = self.VALID.replace("| NATIVE-10 | Partial | persistence is open |",
                                      "| NATIVE-10 | Partial | persistence | extra |")
        self.assertTrue(milestone_table_errors(document))

    def test_broken_separator_fails(self) -> None:
        self.assertTrue(milestone_table_errors(self.VALID.replace("|---|---|---|", "|---|---|")))

    def test_unknown_state_and_duplicate_id_fail(self) -> None:
        unknown = self.VALID.replace("| NATIVE-10 | Partial |", "| NATIVE-10 | In progress |")
        self.assertTrue(any("unsupported" in error for error in milestone_table_errors(unknown)))
        duplicate = self.VALID + "| NATIVE-10 | Blocked | duplicate row |\n"
        self.assertTrue(any("unique" in error for error in milestone_table_errors(duplicate)))


class OfflineFirstPolicyTests(unittest.TestCase):
    def test_current_public_docs_declare_offline_first_scope(self) -> None:
        documents = {
            "README.md": "The current product is local-first and offline-first.",
            "README.fa.md": "محصول فعلی Offline-first است.",
            "docs/FEATURES.md": "| Offline/local-first | No backend in the MVP |",
            "docs/STATUS.md": "Native Android remains Offline-first.",
        }
        self.assertEqual([], offline_first_errors(documents))

    def test_missing_offline_first_boundary_is_reported(self) -> None:
        documents = {
            "README.md": "The app is offline-first.",
            "docs/FEATURES.md": "Backend capabilities may be added.",
        }
        errors = offline_first_errors(documents)
        self.assertEqual(1, len(errors))
        self.assertIn("FEATURES.md", errors[0])


if __name__ == "__main__":
    unittest.main()

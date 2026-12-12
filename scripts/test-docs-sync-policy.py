#!/usr/bin/env python3
"""Regression tests for deterministic documentation sync policies."""
from __future__ import annotations

import unittest

from docs_sync_policy import (
    all_milestone_ids,
    classify_milestone_state,
    donation_wallet_errors,
    milestone_ids,
    milestone_parity_errors,
    offline_first_errors,
    schema_version_errors,
    table_milestone_states,
)


ROOM_SOURCE = "abstract class TraderDatabase : RoomDatabase() { companion object { const val SCHEMA_VERSION = 10 } }"
BACKUP_SOURCE = "object FullAppBackupCodec { const val SCHEMA_VERSION = 7 }"
CURRENT_DOCUMENTS = {
    "README.md": "Room schema v10; full-app backup codec v7.",
    "README.fa.md": "Room schema v10؛ full-app backup codec v7.",
    "docs/FEATURES.md": "Room schema فعلی v10؛ Backup codec v7.",
    "docs/STATUS.md": "Room schema فعلی v10؛ Backup codec v7.",
    "docs/BUILD_AND_TEST.md": "Room schema v10; Full-app backup codec v7.",
}


class SchemaParityTests(unittest.TestCase):
    def test_matching_source_and_public_schema_versions_pass(self) -> None:
        self.assertEqual([], schema_version_errors(ROOM_SOURCE, BACKUP_SOURCE, CURRENT_DOCUMENTS))

    def test_stale_room_schema_is_reported_for_its_document(self) -> None:
        documents = dict(CURRENT_DOCUMENTS)
        documents["README.fa.md"] = "Room schema v8؛ full-app backup codec v7."
        errors = schema_version_errors(ROOM_SOURCE, BACKUP_SOURCE, documents)
        self.assertTrue(any("README.fa.md" in error and "Room schema" in error for error in errors))

    def test_stale_backup_codec_is_reported_for_its_document(self) -> None:
        documents = dict(CURRENT_DOCUMENTS)
        documents["docs/BUILD_AND_TEST.md"] = "Room schema v10; Full-app backup codec v5."
        errors = schema_version_errors(ROOM_SOURCE, BACKUP_SOURCE, documents)
        self.assertTrue(any("BUILD_AND_TEST.md" in error and "backup codec" in error for error in errors))

    def test_missing_or_conflicting_document_version_fails_closed(self) -> None:
        documents = dict(CURRENT_DOCUMENTS)
        documents["README.md"] = "Persistence remains local-first."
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


class MilestoneParsingTests(unittest.TestCase):
    def test_milestone_ranges_expand_to_each_identifier(self) -> None:
        row = "| UX-00…UX-07 | Native UX | Partial |"
        self.assertEqual({f"UX-{index:02d}" for index in range(8)}, milestone_ids(row))
        self.assertEqual({f"UX-{index:02d}" for index in range(8)}, all_milestone_ids(row))

    def test_english_and_persian_states_normalize_consistently(self) -> None:
        self.assertEqual("implemented", classify_milestone_state("ادغام شده"))
        self.assertEqual("partial", classify_milestone_state("Partial; device QA remains"))
        self.assertEqual("blocked", classify_milestone_state("مسدود"))

    def test_milestone_table_maps_state_columns(self) -> None:
        document = "| ID | Scope | State |\n|---|---|---|\n| NATIVE-13 | Security | Partial; audit open |"
        self.assertEqual({"NATIVE-13": "partial"}, table_milestone_states(document))


class MilestoneParityTests(unittest.TestCase):
    def test_matching_bilingual_milestone_states_pass(self) -> None:
        english = "| Milestone | Scope | State |\n|---|---|---|\n| NATIVE-14 | Legacy archive | Partial; device smoke remains |"
        persian = "| شناسه | دامنه | وضعیت |\n|---|---|---|\n| NATIVE-14 | آرشیو Legacy | ناقص؛ تست دستگاه باز است |"
        status = "| شناسه | وضعیت نرمال‌شده | باقی‌مانده |\n|---|---|---|\n| NATIVE-14 | Partial | device smoke remains |"
        self.assertEqual([], milestone_parity_errors(english, persian, status))

    def test_state_disagreement_between_readmes_fails(self) -> None:
        english = "| Milestone | Scope | State |\n|---|---|---|\n| NATIVE-14 | Legacy archive | Partial |"
        persian = "| شناسه | دامنه | وضعیت |\n|---|---|---|\n| NATIVE-14 | آرشیو Legacy | ادغام شده |"
        status = "| ID | State | Remaining |\n|---|---|---|\n| NATIVE-14 | Partial | device QA |"
        errors = milestone_parity_errors(english, persian, status)
        self.assertTrue(any("differs between languages" in error for error in errors))

    def test_status_must_contain_a_normalized_state_for_every_readme_milestone(self) -> None:
        english = "| Milestone | Scope | State |\n|---|---|---|\n| UX-00…UX-07 | Native UX | Partial |"
        persian = "| شناسه | دامنه | وضعیت |\n|---|---|---|\n| UX-00…UX-07 | رابط Native | ناقص |"
        status = "UX-00…UX-07 has some implementation, but no normalized state."
        errors = milestone_parity_errors(english, persian, status)
        self.assertTrue(any("no normalized state" in error for error in errors))

    def test_narrative_ux_range_in_status_expands_to_partial_states(self) -> None:
        english = "| Milestone | Scope | State |\n|---|---|---|\n| UX-00…UX-07 | Native UX | Partial |"
        persian = "| شناسه | دامنه | وضعیت |\n|---|---|---|\n| UX-00…UX-07 | رابط Native | ناقص |"
        status = "UX-00…UX-07 implementation is Partial; Heavy review remains."
        self.assertEqual([], milestone_parity_errors(english, persian, status))


class DonationParityTests(unittest.TestCase):
    def test_public_wallet_copies_must_match_exactly(self) -> None:
        address = "T" + "A" * 33
        documents = {
            "README.md": f"TRC20: {address}",
            "README.fa.md": f"TRC20: {address}",
            "docs/community/DONATE.md": f"TRC20: {address}",
        }
        self.assertEqual([], donation_wallet_errors(documents))

    def test_missing_or_changed_wallet_is_reported(self) -> None:
        address = "T" + "A" * 33
        documents = {
            "README.md": f"TRC20: {address}",
            "README.fa.md": "آدرس ثبت نشده",
            "docs/community/DONATE.md": f"TRC20: {address}",
        }
        errors = donation_wallet_errors(documents)
        self.assertTrue(any("README.fa.md" in error for error in errors))


if __name__ == "__main__":
    unittest.main()

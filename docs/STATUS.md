# وضعیت جاری پروژه

State: Active delivery — Native Android، Persian-first و Offline-first.
Room schema v14 · full-app backup codec v11.
CI: MT5-AUTO and REPO-SHOWCASE merged to main; main Android Debug + Room CI was green after PR #402 and #403. M3-M4 is in progress on PR #404; its first run stopped at docs/schema-version drift, not compilation. TRADE-EDIT remains Blocked after two CI fix cycles.

## Milestone states — canonical docs-sync table
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| UX-00…UX-07 | Partial | foundation v2، Today، Trading/Reports، مرور معامله، Settings/ریسک و Welcome/Modules ادغام شده‌اند؛ TRADE-EDIT بازمانده و Blocked است. |
| NATIVE-10 | Partial | exact account+ticket close، audit و Undo یکپارچه شده‌اند؛ lifecycle و Device QA واقعی باز است. |
| NATIVE-10.9 | Implemented | صلاحیت انتخاب معامله برای ثبت خروج در domain guard شده است. |
| NATIVE-11 | Implemented | backup/restore خودکار پیاده شده؛ پذیرش فیزیکی SAF باز است. |
| NATIVE-12 | Partial | صحت محاسبات و UX گزارش‌ها نیازمند ادامه بازبینی است؛ M3-M4 چندحسابی/ارز در حال توسعه است. |
| NATIVE-13 | Partial | audit امنیت، دسترس‌پذیری کامل و Device QA بازند. |
| NATIVE-13.1 | Implemented | regressionهای semantics اجزای مشترک وجود دارند؛ TalkBack واقعی باز است. |
| NATIVE-14 | Partial | Legacy خارج APK و آرشیو شده؛ smoke روی دستگاه باز است. |
| NATIVE-15 | Blocked | RC تا عبور همه Gateهای کیفیت و Device QA آماده نیست. |
| P1-B | Implemented | Migrationهای 7→8 و 8→9 و decode fixture واقعی v1 در Fast Gate تأیید شدند. |
| GOALS-ALERTS | Implemented | هدف‌های هفتگی/ماهانه، تفکیک ارز، صدای هشدار، migration و backup codec سازگار. |
| TRADE-SHOT | Implemented | Photo Picker، JPEG خصوصی حداکثر ۱۶۰۰px، سقف ۲۰ مورد، خروج از backup و پاک‌سازی فایل یتیم تست شده‌اند. |

## Blocked
- TRADE-EDIT: `FullAppRoomBackupRepository.kt:185-186` unresolved reference `TradeRecordAuditCodec` در Android Debug؛ دو چرخه رفع CI مصرف شد.
- NATIVE-15 / RC تا تکمیل Fast Gate، Heavy release gate و Device QA مسدود می‌ماند.

## Needs-User
- Galaxy A53: MT5 grant/revoke/restart، Health Connect، SAF، alarms/Doze/reboot، RTL/TalkBack/font scale و install/upgrade.
- Main ruleset/security settings، required-check configuration، Release edits، production signing و Play Store.
- اجرای branch archive/delete، حذف refs، milestone administration و Dependabot approvals.

## اقدام بعدی
1. تکمیل M3-M4، شامل UI حساب/نماد، انتخاب account پایدار در معامله، گزارش چندحسابی و backup/restore.
2. پس از سبزشدن exact-head Fast Gate، squash-merge PR #404 و اجرای گروه N1-N3.
3. Fast Gate روی exact head شرط merge است؛ Heavy و Device QA جداگانه گزارش شوند.

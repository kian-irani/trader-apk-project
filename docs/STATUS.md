# وضعیت جاری پروژه

State: Active delivery — Native Android، Persian-first و Offline-first.
Room schema v13 (continuous snapshots committed) · full-app backup codec v10.
CI: PRE-0 snapshot v13 was KSP-generated, committed and passed Android Debug + Room schema on its exact PR head. TRADE-EDIT Slice A domain/JVM tests are in progress; persistence, backup v11 and UI remain open.

## Milestone states — canonical docs-sync table
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| UX-00…UX-07 | Partial | foundation v2، Today، Trading/Reports، مرور معامله، Settings/ریسک و Welcome/Modules ادغام شده‌اند؛ TRADE-EDIT Slice A در حال بررسی CI است و persistence/UI باقی است. |
| NATIVE-10 | Partial | parser، structured inbox، exact account+ticket close، audit و Undo یکپارچه شده‌اند؛ Device QA و lifecycle واقعی باز است. |
| NATIVE-10.9 | Implemented | صلاحیت انتخاب معامله برای ثبت خروج در domain guard شده است. |
| NATIVE-11 | Implemented | backup/restore خودکار پیاده شده؛ پذیرش فیزیکی SAF باز است. |
| NATIVE-12 | Partial | صحت محاسبات و UX گزارش‌ها نیازمند ادامه بازبینی است. |
| NATIVE-13 | Partial | audit امنیت، دسترس‌پذیری کامل و Device QA بازند. |
| NATIVE-13.1 | Implemented | regressionهای semantics اجزای مشترک وجود دارند؛ TalkBack واقعی باز است. |
| NATIVE-14 | Partial | Legacy خارج APK و آرشیو شده؛ smoke روی دستگاه باز است. |
| NATIVE-15 | Blocked | RC تا عبور همه Gateهای کیفیت و Device QA آماده نیست. |
| P1-B | Implemented | Migrationهای 7→8 و 8→9 و decode fixture واقعی v1 در Fast Gate تأیید شدند. |
| GOALS-ALERTS | Implemented | هدف‌های هفتگی/ماهانه، تفکیک ارز، ثبت صدای هشدار، migration و backup codec سازگار؛ تست مرز دوره و داده ناموجود. |
| TRADE-SHOT | Implemented | Photo Picker، JPEG خصوصی حداکثر ۱۶۰۰px، سقف ۲۰ مورد، خروج از backup، پاک‌سازی فایل یتیم و تست lifecycle/migration. |

## Blocked
- TRADE-EDIT: Slice A domain و تست‌ها روی شاخه مستقل آماده بررسی است؛ هنوز CI موفق exact-head ندارد. Slice B شامل migration 13→14، history اتمیک و افزایش نسخه backup codec باقی مانده‌اند؛ Slice C شامل UI fa/en نیز باز است.
- گروه‌های باز و وابستگی‌ها فقط در PLAN نگه‌داری می‌شوند؛ P1-B دیگر Blocked نیست.
- NATIVE-15 / RC تا تکمیل Fast Gate، Heavy release gate و Device QA مسدود می‌ماند.

## Needs-User
- Galaxy A53: MT5 grant/revoke/restart، Health Connect، SAF، alarms/Doze/reboot، RTL/TalkBack/font scale و install/upgrade.
- Main ruleset/security settings، required-check configuration، Release edits، production signing و Play Store.
- اجرای branch archive/delete، حذف refs، milestone administration و Dependabot approvals.

## اقدام بعدی
1. اتمام و ادغام Slice A فقط پس از CI سبز exact-head؛ سپس Slice B و Slice C در PRهای جدا.
2. REPO-SHOWCASE، سپس M3-M4 و گروه‌های Ready بعدی طبق PLAN.
3. Fast Gate روی exact head شرط merge است؛ Heavy و Device QA جداگانه گزارش شوند.

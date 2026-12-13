# وضعیت جاری پروژه

State: Active delivery — Native Android، Persian-first و Offline-first.
Room schema v13 · full-app backup codec v10.
CI: MT5-AUTO passed Android Debug + Room schema on its exact pre-merge head and was squash-merged; TRADE-EDIT implementation was removed during recovery after two CI fix cycles.

## Milestone states — canonical docs-sync table
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| UX-00…UX-07 | Partial | foundation v2، Today، Trading/Reports، مرور معامله، Settings/ریسک و Welcome/Modules ادغام شده‌اند؛ TRADE-EDIT بازمانده و Blocked است. |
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
- TRADE-EDIT: previous attempt was removed during main recovery after two CI fix cycles; the required domain, Room history, backup and UI path is absent from main. Reopen only with a smaller vertical slice and fresh exact-head CI evidence.
- گروه‌های باز و وابستگی‌ها فقط در PLAN نگه‌داری می‌شوند؛ P1-B دیگر Blocked نیست.
- NATIVE-15 / RC تا تکمیل Fast Gate، Heavy release gate و Device QA مسدود می‌ماند.

## Needs-User
- Galaxy A53: MT5 grant/revoke/restart، Health Connect، SAF، alarms/Doze/reboot، RTL/TalkBack/font scale و install/upgrade.
- Main ruleset/security settings، required-check configuration، Release edits، production signing و Play Store.
- اجرای branch archive/delete، حذف refs، milestone administration و Dependabot approvals.

## اقدام بعدی
1. REPO-SHOWCASE طبق معیارهای ریز PLAN.
2. سپس M3-M4 و گروه‌های Ready بعدی طبق ترتیب PLAN.
3. Fast Gate روی exact head شرط merge است؛ Heavy و Device QA جداگانه گزارش شوند.

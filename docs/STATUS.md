# وضعیت جاری پروژه

State: Active delivery — Native Android، Persian-first و Offline-first.
Room schema v14 (KSP snapshot pending) · full-app backup codec v11.
CI: PRE-0 snapshot v13 و App Lock foundation هر دو روی exact head در Fast Gate سبز شده‌اند. TRADE-EDIT Slice A روی main است؛ B1 persistence/backup در حال آماده‌سازی است و هنوز snapshot v14 یا CI سبز exact-head ندارد.

## Milestone states — canonical docs-sync table
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| UX-00…UX-07 | Partial | foundation v2، Today، Trading/Reports، مرور معامله، Settings/ریسک و Welcome/Modules ادغام شده‌اند؛ Trade Edit domain کامل است و persistence/UI باقی است. |
| NATIVE-10 | Partial | parser، structured inbox، exact account+ticket close، audit و Undo یکپارچه شده‌اند؛ Device QA و lifecycle واقعی باز است. |
| NATIVE-10.9 | Implemented | صلاحیت انتخاب معامله برای ثبت خروج در domain guard شده است. |
| NATIVE-11 | Implemented | backup/restore خودکار پیاده شده؛ پذیرش فیزیکی SAF باز است. |
| NATIVE-12 | Partial | صحت محاسبات و UX گزارش‌ها نیازمند ادامه بازبینی است. |
| NATIVE-13 | Partial | audit امنیت، دسترس‌پذیری کامل و Device QA بازند. |
| NATIVE-13.1 | Implemented | regressionهای semantics اجزای مشترک وجود دارند؛ TalkBack واقعی باز است. |
| NATIVE-14 | Partial | Legacy خارج APK و آرشیو شده؛ smoke روی دستگاه باز است. |
| NATIVE-15 | Blocked | RC تا عبور همه Gateهای کیفیت و Device QA آماده نیست. |
| P1-B | Implemented | migrationهای قبلی و decode fixture واقعی v1 در Fast Gate تأیید شده‌اند. |
| GOALS-ALERTS | Implemented | هدف‌های هفتگی/ماهانه، تفکیک ارز، ثبت صدای هشدار، migration و backup codec سازگار؛ تست مرز دوره و داده ناموجود. |
| TRADE-SHOT | Implemented | Photo Picker، JPEG خصوصی حداکثر ۱۶۰۰px، سقف ۲۰ مورد، خروج از backup، پاک‌سازی فایل یتیم و تست lifecycle/migration. |

## Blocked
- TRADE-EDIT: Slice A ادغام شده است؛ B1 شامل Room 13→14، history append-only و backup v11 هنوز KSP snapshot v14 و Fast Gate exact-head لازم دارد؛ B2 repository/MT5 و Slice C UI fa/en بازند.
- NATIVE-15 / RC تا تکمیل Fast Gate، Heavy release gate و Device QA مسدود می‌ماند.

## Needs-User
- Galaxy A53: MT5 grant/revoke/restart، Health Connect، SAF، alarms/Doze/reboot، RTL/TalkBack/font scale و install/upgrade.
- Main ruleset/security settings، required-check configuration، Release edits، production signing و Play Store.
- اجرای branch archive/delete، حذف refs، milestone administration و Dependabot approvals.

## اقدام بعدی
1. تولید snapshot v14 با KSP و عبور B1 از Android Debug + Room schema روی exact head.
2. سپس B2 repository/MT5 و Slice C fa/en در PRهای جدا.
3. بعد REPO-SHOWCASE، M3-M4، N1-N3 و گروه‌های O طبق PLAN؛ Heavy و Device QA جدا گزارش شوند.

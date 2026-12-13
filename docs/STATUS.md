# وضعیت جاری پروژه

State: Active delivery — Native Android، Persian-first و Offline-first.
Room schema v13 (continuous snapshots committed) · full-app backup codec v10.
CI: Main Fast Gate is green on its exact head. PRE-0 schema v13 was KSP-generated, committed and passed. O1 Keystore/DataStore foundation and repository tests are merged; Compose lock gate and biometric flows remain open.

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
- TRADE-EDIT: Slice A روی main است. B1 شامل migration 13→14، history و backup codec v11 در PR draft است؛ artifact اجرای KSP شامل snapshot 14 است اما فایل هنوز به branch اضافه نشده و Fast Gate exact-head در حال اجراست. B2 repository/MT5 و Slice C UI fa/en بازند.
- REPO-SHOWCASE: دیاگرام روزانه و export renderer در PR مستقل است؛ render gate سبز شده، Android Debug + Room schema هنوز در حال اجراست. README و validator به‌روزرسانی نسخه را بعد از تثبیت B1 می‌گیرند.
- M3-M4: تلاش قبلی با `Unresolved reference: JSONArray` در `FullAppBackupCodecTest.kt:266` شکست خورده؛ پس از تکمیل TRADE-EDIT باید روی main تازه و به sliceهای metadata و sizing تفکیک شود.
- تلاش قدیمی TRADE-EDIT با `Unresolved reference: TradeRecordAuditCodec` و شاخه قدیمی backup با `Unresolved reference: biometric` superseded/Blocked هستند؛ کد آن‌ها بدون CI سبز merge نمی‌شود.
- NATIVE-15 / RC تا تکمیل Fast Gate، Heavy release gate و Device QA مسدود می‌ماند.

## Needs-User
- Galaxy A53: MT5 grant/revoke/restart، Health Connect، SAF، alarms/Doze/reboot، RTL/TalkBack/font scale و install/upgrade.
- Main ruleset/security settings، required-check configuration، Release edits، production signing و Play Store.
- اجرای branch archive/delete، حذف refs، milestone administration و Dependabot approvals.

## اقدام بعدی
1. تکمیل B1 با commit کردن snapshot 14 تولیدشده توسط KSP و عبور Android Debug + Room schema روی exact head؛ سپس B2 و C در PRهای جدا.
2. REPO-SHOWCASE، M3-M4، N1-N3، O1، O6، O2، O4 و O7 طبق ترتیب مالک.
3. Fast Gate exact-head شرط merge است؛ Heavy UI/accessibility و Device QA جدا گزارش می‌شوند.

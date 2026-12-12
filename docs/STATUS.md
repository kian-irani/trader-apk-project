# وضعیت جاری پروژه

State: Active delivery — Native Android، Persian-first و Offline-first.
Room schema v11 · full-app backup codec v8 (v7-compatible decoder).
CI: آخرین اجرای Fast Gate روی main پس از اجرای docs/native validators وارد مرحله Gradle test/assemble شده بود؛ نتیجه نهایی exact-head هنوز تأیید نشده است.

## Milestone states — canonical docs-sync table
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| UX-00…UX-07 | Partial | Design System v2 و بازطراحی کامل جریان‌های اصلی باز است. |
| NATIVE-10 | Partial | parser/domain آماده‌تر از persistence است؛ MT5 semantic fields و exact identity نیازمند تکمیل‌اند. |
| NATIVE-10.9 | Implemented | صلاحیت انتخاب معامله برای ثبت خروج در domain guard شده است. |
| NATIVE-11 | Implemented | backup/restore خودکار پیاده شده؛ پذیرش فیزیکی SAF باز است. |
| NATIVE-12 | Partial | صحت محاسبات و UX گزارش‌ها نیازمند ادامه بازبینی است. |
| NATIVE-13 | Partial | audit امنیت، دسترس‌پذیری کامل و Device QA بازند. |
| NATIVE-13.1 | Implemented | regressionهای semantics اجزای مشترک وجود دارند؛ TalkBack واقعی باز است. |
| NATIVE-14 | Partial | Legacy خارج APK و آرشیو شده؛ smoke روی دستگاه باز است. |
| NATIVE-15 | Blocked | RC تا عبور همه Gateهای کیفیت و Device QA آماده نیست. |
| P1-B | Partial | سه علت persistence با روش fixture-first در PLAN به گروه‌های مستقل Ready شکسته شده‌اند. |

## Blocked
- گروه‌های محصولی در PLAN با وضعیت Ready/وابستگی مشخص شده‌اند؛ P1-B دیگر Blocked نیست.
- NATIVE-15 / RC تا تکمیل Fast Gate، Heavy release gate و Device QA مسدود می‌ماند.

## Needs-User
- Galaxy A53: MT5 grant/revoke/restart، Health Connect، SAF، alarms/Doze/reboot، RTL/TalkBack/font scale و install/upgrade.
- Main ruleset/security settings، required-check configuration، Release edits، production signing و Play Store.
- اجرای branch archive/delete، حذف refs، milestone administration و Dependabot approvals.

## اقدام بعدی
1. شروع P1-B-MIG78: ابتدا fixture JSON در app/schemas و تست بازتولید migration 7→8؛ سپس فقط root cause همان مسیر اصلاح شود.
2. در شاخه مستقل و فایل‌های disjoint، UI-V2 پس از اولین commit منسجم آماده PR شود.
3. CI بر اساس اولین خطای علّی اصلاح شود؛ هیچ PASS، QA یا Release بدون شاهد exact-head ثبت نشود.

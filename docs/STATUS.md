# وضعیت جاری پروژه

State: Active delivery — Native Android، Persian-first و Offline-first.
Room schema v10 · full-app backup codec v7.
CI: PRهای migration 8→9 و UI split روی exact head در Fast Gate سبز شدند؛ نتیجه‌ی post-merge main باید جداگانه بررسی شود.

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
| P1-B | Partial | Migrationهای 7→8 و 8→9 با fixture تأیید شدند؛ decode پشتیبان قدیمی در PLAN باز است. |

## Blocked
- گروه‌های محصولی در PLAN با وضعیت Ready/وابستگی مشخص شده‌اند؛ P1-B دیگر Blocked نیست.
- NATIVE-15 / RC تا تکمیل Fast Gate، Heavy release gate و Device QA مسدود می‌ماند.

## Needs-User
- Galaxy A53: MT5 grant/revoke/restart، Health Connect، SAF، alarms/Doze/reboot، RTL/TalkBack/font scale و install/upgrade.
- Main ruleset/security settings، required-check configuration، Release edits، production signing و Play Store.
- اجرای branch archive/delete، حذف refs، milestone administration و Dependabot approvals.

## اقدام بعدی
1. شروع P1-B-BACKUP: fixture پشتیبان قدیمی را اضافه کن و شکست decode را پیش از اصلاح decoder بازتولید کن.
2. در شاخه مستقل و فایل‌های disjoint، UI-V2 پس از اولین commit منسجم آماده PR شود.
3. CI بر اساس اولین خطای علّی اصلاح شود؛ هیچ PASS، QA یا Release بدون شاهد exact-head ثبت نشود.

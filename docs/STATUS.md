# وضعیت جاری پروژه

State: Active delivery — Native Android، Persian-first و Offline-first.
Room schema v11 · full-app backup codec v8.
CI: PR #397 ابتدا در docs-sync به‌علت stale schema/codec badges شکست خورد؛ README/fa، FEATURES و STATUS به Room v11 و backup v8 همگام شدند. اجرای کامل Android Debug + Room schema روی exact head الزامی است.

## Milestone states — canonical docs-sync table
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| UX-00…UX-07 | Partial | foundation v2، Today، Trading/Reports، مرور معامله، Settings/ریسک و Welcome/Modules ادغام شده‌اند؛ TRADE-EDIT در جریان است. |
| NATIVE-10 | Partial | parser/domain آماده‌تر از persistence است؛ MT5 semantic fields و exact identity نیازمند تکمیل‌اند. |
| NATIVE-10.9 | Implemented | صلاحیت انتخاب معامله برای ثبت خروج در domain guard شده است. |
| NATIVE-11 | Implemented | backup/restore خودکار پیاده شده؛ پذیرش فیزیکی SAF باز است. |
| NATIVE-12 | Partial | صحت محاسبات و UX گزارش‌ها نیازمند ادامه بازبینی است. |
| NATIVE-13 | Partial | audit امنیت، دسترس‌پذیری کامل و Device QA بازند. |
| NATIVE-13.1 | Implemented | regressionهای semantics اجزای مشترک وجود دارند؛ TalkBack واقعی باز است. |
| NATIVE-14 | Partial | Legacy خارج APK و آرشیو شده؛ smoke روی دستگاه باز است. |
| NATIVE-15 | Blocked | RC تا عبور همه Gateهای کیفیت و Device QA آماده نیست. |
| P1-B | Implemented | Migrationهای 7→8 و 8→9 و decode fixture واقعی v1 در Fast Gate تأیید شدند. |

## Blocked
- گروه‌های باز و وابستگی‌ها فقط در PLAN نگه‌داری می‌شوند؛ P1-B دیگر Blocked نیست.
- NATIVE-15 / RC تا تکمیل Fast Gate، Heavy release gate و Device QA مسدود می‌ماند.

## Needs-User
- Galaxy A53: MT5 grant/revoke/restart، Health Connect، SAF، alarms/Doze/reboot، RTL/TalkBack/font scale و install/upgrade.
- Main ruleset/security settings، required-check configuration، Release edits، production signing و Play Store.
- اجرای branch archive/delete، حذف refs، milestone administration و Dependabot approvals.

## اقدام بعدی
1. تکمیل TRADE-EDIT: ویرایش بسته معامله با history append-only و R مبتنی بر SL اولیه.
2. floating R آفلاین برای پوزیشن باز، migration additive و backup/restore compatibility با UI fa/en.
3. Fast Gate روی exact head شرط merge است؛ Heavy و Device QA جداگانه گزارش شوند.

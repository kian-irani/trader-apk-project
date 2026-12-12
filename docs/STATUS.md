# وضعیت جاری پروژه

State: Active delivery — Native Android، Persian-first و Offline-first.
Room schema v10 · full-app backup codec v7.
CI: Fast Gate + Room schema روی main فعلی سبز است؛ اجرای دقیق UI-V2.3 Trading/Reports روی شاخه مستقل در حال بررسی است.

## Milestone states — canonical docs-sync table
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| UX-00…UX-07 | Partial | foundation v2 و Today ادغام شده‌اند؛ Trading/Reports در حال تکمیل و مرور معامله، Settings و Welcome/Modules بازند. |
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
1. تکمیل UI-V2.3 Trading/Reports: بررسی CI روی exact head، حفظ تست‌های Compose و squash-merge فقط پس از سبز شدن Fast Gate.
2. سپس UI-V2.4 مرور معامله بدون تایپ، با استفاده از mapping مشترک و snapshot setup تازه.
3. Fast Gate روی exact head شرط merge است؛ Heavy و Device QA جداگانه گزارش شوند.

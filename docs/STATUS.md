# وضعیت جاری پروژه

State: Active delivery — Native Android، Persian-first و Offline-first.
Room schema v10 · full-app backup codec v7.
CI: GOV-RESET، migration 8→9، backup v1، UI extraction و UI-V2.1 foundation روی SHA دقیق سبز شدند؛ Fast Gate فعلی main در حال اجراست.

## Milestone states — canonical docs-sync table
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| UX-00…UX-07 | Partial | foundation v2 و Today (Hero، سشن‌ها، skeleton و motion) ادغام شده‌اند؛ UI-V2.3 تا UI-V2.6 باز است. |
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
- گروه‌های محصولی در PLAN با وضعیت Ready/وابستگی مشخص شده‌اند؛ P1-B دیگر Blocked نیست.
- NATIVE-15 / RC تا تکمیل Fast Gate، Heavy release gate و Device QA مسدود می‌ماند.

## Needs-User
- Galaxy A53: MT5 grant/revoke/restart، Health Connect، SAF، alarms/Doze/reboot، RTL/TalkBack/font scale و install/upgrade.
- Main ruleset/security settings، required-check configuration، Release edits، production signing و Play Store.
- اجرای branch archive/delete، حذف refs، milestone administration و Dependabot approvals.

## اقدام بعدی
1. شروع UI-V2.3 Trading/Reports: خلاصه‌های مالی با TraderStatTile، رنگ/فرمت از domain و sparkline فقط از R ثبت‌شده.
2. سپس UI-V2.4 مرور معامله، UI-V2.5 Settings و UI-V2.6 Welcome/Modules هر کدام در PR جدا.
3. Fast Gate روی exact head شرط merge است؛ Heavy/device QA جداگانه گزارش شود.

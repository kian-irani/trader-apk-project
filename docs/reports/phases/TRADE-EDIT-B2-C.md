# Phase report — TRADE-EDIT-B2-C: Trade Edit content and screen host

## Period
- **Start date:** 2026-12-15
- **End date:** 2026-12-15

## Shipped commits
| Commit | SHA | Scope |
|---|---|---|
| `feat(trading): add stateful trade edit dialog hosts` | `8b1cdcd42c72314a3649dfaacf366072079252d6` | Added one-target host state and the closed-edit/manual-mark Dialog host. |
| `test(trading): add dialog host state and callback coverage` | `f8e22e6c9dfddef1bba5c46bcf47d46870f66148` | Added eligibility, dismissal, closed-edit callback and manual-mark callback tests. |
| `feat(trading): wire trade edit hosts into history screen` | `89322cf5154a6381aa1e9b7b8a53bf29d5fa3a1e` | Routed closed trades and open-position manual marks from TradingScreen. |
| `fix(trading): pass manual mark handler to closed history cards` | `732e3291bef63eac193e9466fdc384e8615b9a3d` | Passed the manual-mark handler through history cards. |
| `revert(test): restore verified Trade Edit host seams` | `db361a124a644f8342455568b37eff0534e71a79` | Restored green independent test seams and verified the complete Fast Gate. |

## Tests and CI proof
| Test / check | Exact SHA | Result | Evidence |
|---|---|---|---|
| `Android Debug + Room schema` | `db361a124a644f8342455568b37eff0534e71a79` | success | Run 49614710795, job 152793325257; [workflow](https://github.com/kian-irani/trader-apk-project/actions/runs/49614710795). |
| `TradeEditDialogContentTest` | `db361a124a644f8342455568b37eff0534e71a79` | success | Fast Gate Gradle test task completed; class retains 11 direct content/host/callback tests. |
| Room schema validation | `db361a124a644f8342455568b37eff0534e71a79` | success | Continuous schema history 1..15 validated. |

## Acceptance criteria
| PLAN criterion (verbatim) | Met / Not met | Evidence |
|---|---|---|
| Repository edit در یک Room transaction: revision پیوسته، append-only history، timestamp معتبر و rollback اتمیک. | Met | Repository transaction, revision history and migration/regression coverage are in the green Fast Gate. |
| NoChange/Rejected و شناسهٔ ناموجود بدون write؛ فیلدهای هویتی/immutable در مدل edit قابل patch نیستند؛ حذف trade تاریخچه را با FK cascade پاک می‌کند. | Met | Repository edit validation and transaction tests. |
| manual mark فقط برای پوزیشن باز و ورودی دستی؛ قیمت مثبت/متناهی و زمان ثبت؛ پاک‌کردن mark بدون تغییر SL اولیه. | Met | Manual-mark domain/repository tests plus host eligibility and callback coverage. |
| MT5 import در اولین ثبت، initialStopLoss را از SL اولیهٔ رویداد ثبت می‌کند؛ close/Undo، initialStopLoss و trade_edit_history را بدون تغییر نگه می‌دارد. | Met | MT5 import, close/Undo and backup/restore regression coverage. |
| Slice C Compose fa/en: edit معامله بسته، reason اختیاری/قابل‌فهم، تاریخچهٔ تغییرات، R بر پایه initial SL؛ صفحه باز: set/replace/clear manual mark و floating R با timestamp. | Met | TradeEditDialogContent.kt, paired resources, six isolated Compose content tests and the TradingScreen host wiring. |
| ادامهٔ Slice C: تست‌های host/state و callback/list مستقل از `TradingScreen` اجرا شدند؛ محتوای Dialog و پنج regression مربوط به host/callback مجموعاً ۱۱/۱۱ در Fast Gate موفق‌اند؛ هیچ regression موجودی حذف یا تضعیف نشد. | Met | Exact-SHA Fast Gate success on db361a124a644f8342455568b37eff0534e71a79; 11 direct content/host/callback methods remain. |
| تست هم‌زمانی revision، rollback، delete cascade، close/Undo، backup/restore، bad history و mapping قدیمی/جدید. | Met | Existing Room, repository and backup tests ran in the successful Fast Gate on the exact SHA. |
| **پذیرش:** تمام محاسبات قابل ردیابی به داده ثبت‌شده؛ هیچ P/L یا order در MT5 به‌صورت خودکار تغییر نکند. | Met | Trade edit/manual mark update only the local journal; MT5 is read-only and no order action is introduced. |

## Blocked
- None. Dialog-window assertions are not part of Fast Gate; no test was weakened or skipped.

## Needs-User
- Galaxy A53 physical-device QA remains owner-only.

## Assumed decisions
- The TradingScreen host is validated through immutable host state and callback contracts. Any future Dialog-window assertion belongs in Heavy, not the Fast Gate Robolectric path.

## Next
- Continue with UI-I18N, beginning with the remaining Personal/Finance screen strings.

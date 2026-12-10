# ممیزی Branchهای مخزن — 2026-12-06

## خلاصه

- Repository: `kian-irani/trader-apk-project`
- Default/canonical branch: `main`
- Snapshot SHA: `629ce6d88a88f34de746b7aad4b7e522da706492`
- Branch refs مشاهده‌شده: ۴۱ مورد شامل main؛ ۴۰ Branch غیر از main.
- Pull Request باز در لحظه Snapshot: صفر؛ PR #57 پس از ثبت Snapshot برای تحویل همین ممیزی ایجاد شد و در نهایت با Squash Merge در SHA `5f3acf386899b70026a7c97382febf2996d2d2aa` ادغام شد.
- PR #55 ادغام شده؛ PR #42 و #23 بسته و ادغام‌نشده‌اند.
- Branch protection برای main در API برابر `protected=false` بود.
- مقایسه `main...branch`: هفت Branch با `ahead_by=0` و سی‌وسه Branch با `ahead_by>0`/ancestry-diverged.

**تفسیر مهم:** `ahead_by>0` به معنی اثبات وجود کد ادغام‌نشده نیست. Squash Merge تاریخچه commitهای Branch را به‌عنوان ancestor وارد main نمی‌کند؛ بنابراین Branchهای squash-merged نیز ممکن است ancestry-diverged باشند. برای تصمیم نهایی باید file diff، محتوای واقعی و PR history بررسی شود. هیچ‌یک از ۳۳ Branch زیر به‌صورت انبوه Merge یا حذف نمی‌شوند.

## موجودی کامل Branchها

مقادیر Ahead/Behind نسبت به `main` در زمان Snapshot هستند. SHA به‌صورت کوتاه برای شناسایی سریع ثبت شده است.

| Branch | Head SHA | Ahead | Behind | تصمیم فعلی |
|---|---:|---:|---:|---|
| `chore/ci-stability-agent-handoff` | `825fbed1` | 0 | 65 | کاندید پاک‌سازی امن |
| `ci/phase26-static-security-validation` | `23e54305` | 25 | 62 | بازبینی CI/security و تست‌های ایستا |
| `dashboard/today-summary` | `37f2c881` | 9 | 147 | منطق قدیمی وب؛ فقط نیازمندی/رفتار را بررسی کن |
| `docs/native-android-first-direction` | `ffb72332` | 0 | 2 | کاندید پاک‌سازی امن |
| `docs/native-android-product-reset` | `8c215c46` | 25 | 2 | PR #55 squash-merged؛ file diff با main بازبینی شود |
| `docs/pages-deployment-evidence` | `fdd2a1d2` | 3 | 9 | شواهد PWA؛ در صورت نیاز فقط مستندات را reconcile کن |
| `docs/phase26-handoff-reconciled` | `8d59f64f` | 0 | 51 | کاندید پاک‌سازی امن |
| `docs/phase-07-release-evidence` | `ceea066b` | 1 | 5 | شواهد Release تاریخی؛ فایل release را مقایسه کن |
| `docs/phase-26-finalize-handoff` | `2f2beb94` | 23 | 61 | Skill/docs/release history؛ فقط محتوای مفقود را منتقل کن |
| `docs/phase-26-preview-release-record` | `3ff5840e` | 8 | 63 | مستندات Preview تاریخی |
| `docs/project-roadmap` | `89e96507` | 20 | 161 | Roadmap قدیمی؛ مرجع جاری main مقدم است |
| `docs/resilient-session-execution-2026-12-06` | `60eb3a98` | 32 | 3 | قوانین Agent/هندآف؛ با AGENTS و Operations مقایسه شود |
| `docs/2026-12-06-native-ux-status-sync` | `350d1ed2` | 11 | 4 | مستندات وضعیت Native؛ فقط اصلاحات مفقود را منتقل کن |
| `feat/android-native-ux-redesign` | `c4b1f4c9` | 191 | 4 | نمونه Hybrid/Java UI؛ انتقال مستقیم ممنوع |
| `feat/github-agent-skill-and-phase-releases` | `39ee5933` | 19 | 64 | Skill/Preview workflow؛ با نسخه جاری مقایسه شود |
| `feat/native-ux-finalization` | `dedd408e` | 341 | 2 | شاخه بزرگ Hybrid/Native prototype؛ منطق مستقل را انتخابی بررسی کن |
| `feat/phase07-backup-restore` | `4f6c6566` | 24 | 8 | Backup وب؛ رفتارها را برای NATIVE-11 بررسی کن، نه Merge مستقیم |
| `feat/phase07-workout-backup-restore` | `67511852` | 36 | 6 | Backup ورزش در وب؛ فقط نیازمندی‌ها برای Native |
| `feat/phase07-workout-date-validation` | `c8d840a9` | 0 | 41 | کاندید پاک‌سازی امن |
| `feat/phase07-workout-storage` | `67d91524` | 6 | 11 | ذخیره‌سازی Legacy؛ بررسی رفتار برای NATIVE-07 |
| `feat/phase07-workout-storage-integration` | `ac9f68df` | 29 | 8 | یکپارچه‌سازی Legacy؛ بدون Merge مستقیم |
| `feat/phase07-workout-ui` | `adab775e` | 0 | 12 | کاندید پاک‌سازی امن |
| `feat/phase07-workouts-ui-integration` | `a0b6cce5` | 4 | 60 | UI وب؛ Deferred |
| `feat/product-identity-web-github-ops` | `2dbd1216` | 18 | 11 | Brand/PWA/ops؛ موارد جاری در main حفظ شوند |
| `feat/unified-web-pwa` | `3fdc7a08` | 0 | 11 | کاندید پاک‌سازی امن |
| `fix/github-pages-deploy-bootstrap` | `a41e9792` | 2 | 10 | Deploy وب؛ Deferred |
| `fix/mt5-persistent-dedupe-2026-12-06` | `bc49271d` | 225 | 3 | منطق MT5؛ بررسی انتخابی در NATIVE-10 |
| `fix/pages-first-time-setup` | `95f5d5a8` | 3 | 10 | راه‌اندازی PWA؛ Deferred |
| `fix/web-nav-duplicate-labels` | `031b1a1f` | 9 | 7 | ناوبری وب؛ صرفاً مرجع Legacy |
| `habits/habit-tracker` | `3e257a6e` | 26 | 108 | منطق Habit وب؛ نیازمندی NATIVE-06 |
| `planner/one-day-reschedule` | `10e856bd` | 30 | 123 | منطق Planner وب؛ نیازمندی NATIVE-05 |
| `planner/status-weekly-view` | `77a7d220` | 12 | 124 | منطق Planner وب؛ نیازمندی NATIVE-05 |
| `planner/structured-tasks` | `5f0fc034` | 11 | 129 | منطق Task/Planner وب؛ نیازمندی NATIVE-05/08 |
| `planner/task-categories` | `744b8e3b` | 7 | 125 | دسته‌بندی Planner وب؛ نیازمندی NATIVE-05/08 |
| `release/phase-7-v0.7.0-preview.1` | `17cca69c` | 1 | 5 | Release history؛ Tag/asset مرجع است |
| `release/phase-26-v0.26.0-preview.1` | `baf182ae` | 1 | 63 | Release history؛ Tag/asset مرجع است |
| `release/phase-26-v0.26.0-preview.2` | `30bd9264` | 0 | 61 | کاندید پاک‌سازی امن |
| `sleep/sleep-tracking` | `1b867436` | 24 | 116 | منطق Sleep وب؛ نیازمندی NATIVE-06 |
| `ui/design-system-refresh` | `3533302a` | 20 | 160 | UI وب؛ به‌عنوان مرجع بصری بررسی شود، نه Merge |
| `ui/five-tab-navigation` | `e785625c` | 9 | 159 | UI وب؛ Native Navigation در main مستقل است |

## سیاست تصمیم‌گیری

1. main تنها مرجع canonical است؛ Branchهای طولانی‌مدت موازی توسعه نمی‌یابند.
2. هر تسک جدید در یک topic branch کوتاه‌مدت از آخرین main تأییدشده انجام می‌شود.
3. ادغام فقط از PR و با Squash Merge پس از پاس‌شدن Checkهای الزامی روی SHA دقیق انجام می‌شود.
4. Branchهای ahead=0، غیرمحافظت‌شده و فاقد PR باز می‌توانند با Workflow دستی حذف شوند.
5. Branchهای ahead>0 حفظ می‌شوند تا file diff و محتوای واقعی بررسی شود؛ Squash merge می‌تواند ancestry را diverge نشان دهد.
6. کد Web/PWA و Hybrid مستقیماً وارد معماری Native نمی‌شود. منطق Domain مستقل فقط با تست و از مسیر تسک Native منتقل می‌شود.
7. حذف Branch به‌معنای حذف Release Tag یا Artifact نیست؛ Releaseهای منتشرشده باید از طریق Tag/Release حفظ شوند.

## Workflow پاک‌سازی

`.github/workflows/delete-merged-topic-branch.yml` اکنون دو حالت دارد:
- پس از PR موفقِ Merge‌شده به main، همان Branch مبدأ در همان Repository حذف می‌شود.
- اجرای دستی `workflow_dispatch` فقط از ref اصلی `main` مجاز است و Branchها را بررسی می‌کند و فقط موارد غیرمحافظت‌شده، بدون PR باز و با `ahead_by=0` را حذف می‌کند.

**نتیجه پس از Merge PR #57:** اجرای خودکار روی PR بسته‌شده در run `47667016061` موفق شد و فقط Branch کاری `docs/repo-hygiene-handoff` را حذف کرد. پس از این حذف، ۴۱ ref شامل main (۴۰ Branch دیگر) باقی ماند.

**اجرای دستی پاک‌سازی ۷ شاخه ahead=0 هنوز انجام نشده است.** ابزار متصل فعلی امکان `workflow_dispatch` ندارد؛ در صورت نیاز آن را از GitHub Actions با انتخاب Branch `main` اجرا کن. پیش از اجرا، فهرست Branchها را دوباره بگیر؛ Branch count و ahead/behind ممکن است تغییر کرده باشد.

## ریسک‌ها و اقدام بعدی

- GIT-03: بازبینی انتخابی ۳۳ Branch ancestry-diverged و انتقال منطق مستقل.
- GIT-04: اجرای دستی پاک‌سازی ۷ Branch behind-only پس از تأیید Snapshot تازه.
- GIT-05: فعال‌سازی Branch protection؛ در Snapshot فعلی main محافظت نشده است و دسترسی Admin لازم دارد.
- NATIVE-04: ادامه توسعه محصول با Domain/Room/DataStore؛ Branch audit نباید مسیر توسعه Native را متوقف کند.


## نتایج پس از Snapshot — 2026-12-06

- PR #57 ممیزی را به main ادغام کرد: `5f3acf386899b70026a7c97382febf2996d2d2aa`.
- PR #58 handoff و شواهد پس از Merge را ثبت کرد: `733e778164645f028b05ae72cda1c05223e707ed`.
- Workflow حذف خودکار Branch ادغام‌شده PR #57 در run `47667016061` و برای PR #58 در run `47667609021` موفق شد؛ هر دو فقط Branch مبدأ همان PR را حذف کردند.
- پس از این دو حذف، ۴۱ ref شامل main (۴۰ Branch قدیمی) باقی مانده‌اند. PR #59 نیز در SHA `999e66e5153d2c03eff5280814b73293725fa243` ادغام شد؛ Workflow cleanup run `47668855802` Branch مبدأ آن را حذف کرد و تعداد refها را در ۴۱ نگه داشت.
- اجرای دستی پاک‌سازی ۷ Branch با `ahead_by=0` هنوز انجام نشده است. ابزار متصل امکان `workflow_dispatch` ندارد؛ اجرای دستی باید از GitHub Actions و با انتخاب ref برابر `main` انجام شود. Branch protection نیز تا دسترسی Admin غیرفعال می‌ماند.
- Branch protection همچنان فعال نیست؛ GIT-05 تا دسترسی Admin باز می‌ماند.

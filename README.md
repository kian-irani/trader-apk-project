<div dir="rtl">

# ژورنال تریدر

![Build APK](../../actions/workflows/build.yml/badge.svg)

اپ اندروید فارسی برای تریدر قانون‌مند: ثبت خودکار معامله از نوتیفیکیشن متاتریدر ۵، ژورنال، مدیریت ریسک، روتین روزانه و یادآوری به وقت ایران.

> پروژه در مرحله آزمایشی است. هیچ معامله‌ای باز، بسته یا ویرایش نمی‌کند، رمز حساب نمی‌خواهد و توصیه مالی نمی‌دهد.

| برنامه امروز | ثبت از متاتریدر | ژورنال |
|---|---|---|
| <img src="docs/today.png" width="240" alt="برنامه امروز"> | <img src="docs/mt5.png" width="240" alt="پوزیشن‌های متاتریدر"> | <img src="docs/journal.png" width="240" alt="ژورنال"> |

تصاویر با داده نمونه و از رابط برنامه در مرورگر گرفته شده‌اند.

## امکانات
| بخش | کار |
|---|---|
| متاتریدر ۵ | ورود، تغییر SL/TP، خروج و سفارش معلق از متن نوتیف |
| ژورنال | ثبت و ویرایش، اسکرین‌شات، R، CSV و پشتیبان کامل |
| ریسک | سقف ضرر روزانه، سقف معامله جلسه، حجم پیشنهادی |
| آمار | Win Rate، Expectancy، Profit Factor، Drawdown، اهداف |
| روتین | بیداری، تمرین، بازار، مطالعه، چک‌لیست‌ها، فایل ICS |
| یادآوری | آلارم به وقت Asia/Tehran، حتی با برنامه بسته |

## دانلود و نصب
APK در بخش [Releases](../../releases) قرار می‌گیرد. راهنمای ساخت، دسترسی‌ها و محدودیت‌ها: [README-APK.md](README-APK.md).

## حریم خصوصی
فقط پیام‌های معاملاتی متاتریدر خوانده و روی خود گوشی نگه داشته می‌شوند. برنامه آنها را جایی ارسال نمی‌کند. اینترنت برای فونت و قیمت مرجع اختیاری استفاده می‌شود.

## محدودیت‌های شناخته‌شده
- قالب‌های تأییدشده از حساب دموی یک بروکر هستند.
- برخورد با SL/TP، خروج بخشی، سر به سر و حساب netting با نمونه واقعی تست نشده‌اند.
- آمار دمو و ریل جدا نیست.

</div>

## English
Persian (RTL) Android app for rule-based traders: it builds a journal from MetaTrader 5 trade notifications, tracks risk limits and routines, and never places or modifies orders. Native WebView shell, no third-party libraries. CI runs the parser tests, builds a signed APK (secrets `KEYSTORE_B64`, `KEYSTORE_PASS`) and publishes a release.

| Path | Content |
|---|---|
| `app/src/main/assets/` | UI and notification parser (`mt.js`) |
| `app/src/main/java/` | Notification listener, alarms, WebView |
| `tests/mt.js` | Parser tests (`node tests/mt.js`) |

All rights reserved.

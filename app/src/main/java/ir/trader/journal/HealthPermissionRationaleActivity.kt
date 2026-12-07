package ir.trader.journal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.theme.TraderJournalTheme

class HealthPermissionRationaleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TraderJournalTheme {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text("حریم خصوصی داده‌های سلامت", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "ژورنال تریدر فقط برای نمایش تاریخچه خواب، رکوردهای Sleep Session را از Health Connect می‌خواند. " +
                            "دسترسی فقط‌خواندنی است و همگام‌سازی اولیه به ۳۰ روز اخیر محدود می‌شود.",
                    )
                    Text(
                        "رکوردهای واردشده در پایگاه داده محلی همین دستگاه ذخیره می‌شوند. " +
                            "این برنامه داده خواب را به سرور یا سرویس ابری ارسال نمی‌کند.",
                    )
                    Text(
                        "اعطای دسترسی اختیاری است. می‌توانید هر زمان از تنظیمات Health Connect دسترسی خواب را لغو کنید؛ " +
                            "در صورت لغو، همگام‌سازی متوقف می‌شود.",
                    )
                    Button(onClick = ::finish) { Text("بازگشت") }
                }
            }
        }
    }
}

package ir.trader.journal.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ir.trader.journal.ui.theme.TraderSpacing

/**
 * Internal component gallery used to review the Native design system under Light, Dark and AMOLED
 * themes. It is intentionally not exposed as a production navigation destination.
 */
@Composable
fun DesignSystemGalleryScreen(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.xl),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
        ) {
            Text("کتابخانه طراحی", style = MaterialTheme.typography.headlineLarge)
            Text(
                "نمونه اجزای مشترک، سلسله‌مراتب تایپوگرافی و وضعیت‌های معنایی",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
            TraderSectionHeader(
                title = "شاخص‌ها",
                subtitle = "کارت‌های عددی با اعلان یکپارچه برای صفحه‌خوان",
            )
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
                TraderMetricCard(
                    label = "مانده حساب",
                    value = "۱۲٬۵۰۰ USD",
                    supportingText = "نمونه نمایشی",
                    modifier = Modifier.weight(1f),
                )
                TraderMetricCard(
                    label = "نرخ برد",
                    value = "۶۸٪",
                    supportingText = "۲۵ معامله دارای نتیجه",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
            TraderSectionHeader("وضعیت‌ها", "رنگ به‌تنهایی وضعیت را منتقل نمی‌کند")
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                TraderStatusChip("فعال", TraderStatusTone.POSITIVE)
                TraderStatusChip("در حال بررسی", TraderStatusTone.ATTENTION)
                TraderStatusChip("خطا", TraderStatusTone.NEGATIVE)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
            TraderSectionHeader("حالت خالی", "وقتی داده‌ای ثبت نشده است")
            TraderEmptyState(
                title = "معامله‌ای ثبت نشده است",
                message = "پس از ثبت دستی یا واردکردن تأییدشده MT5، سوابق در این بخش نمایش داده می‌شوند.",
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            TraderSectionHeader("مقیاس تایپوگرافی")
            Text("عنوان اصلی", style = MaterialTheme.typography.headlineMedium)
            Text("عنوان بخش", style = MaterialTheme.typography.titleLarge)
            Text("متن توضیحی برای خوانایی در اندازه‌های مختلف", style = MaterialTheme.typography.bodyMedium)
            Text("متن کمکی و برچسب", style = MaterialTheme.typography.labelSmall)
        }

        OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
            Text("نمونه کنترل غیرفعال")
        }
    }
}

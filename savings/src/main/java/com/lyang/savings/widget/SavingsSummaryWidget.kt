package com.lyang.savings.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.lyang.savings.MainActivity
import java.text.DecimalFormat

class SavingsSummaryWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val totalBalance = prefs.getLong("widget_total_balance", 0L)
        val dailyInterest = prefs.getLong("widget_daily_interest", 0L)
        val activeCount = prefs.getInt("widget_active_count", 0)
        val nextBank = prefs.getString("widget_next_bank", "") ?: ""
        val nextDaysLeft = prefs.getLong("widget_next_days_left", 0L)
        val nextPayout = prefs.getLong("widget_next_payout", 0L)
        val hasNext = prefs.getBoolean("widget_has_next", false)
        val hideBalance = prefs.getBoolean("widget_hide_balance", false)

        provideContent {
            SavingsWidgetContent(
                totalBalance = totalBalance,
                dailyInterest = dailyInterest,
                activeCount = activeCount,
                nextBank = nextBank,
                nextDaysLeft = nextDaysLeft,
                nextPayout = nextPayout,
                hasNext = hasNext,
                hideBalance = hideBalance
            )
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            try {
                SavingsSummaryWidget().updateAll(context)
            } catch (_: Exception) {
                // Ignore if no widget instances are placed
            }
        }
    }
}

class ToggleWidgetPrivacyAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val current = prefs.getBoolean("widget_hide_balance", false)
        prefs.edit().putBoolean("widget_hide_balance", !current).apply()
        SavingsSummaryWidget().update(context, glanceId)
    }
}

class SavingsSummaryWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SavingsSummaryWidget()
}

@Composable
private fun SavingsWidgetContent(
    totalBalance: Long,
    dailyInterest: Long,
    activeCount: Int,
    nextBank: String,
    nextDaysLeft: Long,
    nextPayout: Long,
    hasNext: Boolean,
    hideBalance: Boolean
) {
    val formatter = DecimalFormat("#,###")
    val cardBg = Color(0xFF0E1419)
    val pillBg = Color(0xFF1A252D)
    val emerald = Color(0xFF10B981)
    val textWhite = Color(0xFFFFFFFF)
    val textMuted = Color(0xFFA3B1BC)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(22.dp)
            .background(cardBg)
            .clickable(actionStartActivity<MainActivity>())
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Header Row
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LYANG SAVINGS · $activeCount SỔ",
                style = TextStyle(
                    color = ColorProvider(textMuted),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = GlanceModifier.defaultWeight()
            )
            Text(
                text = if (hideBalance) "Hiện" else "Ẩn",
                style = TextStyle(
                    color = ColorProvider(emerald),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = GlanceModifier
                    .cornerRadius(8.dp)
                    .background(pillBg)
                    .clickable(actionRunCallback<ToggleWidgetPrivacyAction>())
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = GlanceModifier.height(6.dp))

        // Main Total Balance
        Text(
            text = if (hideBalance) "•••••••• đ" else "${formatter.format(totalBalance)} đ",
            style = TextStyle(
                color = ColorProvider(textWhite),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )

        Spacer(modifier = GlanceModifier.height(6.dp))

        // Daily Interest Row
        Text(
            text = if (hideBalance) "Lãi/ngày: +•••• đ" else "+${formatter.format(dailyInterest)} đ/ngày",
            style = TextStyle(
                color = ColorProvider(emerald),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1
        )

        Spacer(modifier = GlanceModifier.height(10.dp))

        // Next Maturity Strip
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .cornerRadius(12.dp)
                .background(pillBg)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val countdownText = when {
                !hasNext -> "Chưa có sổ sắp đáo hạn"
                nextDaysLeft <= 0L -> "Đáo hạn hôm nay · $nextBank"
                else -> "Sắp đáo hạn: $nextBank · còn $nextDaysLeft ngày"
            }
            Text(
                text = countdownText,
                style = TextStyle(
                    color = ColorProvider(textWhite),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight()
            )
            if (hasNext && !hideBalance && nextPayout > 0L) {
                Spacer(modifier = GlanceModifier.width(6.dp))
                Text(
                    text = formatCompactWidgetVnd(nextPayout),
                    style = TextStyle(
                        color = ColorProvider(emerald),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

private fun formatCompactWidgetVnd(amount: Long): String {
    return when {
        amount >= 1_000_000_000L -> String.format("%.1f tỷ", amount / 1_000_000_000.0)
        amount >= 1_000_000L -> String.format("%.1f tr", amount / 1_000_000.0)
        amount >= 1_000L -> "${amount / 1_000L}k"
        else -> "$amount đ"
    }
}

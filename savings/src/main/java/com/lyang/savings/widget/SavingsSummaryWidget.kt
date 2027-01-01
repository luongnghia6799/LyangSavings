package com.lyang.savings.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity as actionStartIntentActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.lyang.savings.MainActivity
import com.lyang.savings.R
import java.text.DecimalFormat

class SavingsSummaryWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val totalBalance = prefs.getLong("widget_total_balance", 0L)
        val dailyInterest = prefs.getLong("widget_daily_interest", 0L)
        val accruedInterest = prefs.getLong("widget_accrued_interest", 0L)
        val activeCount = prefs.getInt("widget_active_count", 0)
        val nextBank = prefs.getString("widget_next_bank", "") ?: ""
        val nextDaysLeft = prefs.getLong("widget_next_days_left", 0L)
        val hasNext = prefs.getBoolean("widget_has_next", false)
        val hideBalance = prefs.getBoolean("widget_hide_balance", false)

        val addAccountIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_ROUTE, "add_edit?accountId=-1")
        }

        provideContent {
            EmeraldGlassWidgetContent(
                totalBalance = totalBalance,
                dailyInterest = dailyInterest,
                accruedInterest = accruedInterest,
                activeCount = activeCount,
                nextBank = nextBank,
                nextDaysLeft = nextDaysLeft,
                hasNext = hasNext,
                hideBalance = hideBalance,
                addAccountIntent = addAccountIntent
            )
        }
    }

    companion object {
        const val EXTRA_OPEN_ROUTE = "open_route"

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
private fun EmeraldGlassWidgetContent(
    totalBalance: Long,
    dailyInterest: Long,
    accruedInterest: Long,
    activeCount: Int,
    nextBank: String,
    nextDaysLeft: Long,
    hasNext: Boolean,
    hideBalance: Boolean,
    addAccountIntent: Intent
) {
    val formatter = DecimalFormat("#,###")
    val emeraldGlow = Color(0xFF34D399)
    val textWhite = Color(0xFFFFFFFF)
    val textSoft = Color(0xFFB8D8D2)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(R.drawable.widget_bg_emerald_glass))
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp)
    ) {
        // 1. Top Row: Rounded Piggy Logo + Active Count Badge | Eye Toggle + Quick Add (+)
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = GlanceModifier.defaultWeight(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    provider = ImageProvider(R.drawable.app_logo),
                    contentDescription = "Lyang Savings",
                    contentScale = ContentScale.Crop,
                    modifier = GlanceModifier
                        .size(24.dp)
                        .cornerRadius(7.dp)
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Box(
                    modifier = GlanceModifier
                        .background(ImageProvider(R.drawable.widget_pill_emerald))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$activeCount sổ",
                        style = TextStyle(
                            color = ColorProvider(emeraldGlow),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }

            // Eye privacy toggle button
            Box(
                modifier = GlanceModifier
                    .size(30.dp)
                    .background(ImageProvider(R.drawable.widget_btn_glass))
                    .clickable(actionRunCallback<ToggleWidgetPrivacyAction>()),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(
                        if (hideBalance) R.drawable.ic_widget_eye_off else R.drawable.ic_widget_eye
                    ),
                    contentDescription = if (hideBalance) "Hiện số dư" else "Ẩn số dư",
                    modifier = GlanceModifier.size(16.dp)
                )
            }

            Spacer(modifier = GlanceModifier.width(6.dp))

            // Quick Add (+) button -> opens Add Account directly
            Box(
                modifier = GlanceModifier
                    .size(30.dp)
                    .background(ImageProvider(R.drawable.widget_btn_primary))
                    .clickable(actionStartIntentActivity(addAccountIntent)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_add),
                    contentDescription = "Mở sổ mới",
                    modifier = GlanceModifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        // 2. Middle: Big Crisp Balance + Daily Interest Emerald Pill
        Text(
            text = if (hideBalance) "•••••••• đ" else "${formatter.format(totalBalance)} đ",
            style = TextStyle(
                color = ColorProvider(textWhite),
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )

        Spacer(modifier = GlanceModifier.height(5.dp))

        Box(
            modifier = GlanceModifier
                .background(ImageProvider(R.drawable.widget_pill_emerald))
                .padding(horizontal = 9.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (hideBalance) "+•••• / ngày" else "+${formatCompactWidgetVnd(dailyInterest)} / ngày",
                style = TextStyle(
                    color = ColorProvider(emeraldGlow),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
        }

        Spacer(modifier = GlanceModifier.defaultWeight())
        Spacer(modifier = GlanceModifier.height(8.dp))

        // 3. Bottom: 2 Frosted Glass Split Cards
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left card: Accrued Interest
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .background(ImageProvider(R.drawable.widget_pill_glass))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Lãi đã tích lũy",
                    style = TextStyle(
                        color = ColorProvider(textSoft),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.height(2.dp))
                Text(
                    text = if (hideBalance) "+••••" else "+${formatCompactWidgetVnd(accruedInterest)}",
                    style = TextStyle(
                        color = ColorProvider(emeraldGlow),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            // Right card: Next Maturity
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .background(ImageProvider(R.drawable.widget_pill_glass))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Đáo hạn gần nhất",
                    style = TextStyle(
                        color = ColorProvider(textSoft),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.height(2.dp))
                val nextLabel = when {
                    !hasNext -> "Chưa có sổ"
                    nextDaysLeft <= 0L -> "$nextBank · Hôm nay"
                    else -> "$nextBank · $nextDaysLeft ngày"
                }
                Text(
                    text = nextLabel,
                    style = TextStyle(
                        color = ColorProvider(textWhite),
                        fontSize = 13.sp,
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

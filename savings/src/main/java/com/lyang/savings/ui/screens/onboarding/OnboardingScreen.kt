package com.lyang.savings.ui.screens.onboarding

import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lyang.savings.ui.theme.*
import kotlinx.coroutines.launch

data class OnboardingPage(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color,
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onContinueClick: () -> Unit
) {
    val pages = listOf(
        OnboardingPage(
            "Tiết kiệm thông minh",
            "Quản lý tất cả tài khoản tiết kiệm của bạn ở một nơi duy nhất. Dễ dàng theo dõi và tối ưu hóa lợi nhuận.",
            Icons.Default.Star,
            BrandOrange
        ),
        OnboardingPage(
            "Tính toán lãi suất",
            "Công cụ tính toán lãi suất chính xác, giúp bạn biết trước số tiền nhận được khi đến hạn.",
            Icons.AutoMirrored.Filled.TrendingUp,
            BrandGreen
        ),
        OnboardingPage(
            "An toàn bảo mật",
            "Dữ liệu của bạn được bảo mật tuyệt đối với công nghệ đám mây và xác thực sinh trắc học.",
            Icons.Default.Lock,
            Color(0xFF2196F3)
        )
    )

    val pagerState = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Background Gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            pages[pagerState.currentPage].color.copy(alpha = 0.1f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { position ->
                OnboardingPageContent(page = pages[position])
            }

            // Bottom UI
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Page Indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(pages.size) {
                        val isSelected = pagerState.currentPage == it
                        val width by animateDpAsState(targetValue = if (isSelected) 32.dp else 8.dp, label = "width")
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(width)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) pages[pagerState.currentPage].color 
                                    else Color.Gray.copy(alpha = 0.3f)
                                )
                        )
                    }
                }

                // Next Button
                FloatingActionButton(
                    onClick = {
                        if (pagerState.currentPage < (pages.size - 1)) {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        } else {
                            onContinueClick()
                        }
                    },
                    containerColor = pages[pagerState.currentPage].color,
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(
                        if (pagerState.currentPage == pages.size - 1) Icons.Default.Done else Icons.Default.ChevronRight,
                        contentDescription = "Next"
                    )
                }
            }
        }
        
        // Skip Button
        TextButton(
            onClick = onContinueClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Text("Bỏ qua", color = Color.Gray)
        }
    }
}

@Composable
fun OnboardingPageContent(page: OnboardingPage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.size(200.dp),
            color = page.color.copy(alpha = 0.1f),
            shape = CircleShape
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    page.icon,
                    contentDescription = null,
                    modifier = Modifier.size(100.dp),
                    tint = page.color
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = page.title,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = page.description,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

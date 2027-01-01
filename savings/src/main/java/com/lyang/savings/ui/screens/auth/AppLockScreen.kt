package com.lyang.savings.ui.screens.auth

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lyang.savings.R
import com.lyang.savings.ui.components.SolarIcons
import com.lyang.savings.ui.theme.appBackgroundBrush
import com.lyang.savings.utils.BiometricPromptManager
import kotlinx.coroutines.delay

@Composable
fun AppLockScreen(
    biometricManager: BiometricPromptManager,
    onUnlockSuccess: () -> Unit,
    onLogoutClick: () -> Unit,
    viewModel: AuthViewModel = androidx.hilt.navigation.compose.hiltViewModel(),
) {
    val context = LocalContext.current
    val biometricResult by biometricManager.promptResults.collectAsState(initial = null)

    val authState by viewModel.authState.collectAsState()
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isUnlockedAnimating by remember { mutableStateOf(false) }

    val badgeScale by animateFloatAsState(
        targetValue = if (isUnlockedAnimating) 1.15f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "unlockBadgeScale"
    )

    LaunchedEffect(biometricResult) {
        if (biometricResult is BiometricPromptManager.BiometricResult.AuthenticationSuccess && !isUnlockedAnimating) {
            isUnlockedAnimating = true
            delay(260)
            onUnlockSuccess()
        }
    }

    LaunchedEffect(authState.isSuccess) {
        if (authState.isSuccess && !isUnlockedAnimating) {
            isUnlockedAnimating = true
            delay(220)
            onUnlockSuccess()
        }
    }

    LaunchedEffect(authState.error) {
        authState.error?.let {
            android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_SHORT).show()
            viewModel.resetError()
        }
    }

    // Auto show prompt on first load
    LaunchedEffect(Unit) {
        biometricManager.showBiometricPrompt(
            title = "Mở khóa ứng dụng",
            description = "Xác thực để truy cập Lyang Savings"
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(appBackgroundBrush())
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedContent(targetState = isUnlockedAnimating, label = "lockIconState") { unlocked ->
                if (unlocked) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .scale(badgeScale)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            SolarIcons.CheckCircle,
                            contentDescription = "Đã mở khóa",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(52.dp)
                        )
                    }
                } else {
                    Surface(
                        modifier = Modifier.size(104.dp),
                        shape = RoundedCornerShape(28.dp),
                        shadowElevation = 8.dp,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "Lyang Savings",
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = if (isUnlockedAnimating) "Chào mừng trở lại!" else "Lyang Savings đã khóa",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isUnlockedAnimating) "Đang mở trang chủ..." else "Xác thực sinh trắc học hoặc nhập mật khẩu để tiếp tục",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Mật khẩu") },
                        leadingIcon = {
                            Icon(
                                SolarIcons.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) SolarIcons.Eye else SolarIcons.EyeClosed,
                                    contentDescription = "Ẩn/Hiện mật khẩu",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email?.let { email ->
                                viewModel.login(email, password)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        enabled = !authState.isLoading && password.isNotBlank() && !isUnlockedAnimating
                    ) {
                        if (authState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Xác nhận mật khẩu", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    FilledTonalButton(
                        onClick = {
                            biometricManager.showBiometricPrompt(
                                title = "Mở khóa ứng dụng",
                                description = "Xác thực để truy cập Lyang Savings"
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        enabled = !isUnlockedAnimating
                    ) {
                        Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Dùng vân tay / khuôn mặt", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            biometricResult?.let { result ->
                if (result !is BiometricPromptManager.BiometricResult.AuthenticationSuccess) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = when (result) {
                            is BiometricPromptManager.BiometricResult.AuthenticationError -> "Lỗi xác thực: ${result.error}"
                            BiometricPromptManager.BiometricResult.AuthenticationFailed -> "Xác thực thất bại, vui lòng thử lại"
                            BiometricPromptManager.BiometricResult.AuthenticationNotSet -> "Chưa cài đặt vân tay/khuôn mặt trên máy"
                            BiometricPromptManager.BiometricResult.FeatureUnavailable -> "Thiết bị không hỗ trợ sinh trắc học"
                            BiometricPromptManager.BiometricResult.HardwareUnavailable -> "Cảm biến đang không khả dụng"
                            BiometricPromptManager.BiometricResult.AuthenticationSuccess -> ""
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )

                    if (result == BiometricPromptManager.BiometricResult.AuthenticationNotSet) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(
                            onClick = {
                                context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                            }
                        ) {
                            Text("Mở cài đặt bảo mật", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = onLogoutClick, enabled = !isUnlockedAnimating) {
                Text(
                    text = "Đăng xuất tài khoản khác",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

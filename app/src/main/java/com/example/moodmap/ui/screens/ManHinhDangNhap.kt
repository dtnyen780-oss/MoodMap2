package com.example.moodmap.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moodmap.viewmodel.PhienLamViecViewModel
import kotlinx.coroutines.launch

// Man hinh chao mung hien thi lan dau khi chua co phien lam viec
@Composable
fun ManHinhDangNhap(
    // Callback goi khi nguoi dung hoan tat thiet lap, NavHost se chuyen sang TrangChu
    onDangNhapThanhCong: () -> Unit,
    phienViewModel: PhienLamViecViewModel
) {
    // State luu ten nguoi dung dang nhap
    var tenNguoiDung by remember { mutableStateOf("") }

    // State kiem soat hien thi animation khi man hinh duoc tai
    var hienThiNdung by remember { mutableStateOf(false) }

    // SnackbarHostState de hien thi canh bao validation
    val snackbarHostState = remember { SnackbarHostState() }

    // CoroutineScope de goi suspend function trong lambda
    val scope = rememberCoroutineScope()

    // Controller an ban phim sau khi nhan nut
    val banPhim = LocalSoftwareKeyboardController.current

    // LaunchedEffect chay 1 lan khi composable duoc tao lan dau
    // Kich hoat animation hien thi noi dung
    LaunchedEffect(Unit) {
        hienThiNdung = true
    }

    // Xu ly dang nhap: kiem tra Validation truoc khi luu
    fun xuLyDangNhap() {
        if (tenNguoiDung.isBlank()) {
            scope.launch {
                snackbarHostState.showSnackbar("Vui long nhap ten cua ban!")
            }
            return
        }
        banPhim?.hide()
        phienViewModel.thietLapPhienLamViec(tenNguoiDung.trim())
        onDangNhapThanhCong()
    }

    // Nen gradient tu mau nen chinh den mau container
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    )
                )
            )
    ) {
        // AnimatedVisibility kiem soat animation truot len va fade in khi tai man hinh
        AnimatedVisibility(
            visible = hienThiNdung,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 })
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Vung hien thi logo ung dung (emoji lam placeholder)
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "\uD83D\uDCD4", fontSize = 48.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Ten ung dung
                Text(
                    text = "MoodMap",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Mo ta ngan ung dung
                Text(
                    text = "Nhat ky tam trang ca nhan cua ban",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(48.dp))

                // Card chua form nhap ten nguoi dung
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Xin chao!",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Hay cho chung toi biet ten ban de bat dau",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // TextField nhap ten nguoi dung
                        OutlinedTextField(
                            value = tenNguoiDung,
                            onValueChange = { tenNguoiDung = it },
                            label = { Text("Ten cua ban") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            // Nut Done tren ban phim goi truc tiep xuLyDangNhap
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { xuLyDangNhap() }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                focusedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Nut bat dau — goi xuLyDangNhap
                        Button(
                            onClick = { xuLyDangNhap() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(
                                text = "Bat dau hanh trinh",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }

        // SnackbarHost dat o goc duoi de hien thi canh bao validation
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

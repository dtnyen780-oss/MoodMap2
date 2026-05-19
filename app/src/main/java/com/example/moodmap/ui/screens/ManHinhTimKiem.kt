package com.example.moodmap.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.moodmap.ui.components.TheNhatKy
import com.example.moodmap.viewmodel.NhatKyViewModel

// Man hinh Tim Kiem rieng biet - nen hong, khong hien noi dung Trang Chu phia sau
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManHinhTimKiem(
    navController: NavController,
    nhatKyViewModel: NhatKyViewModel
) {
    // Collect danh sach nhat ky tu ViewModel
    val danhSachNhatKy by nhatKyViewModel.tatCaNhatKy.collectAsState()

    // State tu khoa tim kiem
    var tuKhoa by remember { mutableStateOf("") }

    // FocusRequester de tu dong mo ban phim khi vao man hinh
    val focusRequester = remember { FocusRequester() }

    // Tinh ket qua tim kiem theo tieu de
    val ketQua = remember(danhSachNhatKy, tuKhoa) {
        if (tuKhoa.isBlank()) emptyList()
        else danhSachNhatKy.filter { it.tieuDe.contains(tuKhoa, ignoreCase = true) }
    }

    // Auto-focus o tim kiem ngay khi vao man hinh
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Scaffold(
        // Nen toan man hinh mau hong giong Trang Chu
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                // Nut quay lai
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowBack,
                            contentDescription = "Quay lai",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                // O nhap lieu tim kiem hoa vao TopAppBar
                title = {
                    OutlinedTextField(
                        value = tuKhoa,
                        onValueChange = { tuKhoa = it },
                        placeholder = {
                            Text(
                                "Nhap tieu de de tim kiem...",
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        singleLine = true,
                        // An vien de TextField hoa vao nen TopAppBar
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            when {
                // TH1: Chua nhap tu khoa - hien huong dan
                tuKhoa.isBlank() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "\uD83D\uDD0D", fontSize = 52.sp)
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Nhap tieu de de bat dau tim kiem",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // TH2: Co tu khoa nhung khong co ket qua
                ketQua.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "\uD83D\uDCD4", fontSize = 52.sp)
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Khong tim thay nhat ky nao co ten nhu vay",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // TH3: Co ket qua - hien danh sach khop
                else -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tim thay ${ketQua.size} ket qua",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(items = ketQua, key = { it.maNhatKy }) { nhatKy ->
                            // Trong man hinh tim kiem: click de mo chinh sua, khong co swipe xoa
                            TheNhatKy(
                                nhatKy = nhatKy,
                                onXoa = { /* Khong ho tro xoa trong man hinh tim kiem */ },
                                onSua = {
                                    navController.navigate("viet_nhat_ky?maNhatKy=${nhatKy.maNhatKy}")
                                },
                                onClick = {
                                    navController.navigate("viet_nhat_ky?maNhatKy=${nhatKy.maNhatKy}")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

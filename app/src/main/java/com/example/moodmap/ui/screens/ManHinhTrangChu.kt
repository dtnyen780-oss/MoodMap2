package com.example.moodmap.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.moodmap.R
import com.example.moodmap.data.local.entity.ThucTheNhatKy
import com.example.moodmap.ui.DuongDan
import com.example.moodmap.ui.components.TheNhatKy
import com.example.moodmap.ui.components.ThanhDieuHuong
import com.example.moodmap.viewmodel.NhatKyViewModel
import com.example.moodmap.viewmodel.PhienLamViecViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManHinhTrangChu(
    navController: NavController,
    nhatKyViewModel: NhatKyViewModel,
    phienViewModel: PhienLamViecViewModel
) {
    // Collect cac StateFlow tu ViewModel
    val danhSachNhatKy by nhatKyViewModel.tatCaNhatKy.collectAsState()
    val tenNguoiDung by phienViewModel.tenNguoiDung.collectAsState()
    val cauNoi by nhatKyViewModel.cauNoiHienTai.collectAsState()

    // State quan ly xoa, tim kiem, sap xep
    var nhatKyChoXoa by remember { mutableStateOf<ThucTheNhatKy?>(null) }
    var dangTimKiem by remember { mutableStateOf(false) }
    var tuKhoaTimKiem by remember { mutableStateOf("") }
    var moDropdownSapXep by remember { mutableStateOf(false) }
    var moiNhatTruoc by remember { mutableStateOf(true) }

    // FocusRequester de tu dong mo ban phim khi vao che do tim kiem
    val focusRequester = remember { FocusRequester() }

    // Tinh danh sach sau khi sap xep va loc theo tu khoa
    val danhSachHienThi = remember(danhSachNhatKy, tuKhoaTimKiem, moiNhatTruoc) {
        val daSapXep = if (moiNhatTruoc) danhSachNhatKy else danhSachNhatKy.reversed()
        if (tuKhoaTimKiem.isBlank()) daSapXep
        else daSapXep.filter { it.tieuDe.contains(tuKhoaTimKiem, ignoreCase = true) }
    }

    // Tu dong focus o tim kiem khi bat dau che do tim kiem
    LaunchedEffect(dangTimKiem) {
        if (dangTimKiem) focusRequester.requestFocus()
    }

    Scaffold(
        topBar = {
            if (dangTimKiem) {
                // TopAppBar che do tim kiem: back arrow + o nhap lieu
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = {
                            dangTimKiem = false
                            tuKhoaTimKiem = ""
                        }) {
                            Icon(Icons.Rounded.ArrowBack, contentDescription = "Quay lai")
                        }
                    },
                    title = {
                        OutlinedTextField(
                            value = tuKhoaTimKiem,
                            onValueChange = { tuKhoaTimKiem = it },
                            placeholder = { Text("Tim kiem theo tieu de...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            )
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            } else {
                // CenterAlignedTopAppBar: ten app "MoodMap" nam o CHINH GIUA
                CenterAlignedTopAppBar(
                    // Icon menu 3 gach o goc trai
                    navigationIcon = {
                        IconButton(onClick = { /* TODO: mo NavigationDrawer o Buoc 9 */ }) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Mo menu",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    // Ten app nam giua TopAppBar
                    title = {
                        Text(
                            text = "MoodMap",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    // Chi giu lai icon Sort o goc phai
                    actions = {
                        Box {
                            IconButton(onClick = { moDropdownSapXep = true }) {
                                Icon(
                                    Icons.Rounded.Sort,
                                    contentDescription = "Sap xep",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            DropdownMenu(
                                expanded = moDropdownSapXep,
                                onDismissRequest = { moDropdownSapXep = false }
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "Moi nhat len dau",
                                            color = if (moiNhatTruoc) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = { moiNhatTruoc = true; moDropdownSapXep = false }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "Cu nhat len dau",
                                            color = if (!moiNhatTruoc) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = { moiNhatTruoc = false; moDropdownSapXep = false }
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        },
        bottomBar = {
            ThanhDieuHuong(
                navController = navController,
                onTaoMoi = { navController.navigate("viet_nhat_ky?maNhatKy=-1") }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Loi chao nho hon - dung bodySmall
            Text(
                text = "Xin chao, $tenNguoiDung! 👋,\nHôm nay tâm trạng của bạn thế nào?",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                // Anh nen co dinh tu drawable, khong can internet
                Image(
                    painter = painterResource(id = R.drawable.anh_nen_cau_noi_1779175792735),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Lop phu toi de chu doc duoc tren nen sang
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.38f))
                )

                // Van ban cau noi dat o chinh giua voi mau vang am, chu to hon
                Text(
                    text = "“$cauNoi”",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFFFF3B0),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tieu de section danh sach
            Text(
                text = "Nhat ky cua ban (${danhSachNhatKy.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Phan chia 3 truong hop hien thi
            when {
                // TH1: Tim kiem nhung khong co ket qua phu hop
                danhSachHienThi.isEmpty() && tuKhoaTimKiem.isNotBlank() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "\uD83D\uDD0D", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Khong tim thay nhat ky nao co ten nhu vay",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // TH2: Chua co nhat ky nao trong database
                danhSachNhatKy.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "\uD83D\uDCD4", fontSize = 56.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Chua co nhat ky nao",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                            Text(
                                text = "Nhan nut + de bat dau ghi chep",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                            )
                        }
                    }
                }

                // TH3: Co du lieu - render LazyColumn voi SwipeToDismiss
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(items = danhSachHienThi, key = { it.maNhatKy }) { nhatKy ->
                            TheNhatKy(
                                nhatKy = nhatKy,
                                onXoa = { nhatKyChoXoa = nhatKy },
                                // Vuot phai: mo man hinh sua
                                onSua = {
                                    navController.navigate("sua_nhat_ky/${nhatKy.maNhatKy}")
                                },
                                // Click vao card: mo man hinh sua de xem va sua
                                onClick = {
                                    navController.navigate("sua_nhat_ky/${nhatKy.maNhatKy}")
                                }
                            )
                        }
                    }
                }
            }
        }

        // AlertDialog xac nhan xoa
        nhatKyChoXoa?.let { nhatKy ->
            AlertDialog(
                onDismissRequest = { nhatKyChoXoa = null },
                title = {
                    Text("Xoa nhat ky?", style = MaterialTheme.typography.titleMedium)
                },
                text = {
                    Text(
                        "Ban co chac muon xoa \"${nhatKy.tieuDe}\"? Hanh dong nay khong the hoan tac.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        nhatKyViewModel.xoaNhatKy(nhatKy)
                        nhatKyChoXoa = null
                    }) {
                        Text("Xoa", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { nhatKyChoXoa = null }) {
                        Text("Huy")
                    }
                }
            )
        }
    }
}

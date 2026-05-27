package com.example.moodmap.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.moodmap.ui.components.TheNhatKy
import com.example.moodmap.ui.components.ThanhDieuHuong
import com.example.moodmap.viewmodel.NhatKyViewModel

// Bảng tên cảm xúc để hiển thị tiêu đề và filter
private val TEN_CAM_XUC = mapOf(
    1 to "Vui vẻ",
    2 to "Buồn bã",
    3 to "Bình thường",
    4 to "Lo lắng",
    5 to "Tức giận",
    6 to "Mệt mỏi"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManHinhDanhSach(
    navController: NavController,
    nhatKyViewModel: NhatKyViewModel,
    maCamXucMacDinh: Int? = null
) {
    val danhSachNhatKy by nhatKyViewModel.tatCaNhatKy.collectAsState()
    var maCamXucLoc by remember { mutableStateOf(maCamXucMacDinh) }
    var moMenuLoc by remember { mutableStateOf(false) }
    var tuKhoaTimKiem by remember { mutableStateOf("") }

    // Lọc danh sách theo mã cảm xúc và từ khóa tìm kiếm
    val danhSachHienThi = remember(danhSachNhatKy, maCamXucLoc, tuKhoaTimKiem) {
        danhSachNhatKy.filter { nhatKy ->
            val matchCamXuc = maCamXucLoc == null || nhatKy.maCamXuc == maCamXucLoc
            val matchTuKhoa = tuKhoaTimKiem.isBlank() || 
                             nhatKy.noiDung.contains(tuKhoaTimKiem, ignoreCase = true) ||
                             nhatKy.tieuDe.contains(tuKhoaTimKiem, ignoreCase = true)
            matchCamXuc && matchTuKhoa
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                title = {
                    Text(
                        text = if (maCamXucLoc == null) "Tất cả nhật ký" else "Nhật ký: ${TEN_CAM_XUC[maCamXucLoc]}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                actions = {
                    Box {
                        IconButton(onClick = { moMenuLoc = true }) {
                            Icon(Icons.Rounded.FilterList, contentDescription = "Lọc")
                        }
                        DropdownMenu(
                            expanded = moMenuLoc,
                            onDismissRequest = { moMenuLoc = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Tất cả") },
                                onClick = { maCamXucLoc = null; moMenuLoc = false }
                            )
                            TEN_CAM_XUC.forEach { (id, ten) ->
                                DropdownMenuItem(
                                    text = { Text(ten) },
                                    onClick = { maCamXucLoc = id; moMenuLoc = false }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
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
            // THANH TIM KIEM
            OutlinedTextField(
                value = tuKhoaTimKiem,
                onValueChange = { tuKhoaTimKiem = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                placeholder = { Text("Tìm kiếm tiêu đề hoặc nội dung...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                )
            )

            if (danhSachHienThi.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Empty", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Không có nhật ký nào phù hợp",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
                ) {
                    items(items = danhSachHienThi, key = { it.maNhatKy }) { nhatKy ->
                        TheNhatKy(
                            nhatKy = nhatKy,
                            onXoa = { nhatKyViewModel.xoaNhatKy(nhatKy) },
                            onSua = { navController.navigate("sua_nhat_ky/${nhatKy.maNhatKy}") },
                            onClick = { navController.navigate("sua_nhat_ky/${nhatKy.maNhatKy}") }
                        )
                    }
                }
            }
        }
    }
}

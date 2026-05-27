package com.example.moodmap.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.moodmap.data.local.entity.ThucTheNhatKy
import com.example.moodmap.ui.components.ThanhDieuHuong
import com.example.moodmap.ui.components.TheNhatKy
import com.example.moodmap.utils.layNgayTrongThang
import com.example.moodmap.viewmodel.NhatKyViewModel
import java.util.*

private val THONG_TIN_CAM_XUC = mapOf(
    1 to Pair("Vui vẻ", "\uD83D\uDE0A"),
    2 to Pair("Buồn bã", "\uD83D\uDE22"),
    3 to Pair("Bình thường", "\uD83D\uDE10"),
    4 to Pair("Lo lắng", "\uD83D\uDE30"),
    5 to Pair("Tức giận", "\uD83D\uDE20"),
    6 to Pair("Mệt mỏi", "\uD83D\uDE34")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManHinhLich(
    navController: NavController,
    nhatKyViewModel: NhatKyViewModel
) {
    val thangDangXem by nhatKyViewModel.thangDangXem.collectAsState()
    val nhatKyTrongThang by nhatKyViewModel.nhatKyTheoThang.collectAsState()
    
    // Ngày đang được chọn để xem chi tiết bên dưới lịch
    var ngayDuocChon by remember { mutableStateOf<Int?>(null) }
    
    // Reset ngày chọn khi đổi tháng
    LaunchedEffect(thangDangXem) {
        ngayDuocChon = null
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Lịch tâm trạng",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Quay lại"
                        )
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
            // Bộ điều hướng tháng
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { nhatKyViewModel.chuyenThangTruoc() }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Tháng trước")
                }
                
                Text(
                    text = "Tháng ${thangDangXem.second + 1}, ${thangDangXem.first}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                IconButton(onClick = { nhatKyViewModel.chuyenThangSau() }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Tháng sau")
                }
            }

            // Lưới lịch
            LichGrid(
                nam = thangDangXem.first,
                thang = thangDangXem.second,
                nhatKyTrongThang = nhatKyTrongThang,
                ngayDuocChon = ngayDuocChon,
                onNgayClick = { ngay -> ngayDuocChon = ngay }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Danh sách nhật ký của ngày được chọn
            Text(
                text = if (ngayDuocChon == null) "Chọn một ngày để xem" else "Nhật ký ngày $ngayDuocChon",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            val nhatKyCuaNgay = if (ngayDuocChon != null) {
                nhatKyTrongThang.filter { layNgayTrongThang(it.thoiGianTao) == ngayDuocChon }
            } else emptyList()

            if (nhatKyCuaNgay.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(nhatKyCuaNgay) { nhatKy ->
                        TheNhatKy(
                            nhatKy = nhatKy,
                            onXoa = { nhatKyViewModel.xoaNhatKy(nhatKy) },
                            onSua = { navController.navigate("viet_nhat_ky?maNhatKy=${nhatKy.maNhatKy}") },
                            onClick = { navController.navigate("viet_nhat_ky?maNhatKy=${nhatKy.maNhatKy}") }
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (ngayDuocChon != null) {
                        Text("Không có ghi chép nào trong ngày này.")
                    }
                }
            }
        }
    }
}

@Composable
fun LichGrid(
    nam: Int,
    thang: Int,
    nhatKyTrongThang: List<ThucTheNhatKy>,
    ngayDuocChon: Int?,
    onNgayClick: (Int) -> Unit
) {
    val lich = Calendar.getInstance()
    lich.set(nam, thang, 1)
    
    val ngayTrongTuanDauTien = lich.get(Calendar.DAY_OF_WEEK) // 1: Sunday, 2: Monday...
    val tongSoNgay = lich.getActualMaximum(Calendar.DAY_OF_MONTH)
    
    // Header thứ trong tuần
    val cacThu = listOf("CN", "T2", "T3", "T4", "T5", "T6", "T7")
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            cacThu.forEach { thu ->
                Text(
                    text = thu,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Render các ô ngày
        val oTrongDau = ngayTrongTuanDauTien - 1
        val tongSoO = oTrongDau + tongSoNgay
        val soHang = (tongSoO + 6) / 7
        
        for (hang in 0 until soHang) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (cot in 0 until 7) {
                    val chiSoO = hang * 7 + cot
                    val ngay = chiSoO - oTrongDau + 1
                    
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (ngay in 1..tongSoNgay) {
                            val nhatKyNgayNay = nhatKyTrongThang.filter { layNgayTrongThang(it.thoiGianTao) == ngay }
                            val isSelected = ngay == ngayDuocChon
                            
                            O_Ngay(
                                ngay = ngay,
                                emoji = nhatKyNgayNay.firstOrNull()?.let { THONG_TIN_CAM_XUC[it.maCamXuc]?.second },
                                isSelected = isSelected,
                                onClick = { onNgayClick(ngay) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun O_Ngay(
    ngay: Int,
    emoji: String?,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                else Color.Transparent
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = ngay.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            if (emoji != null) {
                Text(text = emoji, fontSize = 14.sp)
            } else {
                // Giữ chỗ để không bị lệch layout
                Box(modifier = Modifier.size(14.dp))
            }
        }
    }
}

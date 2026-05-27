package com.example.moodmap.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.moodmap.ui.components.ThanhDieuHuong
import com.example.moodmap.viewmodel.NhatKyViewModel
import com.example.moodmap.viewmodel.PhamViThongKe

// Bảng màu và thông tin icon cảm xúc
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
fun ManHinhThongKe(
    navController: NavController,
    nhatKyViewModel: NhatKyViewModel
) {
    val thongKe by nhatKyViewModel.thongKe.collectAsState()
    val phamVi by nhatKyViewModel.phamViThongKe.collectAsState()
    val thoiGian by nhatKyViewModel.thoiGianThongKe.collectAsState()
    var showMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Thống kê cảm xúc",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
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
                actions = {
                    Box(modifier = Modifier.padding(end = 8.dp)) {
                        OutlinedButton(
                            onClick = { showMenu = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = when (phamVi) {
                                    PhamViThongKe.TUAN -> "Tuần này"
                                    PhamViThongKe.THANG -> "Tháng"
                                    PhamViThongKe.NAM -> "Năm"
                                    PhamViThongKe.TAT_CA -> "Tất cả"
                                },
                                style = MaterialTheme.typography.labelMedium
                            )
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Tuần này") },
                                onClick = {
                                    nhatKyViewModel.setPhamViThongKe(PhamViThongKe.TUAN)
                                    showMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Theo tháng") },
                                onClick = {
                                    nhatKyViewModel.setPhamViThongKe(PhamViThongKe.THANG)
                                    showMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Theo năm") },
                                onClick = {
                                    nhatKyViewModel.setPhamViThongKe(PhamViThongKe.NAM)
                                    showMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Tất cả") },
                                onClick = {
                                    nhatKyViewModel.setPhamViThongKe(PhamViThongKe.TAT_CA)
                                    showMenu = false
                                }
                            )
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp)
        ) {
            // BỘ CHỌN THỜI GIAN (Chỉ hiện khi lọc theo THANG hoặc NAM)
            if (phamVi == PhamViThongKe.THANG || phamVi == PhamViThongKe.NAM) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            if (phamVi == PhamViThongKe.THANG) {
                                var m = thoiGian.second - 1
                                var y = thoiGian.first
                                if (m < 0) { m = 11; y-- }
                                nhatKyViewModel.setThoiGianThongKe(y, m)
                            } else {
                                nhatKyViewModel.setThoiGianThongKe(thoiGian.first - 1, thoiGian.second)
                            }
                        }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Trở về")
                        }
                        
                        Text(
                            text = if (phamVi == PhamViThongKe.THANG) 
                                "Tháng ${thoiGian.second + 1}/${thoiGian.first}"
                                else "Năm ${thoiGian.first}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        IconButton(onClick = {
                            if (phamVi == PhamViThongKe.THANG) {
                                var m = thoiGian.second + 1
                                var y = thoiGian.first
                                if (m > 11) { m = 0; y++ }
                                nhatKyViewModel.setThoiGianThongKe(y, m)
                            } else {
                                nhatKyViewModel.setThoiGianThongKe(thoiGian.first + 1, thoiGian.second)
                            }
                        }) {
                            Icon(Icons.Default.ArrowForward, contentDescription = "Tiếp")
                        }
                    }
                }
            }

            // MOOD STREAK & TREND
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TheThongKeNho(
                        tieuDe = "Mood Streak",
                        giaTri = "${thongKe.chuoiNgayLienTiep} ngày",
                        emoji = "\uD83D\uDD25",
                        mauNen = Color(0xFFFFF3E0),
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("lich") }
                    )
                    
                    val trendText = when (thongKe.xuHuongCamXuc) {
                        1 -> "Tốt hơn"
                        -1 -> "Kém hơn"
                        else -> "Ổn định"
                    }
                    val trendEmoji = when (thongKe.xuHuongCamXuc) {
                        1 -> "\uD83D\uDCC8"
                        -1 -> "\uD83D\uDCC9"
                        else -> "➡\uFE0F"
                    }
                    TheThongKeNho(
                        tieuDe = "Mood Trend",
                        giaTri = trendText, // Sẽ hiển thị "Kém hơn" nếu dữ liệu đi xuống
                        emoji = trendEmoji,
                        mauNen = Color(0xFFE1F5FE),
                        modifier = Modifier.weight(1f),
                        onClick = { 
                            // Có thể điều hướng đến màn hình chi tiết biểu đồ trend trong tương lai
                        }
                    )
                }
            }

            // PHẦN 1: BIỂU ĐỒ CỘT DẠNG ICON (WOW)
            item {
                BieuDoCamXuc(phanBo = thongKe.phanBoCamXuc)
            }

            // PHẦN MỚI: BIỂU ĐỒ XU HƯỚNG CẢM XÚC (LINE CHART)
            item {
                BieuDoXuHuong(duLieu = thongKe.duLieuXuHuong)
            }

            // PHẦN MỚI: NHẬN XÉT THÔNG MINH (AI INSIGHT)
            item {
                TheNhanXetAI(nhanXet = thongKe.nhanXetThongMinh)
            }

            item {
                Text(
                    text = "Chi tiết chỉ số",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // PHẦN 2: CÁC THẺ THỐNG KÊ TỔNG QUAN
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TheThongKeNho(
                        tieuDe = "Tổng mood",
                        giaTri = thongKe.tongSoBaiViet.toString(),
                        emoji = "\uD83D\uDCDD",
                        mauNen = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("danh_sach") }
                    )
                    
                    val camXucId = thongKe.camXucPhoTacNhat
                    val (ten, emoji) = THONG_TIN_CAM_XUC[camXucId] ?: Pair("N/A", "\uD83D\uDE36")
                    TheThongKeNho(
                        tieuDe = "Hay nhất",
                        giaTri = ten,
                        emoji = emoji,
                        mauNen = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.weight(1f),
                        onClick = { 
                            if (camXucId != null) {
                                navController.navigate("danh_sach?maCamXuc=$camXucId")
                            }
                        }
                    )
                }
            }

            // PHẦN 3: SO SÁNH VUI / BUỒN
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TheThongKeNho(
                        tieuDe = "Ngày vui",
                        giaTri = thongKe.soNgayVui.toString(),
                        emoji = "\uD83D\uDE0A",
                        mauNen = Color(0xFFE8F5E9),
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("danh_sach?maCamXuc=1") }
                    )
                    TheThongKeNho(
                        tieuDe = "Ngày buồn",
                        giaTri = thongKe.soNgayBuon.toString(),
                        emoji = "\uD83D\uDE22",
                        mauNen = Color(0xFFFFEBEE),
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("danh_sach?maCamXuc=2") }
                    )
                }
            }
        }
    }
}

@Composable
fun BieuDoCamXuc(phanBo: Map<Int, Int>) {
    // Tìm giá trị lớn nhất để tính toán tỷ lệ chiều cao của cột
    val maxCount = phanBo.values.maxOrNull()?.coerceAtLeast(1) ?: 1
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Phân bổ cảm xúc",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                // Duyệt qua 6 loại cảm xúc từ Vui (1) đến Mệt mỏi (6)
                (1..6).forEach { id ->
                    val count = phanBo[id] ?: 0
                    val heightFactor by animateFloatAsState(
                        targetValue = count.toFloat() / maxCount,
                        animationSpec = tween(durationMillis = 1000),
                        label = "barHeight"
                    )
                    
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        if (count > 0) {
                            Text(
                                text = count.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        // Cột biểu đồ
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .fillMaxHeight(heightFactor.coerceAtLeast(0.05f) * 0.75f)
                                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                        )
                                    )
                                )
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Icon Emoji
                        Text(
                            text = THONG_TIN_CAM_XUC[id]?.second ?: "😶",
                            fontSize = 26.sp,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
fun BieuDoXuHuong(duLieu: List<Pair<Long, Int>>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Biến đổi cảm xúc",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (duLieu.size < 2) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Cần thêm dữ liệu để vẽ biểu đồ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            } else {
                val mauPrimary = MaterialTheme.colorScheme.primary
                
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .padding(vertical = 8.dp)
                ) {
                    val width = size.width
                    val height = size.height
                    
                    val maxTime = duLieu.maxOf { it.first }
                    val minTime = duLieu.minOf { it.first }
                    val timeRange = (maxTime - minTime).coerceAtLeast(1L)
                    
                    val path = Path()
                    duLieu.forEachIndexed { index, pair ->
                        val x = ((pair.first - minTime).toFloat() / timeRange) * width
                        // Điểm số từ 1-5, đảo ngược trục Y (y=0 ở trên cùng)
                        val y = height - ((pair.second - 1).toFloat() / 4f) * height
                        
                        if (index == 0) {
                            path.moveTo(x, y)
                        } else {
                            path.lineTo(x, y)
                        }
                    }
                    
                    drawPath(
                        path = path,
                        color = mauPrimary,
                        style = Stroke(width = 3.dp.toPx())
                    )
                    
                    // Vẽ các điểm nút
                    duLieu.forEach { pair ->
                        val x = ((pair.first - minTime).toFloat() / timeRange) * width
                        val y = height - ((pair.second - 1).toFloat() / 4f) * height
                        drawCircle(
                            color = mauPrimary,
                            radius = 4.dp.toPx(),
                            center = androidx.compose.ui.geometry.Offset(x, y)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Tệ", style = MaterialTheme.typography.labelSmall)
                Text("Ổn", style = MaterialTheme.typography.labelSmall)
                Text("Tuyệt", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun TheNhanXetAI(nhanXet: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "Góc nhận xét",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = nhanXet,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun TheThongKeNho(
    tieuDe: String, 
    giaTri: String, 
    emoji: String, 
    mauNen: Color, 
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = mauNen),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color.White.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 22.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = giaTri,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = tieuDe,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

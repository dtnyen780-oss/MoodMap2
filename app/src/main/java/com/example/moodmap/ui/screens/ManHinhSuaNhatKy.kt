package com.example.moodmap.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.moodmap.data.local.entity.ThucTheNhatKy
import com.example.moodmap.viewmodel.NhatKyViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Data class dung chung cho cac item cam xuc trong man hinh sua
private data class ItemCamXucSua(val ma: Int, val emoji: String, val nhan: String)

private val CAM_XUC_SUA = listOf(
    ItemCamXucSua(1, "\uD83D\uDE0A", "Vui ve"),
    ItemCamXucSua(2, "\uD83E\uDD73", "Phan khich"),
    ItemCamXucSua(3, "\uD83D\uDE0C", "Tu hao"),
    ItemCamXucSua(4, "\uD83D\uDE14", "Binh yen"),
    ItemCamXucSua(5, "\uD83D\uDE10", "Binh thuong"),
    ItemCamXucSua(6, "\uD83D\uDE34", "Met moi"),
    ItemCamXucSua(7, "\uD83D\uDE30", "Lo lang"),
    ItemCamXucSua(8, "\uD83D\uDE22", "Buon"),
    ItemCamXucSua(9, "\uD83D\uDE11", "Chan nan"),
    ItemCamXucSua(10, "\uD83D\uDE20", "Tuc gian"),
    ItemCamXucSua(11, "\uD83E\uDD37", "Khong biet")
)

// Man hinh Sua Nhat Ky: hien thi day du thong tin va cho phep chinh sua
// maNhatKy: ID ban ghi can sua, bat buoc truyen vao
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManHinhSuaNhatKy(
    navController: NavController,
    nhatKyViewModel: NhatKyViewModel,
    maNhatKy: Int
) {
    val nhatKyHienTai by nhatKyViewModel.nhatKyDangSua.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Dinh dang thoi gian hien thi trong TextField
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    // States cua form
    var tieuDe by remember { mutableStateOf("") }
    var noiDung by remember { mutableStateOf("") }
    var maCamXucChon by remember { mutableIntStateOf(1) }
    var ngayGioNhap by remember { mutableStateOf("") }

    // State dieu khien giao dien
    var hienAlertXoa by remember { mutableStateOf(false) }
    var hienBottomSheetCamXuc by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Tai du lieu nhat ky can sua khi lan dau vao man hinh
    LaunchedEffect(maNhatKy) {
        nhatKyViewModel.taiNhatKyDeSua(maNhatKy)
    }

    // Khi du lieu san sang: dien day du vao cac o form
    LaunchedEffect(nhatKyHienTai) {
        nhatKyHienTai?.let { nk ->
            tieuDe = nk.tieuDe
            noiDung = nk.noiDung
            maCamXucChon = nk.maCamXuc
            ngayGioNhap = sdf.format(Date(nk.thoiGianTao))
        }
    }

    // Ham xu ly luu sau khi chinh sua
    fun xuLyLuu() {
        if (tieuDe.isBlank()) {
            scope.launch { snackbarHostState.showSnackbar("Tieu de khong duoc de trong!") }
            return
        }
        if (noiDung.isBlank()) {
            scope.launch { snackbarHostState.showSnackbar("Noi dung khong duoc de trong!") }
            return
        }
        // Parse thoi gian nguoi dung nhap; neu rong hoac sai dinh dang → lay thoi gian hien tai
        val thoiGian = if (ngayGioNhap.isBlank()) {
            System.currentTimeMillis()
        } else {
            try {
                sdf.parse(ngayGioNhap)?.time ?: System.currentTimeMillis()
            } catch (e: Exception) {
                System.currentTimeMillis()
            }
        }
        val nhatKyLuu = ThucTheNhatKy(
            maNhatKy = maNhatKy,
            thoiGianTao = thoiGian,
            tieuDe = tieuDe.trim(),
            noiDung = noiDung.trim(),
            maCamXuc = maCamXucChon,
            maThoiTiet = nhatKyHienTai?.maThoiTiet,
            duongDanAnh = nhatKyHienTai?.duongDanAnh
        )
        nhatKyViewModel.suaNhatKy(nhatKyLuu)
        nhatKyViewModel.datLaiNhatKyDangSua()
        navController.popBackStack()
    }

    val emojiHienTai = CAM_XUC_SUA.find { it.ma == maCamXucChon }?.emoji ?: "\uD83D\uDE0A"

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                // Nut quay lai o goc trai
                navigationIcon = {
                    IconButton(onClick = {
                        nhatKyViewModel.datLaiNhatKyDangSua()
                        navController.popBackStack()
                    }) {
                        Icon(
                            Icons.Rounded.ArrowBack,
                            contentDescription = "Quay lai",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                title = {
                    Text(
                        text = "Chinh sua nhat ky",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                // Nut thung rac o goc phai: mo AlertDialog xac nhan xoa
                actions = {
                    IconButton(onClick = { hienAlertXoa = true }) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = "Xoa nhat ky",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        // Nut Luu co dinh o phia duoi man hinh
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = { xuLyLuu() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = "Luu thay doi",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // O nhap thoi gian
            OutlinedTextField(
                value = ngayGioNhap,
                onValueChange = { ngayGioNhap = it },
                label = { Text("Thoi gian (dd/MM/yyyy HH:mm)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor = MaterialTheme.colorScheme.primary
                )
            )
            // Ghi chu nho ben duoi o thoi gian
            Text(
                text = "Neu ban de trong, MoodMap se lay thoi gian hien tai nhe!",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f)
            )

            // Sticker cam xuc: nhan vao de mo BottomSheet chon lai
            Text(
                text = "Cam xuc",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape
                    )
                    .clip(CircleShape)
                    .clickable { hienBottomSheetCamXuc = true },
                contentAlignment = Alignment.Center
            ) {
                Text(text = emojiHienTai, fontSize = 32.sp)
            }

            // O nhap tieu de
            OutlinedTextField(
                value = tieuDe,
                onValueChange = { tieuDe = it },
                label = { Text("Tieu de *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor = MaterialTheme.colorScheme.primary
                )
            )

            // O nhap noi dung
            OutlinedTextField(
                value = noiDung,
                onValueChange = { noiDung = it },
                label = { Text("Noi dung *") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                shape = RoundedCornerShape(16.dp),
                minLines = 5,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor = MaterialTheme.colorScheme.primary
                )
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    // AlertDialog xac nhan xoa - hien khi nhan thung rac
    if (hienAlertXoa) {
        AlertDialog(
            onDismissRequest = { hienAlertXoa = false },
            title = {
                Text("Xoa nhat ky?", style = MaterialTheme.typography.titleMedium)
            },
            text = {
                Text(
                    "Ban co chac muon xoa \"${tieuDe}\"? Hanh dong nay khong the hoan tac.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    nhatKyHienTai?.let { nhatKyViewModel.xoaNhatKy(it) }
                    nhatKyViewModel.datLaiNhatKyDangSua()
                    // Xoa xong: quay ve Trang Chu (bo het backstack cua man hinh sua)
                    navController.popBackStack()
                }) {
                    Text("Xoa", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { hienAlertXoa = false }) {
                    Text("Huy")
                }
            }
        )
    }

    // BottomSheet chon cam xuc khi nhan vao sticker
    if (hienBottomSheetCamXuc) {
        ModalBottomSheet(
            onDismissRequest = { hienBottomSheetCamXuc = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.navigationBarsPadding()) {
                Text(
                    text = "Chon cam xuc",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    userScrollEnabled = false,
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(CAM_XUC_SUA) { item ->
                        val dangChon = item.ma == maCamXucChon
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (dangChon) MaterialTheme.colorScheme.primaryContainer
                                    else Color.Transparent
                                )
                                .clickable {
                                    maCamXucChon = item.ma
                                    hienBottomSheetCamXuc = false
                                }
                                .padding(8.dp)
                        ) {
                            Text(text = item.emoji, fontSize = 28.sp)
                            Text(
                                text = item.nhan,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

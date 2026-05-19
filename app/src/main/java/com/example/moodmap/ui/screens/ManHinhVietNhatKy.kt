package com.example.moodmap.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.moodmap.data.local.entity.ThucTheNhatKy
import com.example.moodmap.utils.CAU_NOI_MAC_DINH
import com.example.moodmap.utils.KHO_CAU_NOI
import com.example.moodmap.viewmodel.NhatKyViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

private data class ItemLuaChonMoi(val ma: Int, val emoji: String, val nhan: String)

private val CAM_XUC_MOI = listOf(
    ItemLuaChonMoi(1, "\uD83D\uDE0A", "Vui ve"),
    ItemLuaChonMoi(2, "\uD83E\uDD73", "Phan khich"),
    ItemLuaChonMoi(3, "\uD83D\uDE0C", "Tu hao"),
    ItemLuaChonMoi(4, "\uD83D\uDE14", "Binh yen"),
    ItemLuaChonMoi(5, "\uD83D\uDE10", "Binh thuong"),
    ItemLuaChonMoi(6, "\uD83D\uDE34", "Met moi"),
    ItemLuaChonMoi(7, "\uD83D\uDE30", "Lo lang"),
    ItemLuaChonMoi(8, "\uD83D\uDE22", "Buon"),
    ItemLuaChonMoi(9, "\uD83D\uDE11", "Chan nan"),
    ItemLuaChonMoi(10, "\uD83D\uDE20", "Tuc gian"),
    ItemLuaChonMoi(11, "\uD83E\uDD37", "Khong biet")
)

private val THOI_TIET_MOI = listOf(
    ItemLuaChonMoi(1, "\u2600\uFE0F", "Nang"),
    ItemLuaChonMoi(2, "\u26C5", "Nhieu may"),
    ItemLuaChonMoi(3, "\uD83C\uDF25\uFE0F", "Am u"),
    ItemLuaChonMoi(4, "\uD83C\uDF27\uFE0F", "Mua"),
    ItemLuaChonMoi(5, "\u2744\uFE0F", "Tuyet"),
    ItemLuaChonMoi(6, "\uD83D\uDCA8", "Gio"),
    ItemLuaChonMoi(7, "\u26C8\uFE0F", "Mua lon"),
    ItemLuaChonMoi(8, "\uD83C\uDF21\uFE0F", "Nong")
)

private val SUC_KHOE_MOI = listOf(
    ItemLuaChonMoi(1, "\uD83D\uDCAA", "Sang khoai"),
    ItemLuaChonMoi(2, "\uD83D\uDE42", "Tinh than on"),
    ItemLuaChonMoi(3, "\uD83D\uDE34", "Buon ngu"),
    ItemLuaChonMoi(4, "\uD83D\uDE24", "Cang thang"),
    ItemLuaChonMoi(5, "\uD83D\uDE35", "Kiet suc"),
    ItemLuaChonMoi(6, "\uD83E\uDD12", "Om"),
    ItemLuaChonMoi(7, "\uD83D\uDE0B", "Doi bung"),
    ItemLuaChonMoi(8, "\uD83C\uDF31", "Dang hoi phuc")
)

private fun layGioNow(): String {
    val cal = Calendar.getInstance()
    val h = cal.get(Calendar.HOUR_OF_DAY).toString().padStart(2, '0')
    val m = cal.get(Calendar.MINUTE).toString().padStart(2, '0')
    return "$h:$m"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManHinhVietNhatKy(
    navController: NavController,
    nhatKyViewModel: NhatKyViewModel,
    maNhatKy: Int? = null
) {
    // Chi su dung man hinh nay de TAO MOI (maNhatKy luon null)
    // Viec SUA duoc chuyen sang ManHinhSuaNhatKy
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val noiDungFocus = remember { FocusRequester() }

    // States form
    var tieuDe by remember { mutableStateOf("") }
    var noiDung by remember { mutableStateOf("") }
    var maCamXucChon by remember { mutableIntStateOf(1) }
    var maThoiTietChon by remember { mutableStateOf<Int?>(null) }
    var maSucKhoeChon by remember { mutableStateOf<Int?>(null) }
    var anhDinhKem by remember { mutableStateOf<Uri?>(null) }

    // State dialog va bottom sheet
    var hienBottomSheet by remember { mutableStateOf(true) } // tu dong mo khi vao man hinh
    var hienDialogThanhCong by remember { mutableStateOf(false) }
    var cauNoiThanhCong by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Image picker
    val pickImage = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> anhDinhKem = uri }

    // Emoji va cau noi theo cam xuc dang chon
    val emojiChon = CAM_XUC_MOI.find { it.ma == maCamXucChon }?.emoji ?: "\uD83D\uDE0A"
    val cauNoiPreview = remember(maCamXucChon) {
        KHO_CAU_NOI[maCamXucChon]?.random() ?: CAU_NOI_MAC_DINH
    }

    // Ham xu ly Luu: validate → luu DB → hien Dialog thanh cong
    fun xuLyLuu() {
        if (tieuDe.isBlank()) {
            scope.launch { snackbarHostState.showSnackbar("Tieu de khong duoc de trong!") }
            return
        }
        if (noiDung.isBlank()) {
            scope.launch { snackbarHostState.showSnackbar("Noi dung khong duoc de trong!") }
            return
        }
        // Lay cau noi ngau nhien cho dialog thanh cong
        cauNoiThanhCong = KHO_CAU_NOI[maCamXucChon]?.random() ?: CAU_NOI_MAC_DINH
        val nhatKyLuu = ThucTheNhatKy(
            maNhatKy = 0,
            thoiGianTao = System.currentTimeMillis(),
            tieuDe = tieuDe.trim(),
            noiDung = noiDung.trim(),
            maCamXuc = maCamXucChon,
            maThoiTiet = maThoiTietChon,
            maSucKhoe = maSucKhoeChon,
            duongDanAnh = anhDinhKem?.toString()
        )
        nhatKyViewModel.themNhatKy(nhatKyLuu)
        nhatKyViewModel.capNhatCauNoi(maCamXucChon)
        keyboardController?.hide()
        hienDialogThanhCong = true
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                navigationIcon = {},
                // Tieu de va chu Luu o ben canh
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Nhat ky moi",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Luu",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { xuLyLuu() }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                },
                actions = {
                    // Nut mo BottomSheet chon cam xuc
                    IconButton(onClick = { hienBottomSheet = true }) {
                        Icon(
                            Icons.Rounded.MenuBook,
                            contentDescription = "Chon cam xuc",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    // Nut X dong / huy o goc tren cung ben phai
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Huy",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        // Toolbar nam TREN BAN PHIM nho imePadding
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Nut chon anh dinh kem
                    IconButton(onClick = { pickImage.launch("image/*") }) {
                        Icon(
                            Icons.Rounded.PhotoCamera, contentDescription = "Them anh",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                    // Nut chen gio hien tai vao noi dung
                    IconButton(onClick = { noiDung += " [${layGioNow()}]" }) {
                        Icon(
                            Icons.Rounded.AccessTime, contentDescription = "Chen gio",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                    // Nut mo lai BottomSheet chon cam xuc
                    IconButton(onClick = { hienBottomSheet = true }) {
                        Icon(
                            Icons.Rounded.EmojiEmotions, contentDescription = "Cam xuc",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    // Nut goi ban phim len
                    IconButton(onClick = { noiDungFocus.requestFocus(); keyboardController?.show() }) {
                        Text(text = "\u2328\uFE0F", fontSize = 20.sp)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Emoji cam xuc lon o giua, nhan de mo BottomSheet
            Text(
                text = emojiChon,
                fontSize = 52.sp,
                modifier = Modifier.clickable { hienBottomSheet = true }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // O nhap TIEU DE - khong vien, can deu 2 ben
            TextField(
                value = tieuDe,
                onValueChange = { tieuDe = it },
                placeholder = {
                    Text(
                        "Nhap tieu de...",
                        style = TextStyle(
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.35f),
                            textAlign = TextAlign.Justify
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                textStyle = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Justify
                ),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            // O nhap NOI DUNG - khong vien, can deu 2 ben, mo ban phim
            TextField(
                value = noiDung,
                onValueChange = { noiDung = it },
                placeholder = {
                    Text(
                        "Viet nhat ky o day...",
                        style = TextStyle(
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                            textAlign = TextAlign.Justify
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 220.dp)
                    .padding(horizontal = 16.dp)
                    .focusRequester(noiDungFocus),
                textStyle = TextStyle(
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Justify,
                    lineHeight = 26.sp
                ),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            // ANH DINH KEM hien thi o cuoi cung
            anhDinhKem?.let { uri ->
                Spacer(modifier = Modifier.height(8.dp))
                AsyncImage(
                    model = uri,
                    contentDescription = "Anh dinh kem",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { anhDinhKem = null },
                    contentScale = ContentScale.Crop
                )
                Text(
                    text = "Nhan vao anh de xoa",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
        // DIALOG THANH CONG: hien sau khi luu, tu dong ve Trang Chu sau 2.5 giay hoac tat luon bang nut bam
        if (hienDialogThanhCong) {
            Dialog(onDismissRequest = {
                hienDialogThanhCong = false
                navController.popBackStack()
            }) {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Nut 'x' nho goc phai de nguoi dung close luon neu muon tat ngay
                        IconButton(
                            onClick = {
                                hienDialogThanhCong = false
                                navController.popBackStack()
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Dong ngay",
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }

                        Column(
                            modifier = Modifier.padding(
                                top = 40.dp,
                                bottom = 24.dp,
                                start = 24.dp,
                                end = 24.dp
                            ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(text = emojiChon, fontSize = 72.sp)
                            Text(
                                text = "“$cauNoiThanhCong”",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Da luu nhat ky thanh cong!",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            // Nut bam de bam ve luon khong can cho doi 2.5s
                            Button(
                                onClick = {
                                    hienDialogThanhCong = false
                                    navController.popBackStack()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Tro ve trang chu", color = Color.White)
                            }
                        }
                    }
                }
                // Tu dong quay ve Trang Chu sau 2.5 giay neu khong tu tuong tac
                LaunchedEffect(Unit) {
                    delay(2500)
                    if (hienDialogThanhCong) {
                        hienDialogThanhCong = false
                        navController.popBackStack()
                    }
                }
            }
        }

        // BOTTOM SHEET CHON LUACHON: tu dong mo khi vao man hinh tao moi
        if (hienBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { hienBottomSheet = false },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    // Vung cuon chua 3 section cam xuc, thoi tiet, suc khoe
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 540.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp)
                    ) {
                        // === SECTION 1: CAM XUC ===
                        Text(
                            text = "Hom nay la mot ngay nhu the nao?",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(5),
                            modifier = Modifier.heightIn(max = 200.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            userScrollEnabled = false
                        ) {
                            items(CAM_XUC_MOI) { item ->
                                val dangChon = item.ma == maCamXucChon
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (dangChon) MaterialTheme.colorScheme.primaryContainer
                                            else Color.Transparent
                                        )
                                        .clickable { maCamXucChon = item.ma }
                                        .padding(6.dp)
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

                        Spacer(modifier = Modifier.height(8.dp))

                        // KHUNG CAU NOI TRUYEN DONG LUC theo cam xuc dang chon
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(
                                    alpha = 0.6f
                                )
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = emojiChon, fontSize = 24.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = cauNoiPreview,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // === SECTION 2: THOI TIET ===
                        Text(
                            text = "Hom nay thoi tiet the nao?",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier.heightIn(max = 180.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            userScrollEnabled = false
                        ) {
                            items(THOI_TIET_MOI) { item ->
                                val dangChon = item.ma == maThoiTietChon
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (dangChon) MaterialTheme.colorScheme.primaryContainer
                                            else Color.Transparent
                                        )
                                        .clickable {
                                            maThoiTietChon =
                                                if (maThoiTietChon == item.ma) null else item.ma
                                        }
                                        .padding(6.dp)
                                ) {
                                    Text(text = item.emoji, fontSize = 28.sp)
                                    Text(
                                        text = item.nhan,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // === SECTION 3: SUC KHOE ===
                        Text(
                            text = "Hom nay ban thay trong nguoi the nao?",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier.heightIn(max = 180.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            userScrollEnabled = false
                        ) {
                            items(SUC_KHOE_MOI) { item ->
                                val dangChon = item.ma == maSucKhoeChon
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (dangChon) MaterialTheme.colorScheme.primaryContainer
                                            else Color.Transparent
                                        )
                                        .clickable {
                                            maSucKhoeChon =
                                                if (maSucKhoeChon == item.ma) null else item.ma
                                        }
                                        .padding(6.dp)
                                ) {
                                    Text(text = item.emoji, fontSize = 28.sp)
                                    Text(
                                        text = item.nhan,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // NUT XONG co dinh duoi vung cuon
                    Button(
                        onClick = { hienBottomSheet = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = "Xong",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

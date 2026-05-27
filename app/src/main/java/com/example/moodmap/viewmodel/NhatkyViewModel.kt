package com.example.moodmap.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.moodmap.data.local.entity.ThucTheNhatKy
import com.example.moodmap.data.repository.NhatKyRepository
import com.example.moodmap.utils.CAU_NOI_MAC_DINH
import com.example.moodmap.utils.KHO_CAU_NOI
import com.example.moodmap.utils.layThangNamHienTai
import com.example.moodmap.utils.layTimestampBatDauThang
import com.example.moodmap.utils.layTimestampBatDauNam
import com.example.moodmap.utils.layTimestampKetThucNam
import com.example.moodmap.utils.layTimestampKetThucThang
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

// Data class đại diện cho trạng thái thống kê hiển thị trên màn hình Thống Ke
data class TrangThaiThongKe(
    // Tong so bai nhat ky
    val tongSoBaiViet: Int = 0,
    // Map<maCamXuc, soLanXuatHien> de ve Bar Chart
    val phanBoCamXuc: Map<Int, Int> = emptyMap(),
    // maCamXuc xuat hien nhieu nhat
    val camXucPhoTacNhat: Int? = null,
    // So ngay co cam xuc Vui (maCamXuc = 1)
    val soNgayVui: Int = 0,
    // So ngay co cam xuc Buon (maCamXuc = 2)
    val soNgayBuon: Int = 0,
    // So ngay co cam xuc tich cuc (maCamXuc = 1, 3)
    val soNgayTichCuc: Int = 0,
    // So ngay co cam xuc tieu cuc (maCamXuc = 2, 4, 5, 6)
    val soNgayTieuCuc: Int = 0,
    // Chuoi ngay ghi chep lien tiep
    val chuoiNgayLienTiep: Int = 0,
    // Xu huong cam xuc (tich cuc hon hay tieu cuc hon)
    // 1: Tot hon, -1: Te hon, 0: Khong doi
    val xuHuongCamXuc: Int = 0,
    // Du lieu de ve bieu do duong (Timestamp, MoodScore)
    val duLieuXuHuong: List<Pair<Long, Int>> = emptyList(),
    // Nhan xet thong minh dua tren du lieu
    val nhanXetThongMinh: String = ""
)

enum class PhamViThongKe {
    TUAN, THANG, NAM, TAT_CA
}

// ViewModel quan ly toan bo StateFlow va logic nghiep vu cho ung dung
@OptIn(ExperimentalCoroutinesApi::class)
class NhatKyViewModel(private val repository: NhatKyRepository) : ViewModel() {

    // =============================================
    // STATE: DANH SACH NHAT KY
    // =============================================

    // StateFlow toan bo nhat ky — UI collect de render LazyColumn
    // stateIn chuyen Flow tu Repository thanh StateFlow gan voi vong doi ViewModel
    val tatCaNhatKy: StateFlow<List<ThucTheNhatKy>> = repository.tatCaNhatKy
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // =============================================
    // STATE: THANG DANG XEM TREN MAN HINH LICH
    // =============================================

    // Pair<Int, Int>: (nam, thang 0-11), mac dinh la thang hien tai
    private val _thangDangXem = MutableStateFlow(layThangNamHienTai())
    val thangDangXem: StateFlow<Pair<Int, Int>> = _thangDangXem.asStateFlow()

    // StateFlow nhat ky cua thang dang xem
    // flatMapLatest: moi khi _thangDangXem thay doi, huy query cu, bat dau query moi
    val nhatKyTheoThang: StateFlow<List<ThucTheNhatKy>> = _thangDangXem
        .flatMapLatest { (nam, thang) ->
            // Tinh khoang Timestamp bat dau va ket thuc cua thang dang xem
            val batDau = layTimestampBatDauThang(nam, thang)
            val ketThuc = layTimestampKetThucThang(nam, thang)
            // Tra ve Flow tu Repository de flatMapLatest collect
            repository.layNhatKyTheoThang(batDau, ketThuc)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // =============================================
    // STATE: THONG KE
    // =============================================

    private val _phamViThongKe = MutableStateFlow(PhamViThongKe.TAT_CA)
    val phamViThongKe: StateFlow<PhamViThongKe> = _phamViThongKe.asStateFlow()

    // Thang/Nam dang xem thong ke (mac dinh la hien tai)
    private val _thoiGianThongKe = MutableStateFlow(layThangNamHienTai())
    val thoiGianThongKe: StateFlow<Pair<Int, Int>> = _thoiGianThongKe.asStateFlow()

    fun setPhamViThongKe(phamVi: PhamViThongKe) {
        _phamViThongKe.value = phamVi
    }

    fun setThoiGianThongKe(nam: Int, thang: Int) {
        _thoiGianThongKe.value = Pair(nam, thang)
    }

    // StateFlow thong ke, tu tinh lai moi khi danh sach nhat ky hoac pham vi thay doi
    val thongKe: StateFlow<TrangThaiThongKe> = combine(
        repository.tatCaNhatKy,
        _phamViThongKe,
        _thoiGianThongKe
    ) { danhSach: List<ThucTheNhatKy>, phamVi: PhamViThongKe, thoiGian: Pair<Int, Int> ->
        val (namXem, thangXem) = thoiGian
        val bayGio = System.currentTimeMillis()
        val lich = Calendar.getInstance()
        
        val danhSachLoc = when (phamVi) {
            PhamViThongKe.TUAN -> {
                lich.timeInMillis = bayGio
                lich.set(Calendar.DAY_OF_WEEK, lich.firstDayOfWeek)
                lich.set(Calendar.HOUR_OF_DAY, 0)
                lich.set(Calendar.MINUTE, 0)
                lich.set(Calendar.SECOND, 0)
                lich.set(Calendar.MILLISECOND, 0)
                val batDauTuan = lich.timeInMillis
                danhSach.filter { it.thoiGianTao >= batDauTuan }
            }
            PhamViThongKe.THANG -> {
                val batDauThang = layTimestampBatDauThang(namXem, thangXem)
                val ketThucThang = layTimestampKetThucThang(namXem, thangXem)
                danhSach.filter { it.thoiGianTao in batDauThang..ketThucThang }
            }
            PhamViThongKe.NAM -> {
                val batDauNam = layTimestampBatDauNam(namXem)
                val ketThucNam = layTimestampKetThucNam(namXem)
                danhSach.filter { it.thoiGianTao >= batDauNam && it.thoiGianTao <= ketThucNam }
            }
            PhamViThongKe.TAT_CA -> danhSach
        }

        val maCamXucs = danhSachLoc.map { it.maCamXuc }
        val phanBo = maCamXucs.groupingBy { it }.eachCount()
        val camXucPhoTacNhat = phanBo.maxByOrNull { it.value }?.key
        val idTichCuc = setOf(1, 3)

        // Tinh Streak (luon tinh tren toan bo danh sach de chinh xac)
        val streak = tinhChuoiNgayLienTiep(danhSach)
        
        // Tinh Trend (so sanh tuan nay vs tuan truoc)
        val trend = tinhXuHuong(danhSach)

        // Mapping maCamXuc sang diem so (5: Cao nhat, 1: Thap nhat)
        val diemCamXuc = mapOf(1 to 5, 3 to 4, 2 to 2, 4 to 2, 5 to 1, 6 to 1)
        val duLieuTrend = danhSachLoc
            .sortedBy { it.thoiGianTao }
            .map { it.thoiGianTao to (diemCamXuc[it.maCamXuc] ?: 3) }

        val nhanXet = sinhNhanXetThongMinh(
            tongSo = danhSachLoc.size,
            phanBo = phanBo,
            streak = streak,
            trend = trend
        )

        TrangThaiThongKe(
            tongSoBaiViet = danhSachLoc.size,
            phanBoCamXuc = phanBo,
            camXucPhoTacNhat = camXucPhoTacNhat,
            soNgayVui = phanBo[1] ?: 0,
            soNgayBuon = phanBo[2] ?: 0,
            soNgayTichCuc = maCamXucs.count { it in idTichCuc },
            soNgayTieuCuc = maCamXucs.count { it !in idTichCuc },
            chuoiNgayLienTiep = streak,
            xuHuongCamXuc = trend,
            duLieuXuHuong = duLieuTrend,
            nhanXetThongMinh = nhanXet
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TrangThaiThongKe()
    )

    private fun tinhChuoiNgayLienTiep(danhSach: List<ThucTheNhatKy>): Int {
        if (danhSach.isEmpty()) return 0
        
        val cacNgay = danhSach.map { 
            val cal = Calendar.getInstance()
            cal.timeInMillis = it.thoiGianTao
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }.distinct().sortedDescending()

        var streak = 0
        val homNay = Calendar.getInstance()
        homNay.set(Calendar.HOUR_OF_DAY, 0)
        homNay.set(Calendar.MINUTE, 0)
        homNay.set(Calendar.SECOND, 0)
        homNay.set(Calendar.MILLISECOND, 0)
        
        var ngayKiemTra = homNay.timeInMillis
        
        // Neu trong danh sach khong co hom nay, kiem tra tu hom qua
        if (cacNgay.isEmpty() || cacNgay[0] < ngayKiemTra) {
            ngayKiemTra -= 24 * 60 * 60 * 1000L
        }

        for (ngay in cacNgay) {
            if (ngay == ngayKiemTra) {
                streak++
                ngayKiemTra -= 24 * 60 * 60 * 1000L
            } else if (ngay < ngayKiemTra) {
                break
            }
        }
        return streak
    }

    private fun tinhXuHuong(danhSach: List<ThucTheNhatKy>): Int {
        val lich = Calendar.getInstance()
        val bayGio = System.currentTimeMillis()
        
        // Tuan nay
        lich.timeInMillis = bayGio
        lich.set(Calendar.DAY_OF_WEEK, lich.firstDayOfWeek)
        lich.set(Calendar.HOUR_OF_DAY, 0)
        lich.set(Calendar.MINUTE, 0)
        lich.set(Calendar.SECOND, 0)
        lich.set(Calendar.MILLISECOND, 0)
        val batDauTuanNay = lich.timeInMillis
        
        // Tuan truoc
        val batDauTuanTruoc = batDauTuanNay - 7 * 24 * 60 * 60 * 1000L
        
        val idTichCuc = setOf(1, 3)
        
        val nhatKyTuanNay = danhSach.filter { it.thoiGianTao in batDauTuanNay..bayGio }
        val nhatKyTuanTruoc = danhSach.filter { it.thoiGianTao in batDauTuanTruoc until batDauTuanNay }
        
        if (nhatKyTuanNay.isEmpty() || nhatKyTuanTruoc.isEmpty()) return 0
        
        val tileTichCucTuanNay = nhatKyTuanNay.count { it.maCamXuc in idTichCuc }.toFloat() / nhatKyTuanNay.size
        val tileTichCucTuanTruoc = nhatKyTuanTruoc.count { it.maCamXuc in idTichCuc }.toFloat() / nhatKyTuanTruoc.size
        
        return when {
            tileTichCucTuanNay > tileTichCucTuanTruoc -> 1
            tileTichCucTuanNay < tileTichCucTuanTruoc -> -1
            else -> 0
        }
    }

    private fun sinhNhanXetThongMinh(
        tongSo: Int,
        phanBo: Map<Int, Int>,
        streak: Int,
        trend: Int
    ): String {
        if (tongSo == 0) return "Hãy bắt đầu ghi lại cảm xúc đầu tiên của bạn nhé! \uD83D\uDCDD"

        val sb = StringBuilder()
        
        // Nhan xet ve streak
        if (streak >= 7) {
            sb.append("Tuyệt vời! Bạn đã duy trì thói quen ghi chép suốt $streak ngày qua. ")
        } else if (streak >= 3) {
            sb.append("Bạn đang làm rất tốt với chuỗi $streak ngày ghi chép. ")
        }

        // Nhan xet ve xu huong
        when (trend) {
            1 -> sb.append("Tâm trạng của bạn đang có xu hướng tích cực hơn so với tuần trước. Hãy tiếp tục duy trì năng lượng này nhé! ✨")
            -1 -> sb.append("Dạo này tâm trạng có vẻ hơi đi xuống. Đừng quá khắt khe với bản thân, hãy dành thời gian nghỉ ngơi nhiều hơn. \uD83E\uDDE1")
            else -> {
                if (phanBo[1] ?: 0 > tongSo / 2) {
                    sb.append("Thật vui khi thấy phần lớn thời gian bạn đều cảm thấy hạnh phúc! \uD83D\uDE0A")
                } else if (phanBo[6] ?: 0 > 2) {
                    sb.append("Bạn có vẻ hơi mệt mỏi trong vài ngày qua. Hãy chú ý ngủ đủ giấc và uống đủ nước nhé. \uD83D\uDCA4")
                } else {
                    sb.append("Mọi thứ vẫn đang diễn ra khá ổn định. Chúc bạn một ngày bình yên! \u2615")
                }
            }
        }

        return sb.toString()
    }

    // =============================================
    // STATE: CAU NOI TRUYEN DONG LUC
    // =============================================

    // MutableStateFlow luu cau noi hien tai, mac dinh la cau noi chung
    private val _cauNoiHienTai = MutableStateFlow(CAU_NOI_MAC_DINH)
    val cauNoiHienTai: StateFlow<String> = _cauNoiHienTai.asStateFlow()

    // Cap nhat cau noi dua tren maCamXuc nguoi dung vua chon
    fun capNhatCauNoi(maCamXuc: Int) {
        // Lay danh sach cau noi theo key, neu khong co dung list chua cau mac dinh
        val danhSach = KHO_CAU_NOI[maCamXuc] ?: listOf(CAU_NOI_MAC_DINH)
        // Boc ngau nhien 1 cau tu danh sach
        _cauNoiHienTai.value = danhSach.random()
    }

    // =============================================
    // STATE: NHAT KY DANG DUOC CHINH SUA
    // =============================================

    // Luu ban ghi nhat ky dang mo de man hinh Viet Nhat Ky hien thi
    private val _nhatKyDangSua = MutableStateFlow<ThucTheNhatKy?>(null)
    val nhatKyDangSua: StateFlow<ThucTheNhatKy?> = _nhatKyDangSua.asStateFlow()

    // Tai nhat ky theo ma de hien thi tren man hinh Sua
    fun taiNhatKyDeSua(maNhatKy: Int) {
        viewModelScope.launch {
            repository.layNhatKyTheoMa(maNhatKy).collect { nhatKy ->
                _nhatKyDangSua.value = nhatKy
            }
        }
    }

    // Dat lai trang thai khi dong man hinh Viet/Sua
    fun datLaiNhatKyDangSua() {
        _nhatKyDangSua.value = null
    }

    // =============================================
    // THAO TAC DIEU HUONG LICH
    // =============================================

    // Chuyen sang thang truoc tren man hinh Lich
    fun chuyenThangTruoc() {
        val (nam, thang) = _thangDangXem.value
        // Neu dang o thang 0 (Thang 1), quay ve thang 11 (Thang 12) cua nam truoc
        if (thang == 0) {
            _thangDangXem.value = Pair(nam - 1, 11)
        } else {
            _thangDangXem.value = Pair(nam, thang - 1)
        }
    }

    // Chuyen sang thang tiep theo tren man hinh Lich
    fun chuyenThangSau() {
        val (nam, thang) = _thangDangXem.value
        // Neu dang o thang 11 (Thang 12), tien sang thang 0 (Thang 1) cua nam sau
        if (thang == 11) {
            _thangDangXem.value = Pair(nam + 1, 0)
        } else {
            _thangDangXem.value = Pair(nam, thang + 1)
        }
    }

    // =============================================
    // CAC THAO TAC CRUD
    // =============================================

    // Them moi 1 nhat ky, chay tren viewModelScope de khong block Main thread
    fun themNhatKy(nhatKy: ThucTheNhatKy) {
        viewModelScope.launch {
            repository.themNhatKy(nhatKy)
        }
    }

    // Cap nhat noi dung 1 nhat ky da ton tai
    fun suaNhatKy(nhatKy: ThucTheNhatKy) {
        viewModelScope.launch {
            repository.suaNhatKy(nhatKy)
        }
    }

    // Xoa 1 nhat ky khoi database
    fun xoaNhatKy(nhatKy: ThucTheNhatKy) {
        viewModelScope.launch {
            repository.xoaNhatKy(nhatKy)
        }
    }

    // =============================================
    // FACTORY
    // =============================================

    // ViewModelProvider.Factory cho phep truyen Repository vao constructor ViewModel
    companion object {
        fun taoFactory(repository: NhatKyRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                // Ham create duoc goi boi ViewModelProvider de sinh instance
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return NhatKyViewModel(repository) as T
                }
            }
        }
    }
}

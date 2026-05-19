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
import com.example.moodmap.utils.layTimestampKetThucThang
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Data class đại diện cho trạng thái thống kê hiển thị trên màn hình Thống Ke
data class TrangThaiThongKe(
    // Tong so bai nhat ky
    val tongSoBaiViet: Int = 0,
    // Map<maCamXuc, soLanXuatHien> de ve Bar Chart
    val phanBoCamXuc: Map<Int, Int> = emptyMap(),
    // maCamXuc xuat hien nhieu nhat
    val camXucPhoTacNhat: Int? = null,
    // So ngay co cam xuc tich cuc (maCamXuc = 1, 3)
    val soNgayTichCuc: Int = 0,
    // So ngay co cam xuc tieu cuc (maCamXuc = 2, 4, 5, 6)
    val soNgayTieuCuc: Int = 0
)

// ViewModel quan ly toan bo StateFlow va logic nghiep vu cho ung dung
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

    // StateFlow thong ke, tu tinh lai moi khi danh sach maCamXuc thay doi
    val thongKe: StateFlow<TrangThaiThongKe> = repository.danhSachMaCamXuc
        .map { danhSach ->
            // Dem tan suat xuat hien moi maCamXuc bang groupingBy
            val phanBo = danhSach.groupingBy { it }.eachCount()
            // Tim maCamXuc xuat hien nhieu nhat
            val camXucPhoTacNhat = phanBo.maxByOrNull { it.value }?.key
            // ID cam xuc tich cuc theo thiet ke: Vui (1), Binh thuong (3)
            val idTichCuc = setOf(1, 3)
            TrangThaiThongKe(
                tongSoBaiViet = danhSach.size,
                phanBoCamXuc = phanBo,
                camXucPhoTacNhat = camXucPhoTacNhat,
                soNgayTichCuc = danhSach.count { it in idTichCuc },
                soNgayTieuCuc = danhSach.count { it !in idTichCuc }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TrangThaiThongKe()
        )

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

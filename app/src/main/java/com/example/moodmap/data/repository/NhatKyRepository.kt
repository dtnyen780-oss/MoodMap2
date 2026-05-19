package com.example.moodmap.data.repository

import com.example.moodmap.data.local.dao.NhatKyDao
import com.example.moodmap.data.local.entity.ThucTheNhatKy
import kotlinx.coroutines.flow.Flow

// Repository là tầng trung gian giữa ViewModel và nguồn dữ liệu (DAO/API)
// ViewModel không tương tác trực tiếp với DAO — chỉ gọi qua Repository
class NhatKyRepository(private val nhatKyDao: NhatKyDao) {

    // =============================================
    // CÁC HÀM TRUY VẤN (READ) — trả về Flow để UI tự cập nhật
    // =============================================

    // Lấy toàn bộ danh sách nhật ký, sắp xếp mới nhất lên đầu
    val tatCaNhatKy: Flow<List<ThucTheNhatKy>> = nhatKyDao.layTatCaNhatKy()

    // Lấy 1 nhật ký theo mã định danh
    fun layNhatKyTheoMa(maNhatKy: Int): Flow<ThucTheNhatKy?> {
        return nhatKyDao.layNhatKyTheoMa(maNhatKy)
    }

    // Lấy danh sách nhật ký trong khoảng thời gian của 1 tháng
    fun layNhatKyTheoThang(thoiGianBatDau: Long, thoiGianKetThuc: Long): Flow<List<ThucTheNhatKy>> {
        return nhatKyDao.layNhatKyTheoThang(thoiGianBatDau, thoiGianKetThuc)
    }

    // Lấy tổng số bản ghi nhật ký
    val tongSoNhatKy: Flow<Int> = nhatKyDao.demTongSoNhatKy()

    // Lấy danh sách maCamXuc để tính thống kê
    val danhSachMaCamXuc: Flow<List<Int>> = nhatKyDao.layDanhSachMaCamXuc()

    // =============================================
    // CÁC HÀM THAO TÁC (WRITE) — suspend vì chạy trên Coroutine
    // =============================================

    // Thêm mới 1 nhật ký vào database
    suspend fun themNhatKy(nhatKy: ThucTheNhatKy) {
        nhatKyDao.themNhatKy(nhatKy)
    }

    // Cập nhật nội dung 1 nhật ký đã tồn tại
    suspend fun suaNhatKy(nhatKy: ThucTheNhatKy) {
        nhatKyDao.suaNhatKy(nhatKy)
    }

    // Xóa 1 nhật ký khỏi database
    suspend fun xoaNhatKy(nhatKy: ThucTheNhatKy) {
        nhatKyDao.xoaNhatKy(nhatKy)
    }
}

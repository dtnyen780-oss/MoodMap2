package com.example.moodmap.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.moodmap.data.local.entity.ThucTheNhatKy
import kotlinx.coroutines.flow.Flow

// Annotation khai báo interface này là DAO (Data Access Object) của Room
@Dao
interface NhatKyDao {

    // =============================================
    // THAO TÁC VỚI BẢNG NHẬT KÝ
    // =============================================

    // Truy vấn toàn bộ nhật ký, sắp xếp giảm dần theo thời gian tạo (mới nhất lên đầu)
    // Trả về Flow để UI tự động cập nhật khi dữ liệu thay đổi (Observable pattern)
    @Query("SELECT * FROM bang_nhat_ky ORDER BY thoiGianTao DESC")
    fun layTatCaNhatKy(): Flow<List<ThucTheNhatKy>>

    // Truy vấn 1 bản ghi nhật ký theo mã định danh duy nhất
    // Trả về Flow<ThucTheNhatKy?> — nullable vì bản ghi có thể không tồn tại
    @Query("SELECT * FROM bang_nhat_ky WHERE maNhatKy = :maNhatKy")
    fun layNhatKyTheoMa(maNhatKy: Int): Flow<ThucTheNhatKy?>

    // Truy vấn tất cả nhật ký trong một tháng cụ thể dựa trên khoảng Timestamp
    // thoiGianBatDau và thoiGianKetThuc là Long (mili-giây) tính từ đầu đến cuối tháng
    @Query("SELECT * FROM bang_nhat_ky WHERE thoiGianTao BETWEEN :thoiGianBatDau AND :thoiGianKetThuc ORDER BY thoiGianTao ASC")
    fun layNhatKyTheoThang(thoiGianBatDau: Long, thoiGianKetThuc: Long): Flow<List<ThucTheNhatKy>>

    // Thêm mới 1 bản ghi nhật ký vào database
    // OnConflictStrategy.REPLACE: nếu maNhatKy trùng thì ghi đè (dùng cho chức năng sửa)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun themNhatKy(nhatKy: ThucTheNhatKy)

    // Cập nhật bản ghi nhật ký đã tồn tại (Room tự nhận biết qua @PrimaryKey)
    @Update
    suspend fun suaNhatKy(nhatKy: ThucTheNhatKy)

    // Xóa bản ghi nhật ký khỏi database
    @Delete
    suspend fun xoaNhatKy(nhatKy: ThucTheNhatKy)

    // Đếm tổng số bản ghi trong bảng nhật ký
    @Query("SELECT COUNT(*) FROM bang_nhat_ky")
    fun demTongSoNhatKy(): Flow<Int>

    // Truy vấn danh sách tất cả maCamXuc để ViewModel tính toán thống kê
    @Query("SELECT maCamXuc FROM bang_nhat_ky")
    fun layDanhSachMaCamXuc(): Flow<List<Int>>
}

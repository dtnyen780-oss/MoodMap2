package com.example.moodmap.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// Annotation khai báo đây là bảng trong Room Database, tên bảng là "bang_nhat_ky"
@Entity(tableName = "bang_nhat_ky")
data class ThucTheNhatKy(

    // Khóa chính, tự động tăng (autoGenerate = true), giá trị mặc định 0 để Room tự gán
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "maNhatKy")
    val maNhatKy: Int = 0,

    // Thời gian tạo bản ghi, lưu dưới dạng mili-giây (Timestamp kiểu Long)
    @ColumnInfo(name = "thoiGianTao")
    val thoiGianTao: Long = System.currentTimeMillis(),

    // Tiêu đề bài nhật ký, không được phép null
    @ColumnInfo(name = "tieuDe")
    val tieuDe: String,

    // Nội dung chính bài nhật ký, không được phép null
    @ColumnInfo(name = "noiDung")
    val noiDung: String,

    // ID cảm xúc bắt buộc (1=Vui, 2=Buồn, v.v.), map với drawable khi render
    @ColumnInfo(name = "maCamXuc")
    val maCamXuc: Int,

    // ID thời tiết, nullable vì người dùng có thể không chọn
    @ColumnInfo(name = "maThoiTiet")
    val maThoiTiet: Int? = null,

    // ID sức khỏe, nullable vì người dùng có thể không chọn
    @ColumnInfo(name = "maSucKhoe")
    val maSucKhoe: Int? = null,

    // Đường dẫn URI ảnh đính kèm trong Local Storage, nullable
    @ColumnInfo(name = "duongDanAnh")
    val duongDanAnh: String? = null
)

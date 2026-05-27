package com.example.moodmap.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Chuyển đổi Timestamp (Long, mili-giây) thành chuỗi hiển thị dạng "dd/MM/yyyy"
fun dinhDangNgay(timestamp: Long): String {
    val dinh = SimpleDateFormat("dd/MM/yyyy", Locale("vi", "VN"))
    return dinh.format(Date(timestamp))
}

// Chuyển đổi Timestamp thành chuỗi hiển thị đầy đủ ngày giờ "HH:mm - dd/MM/yyyy"
fun dinhDangNgayGio(timestamp: Long): String {
    val dinh = SimpleDateFormat("HH:mm - dd/MM/yyyy", Locale("vi", "VN"))
    return dinh.format(Date(timestamp))
}

// Chuyển đổi Timestamp thành chuỗi tên tháng và năm "Tháng MM/yyyy" dùng cho màn hình Lịch
fun dinhDangThangNam(timestamp: Long): String {
    val dinh = SimpleDateFormat("MM/yyyy", Locale("vi", "VN"))
    return "Tháng ${dinh.format(Date(timestamp))}"
}

// Lấy ngày trong tháng (số nguyên 1-31) từ Timestamp, dùng để render lịch
fun layNgayTrongThang(timestamp: Long): Int {
    val lichViet = Calendar.getInstance(Locale("vi", "VN"))
    lichViet.timeInMillis = timestamp
    return lichViet.get(Calendar.DAY_OF_MONTH)
}

// Tính Timestamp bắt đầu (00:00:00.000) của ngày đầu tiên trong tháng
// Tham số: nam (Int năm đầy đủ, VD: 2025), thang (Int 0-11 theo Calendar)
fun layTimestampBatDauThang(nam: Int, thang: Int): Long {
    val lich = Calendar.getInstance()
    lich.set(nam, thang, 1, 0, 0, 0)
    lich.set(Calendar.MILLISECOND, 0)
    return lich.timeInMillis
}

// Tính Timestamp kết thúc (23:59:59.999) của ngày cuối cùng trong tháng
fun layTimestampKetThucThang(nam: Int, thang: Int): Long {
    val lich = Calendar.getInstance()
    // getActualMaximum trả về số ngày thực tế trong tháng (28, 29, 30 hoặc 31)
    lich.set(nam, thang, lich.getActualMaximum(Calendar.DAY_OF_MONTH), 23, 59, 59)
    lich.set(Calendar.MILLISECOND, 999)
    return lich.timeInMillis
}

// Lấy năm và tháng hiện tại dưới dạng Pair<Int, Int> (năm, tháng 0-11)
fun layThangNamHienTai(): Pair<Int, Int> {
    val lich = Calendar.getInstance()
    return Pair(lich.get(Calendar.YEAR), lich.get(Calendar.MONTH))
}

// Tính Timestamp bắt đầu (00:00:00.000) của ngày đầu tiên trong năm
fun layTimestampBatDauNam(nam: Int): Long {
    val lich = Calendar.getInstance()
    lich.set(nam, Calendar.JANUARY, 1, 0, 0, 0)
    lich.set(Calendar.MILLISECOND, 0)
    return lich.timeInMillis
}

// Tính Timestamp kết thúc (23:59:59.999) của ngày cuối cùng trong năm
fun layTimestampKetThucNam(nam: Int): Long {
    val lich = Calendar.getInstance()
    lich.set(nam, Calendar.DECEMBER, 31, 23, 59, 59)
    lich.set(Calendar.MILLISECOND, 999)
    return lich.timeInMillis
}

package com.example.moodmap.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.moodmap.data.local.dao.NhatKyDao
import com.example.moodmap.data.local.entity.ThucTheNhatKy

// Annotation khai báo đây là Room Database
// entities: danh sách tất cả các bảng thuộc database này
// version: phiên bản schema, tăng lên khi thay đổi cấu trúc bảng
// exportSchema: false để không xuất file schema JSON trong môi trường học tập
@Database(
    entities = [ThucTheNhatKy::class],
    version = 1,
    exportSchema = false
)
abstract class NhatKyDatabase : RoomDatabase() {

    // Hàm abstract để Room tự sinh implementation truy cập NhatKyDao
    abstract fun nhatKyDao(): NhatKyDao

    // Companion object chứa Singleton instance — đảm bảo chỉ có 1 kết nối database duy nhất
    companion object {

        // @Volatile đảm bảo mọi thread đọc giá trị mới nhất từ RAM, không dùng cache CPU
        @Volatile
        private var INSTANCE: NhatKyDatabase? = null

        // Hàm lấy instance database theo pattern Singleton thread-safe
        // context: Application Context để tránh memory leak
        fun layInstance(context: Context): NhatKyDatabase {
            // synchronized đảm bảo chỉ 1 thread được khởi tạo database tại một thời điểm
            return INSTANCE ?: synchronized(this) {
                // Tạo instance Room Database mới nếu chưa tồn tại
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NhatKyDatabase::class.java,
                    // Tên file database lưu trên thiết bị
                    "nhat_ky_tam_trang.db"
                )
                    // fallbackToDestructiveMigration: xóa và tạo lại database khi tăng version
                    // Chỉ dùng trong giai đoạn phát triển, không dùng khi release
                    .fallbackToDestructiveMigration()
                    .build()
                // Gán vào INSTANCE để các lần gọi sau dùng lại
                INSTANCE = instance
                instance
            }
        }
    }
}

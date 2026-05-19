package com.example.moodmap

import android.app.Application
import com.example.moodmap.data.local.QuanLyPhienLamViec
import com.example.moodmap.data.local.database.NhatKyDatabase
import com.example.moodmap.data.repository.NhatKyRepository

// Application class la diem khoi dau toan cuc cua ung dung
// Chua cac singleton duoc chia se giua toan bo ung dung
class MoodMapApplication : Application() {

    // Singleton Room Database, khoi tao lazy khi lan dau truy cap
    val database by lazy { NhatKyDatabase.layInstance(this) }

    // Singleton Repository, nhan DAO tu database
    val repository by lazy { NhatKyRepository(database.nhatKyDao()) }

    // Singleton DataStore session manager
    val quanLyPhien by lazy { QuanLyPhienLamViec(this) }
}

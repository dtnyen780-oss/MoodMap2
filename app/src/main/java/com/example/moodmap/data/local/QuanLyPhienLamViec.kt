package com.example.moodmap.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension property tao DataStore instance duy nhat gan voi Context
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "phien_lam_viec"
)

// Lop quan ly phien lam viec qua DataStore Preferences
class QuanLyPhienLamViec(private val context: Context) {

    companion object {
        // Key luu ten nguoi dung trong DataStore
        private val KHOA_TEN_NGUOI_DUNG = stringPreferencesKey("ten_nguoi_dung")
        // Key luu trang thai da thiet lap phien (true = da dang nhap lan dau)
        private val KHOA_DA_THIET_LAP = booleanPreferencesKey("da_thiet_lap")
    }

    // Flow phat ra ten nguoi dung, mac dinh chuoi rong
    val tenNguoiDung: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[KHOA_TEN_NGUOI_DUNG] ?: ""
        }

    // Flow phat ra trang thai da thiet lap phien
    // true -> tu dong bypass man hinh dang nhap
    val daThietLapPhien: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[KHOA_DA_THIET_LAP] ?: false
        }

    // Luu phien lam viec sau khi nguoi dung hoan tat thiet lap lan dau
    suspend fun luuPhienLamViec(tenNguoiDung: String) {
        context.dataStore.edit { preferences ->
            preferences[KHOA_TEN_NGUOI_DUNG] = tenNguoiDung
            preferences[KHOA_DA_THIET_LAP] = true
        }
    }

    // Xoa toan bo du lieu phien (dang xuat)
    suspend fun xoaPhienLamViec() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}

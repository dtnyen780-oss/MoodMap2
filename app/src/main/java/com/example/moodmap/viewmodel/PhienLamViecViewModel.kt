package com.example.moodmap.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.moodmap.data.local.QuanLyPhienLamViec
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ViewModel quan ly trang thai phien lam viec va DataStore
class PhienLamViecViewModel(
    private val quanLyPhien: QuanLyPhienLamViec
) : ViewModel() {

    // StateFlow trang thai phien: null=dang tai, true=co phien, false=chua co phien
    val daThietLapPhien: StateFlow<Boolean?> = quanLyPhien.daThietLapPhien
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            // null la gia tri khoi tao trong khi DataStore dang doc
            initialValue = null
        )

    // StateFlow ten nguoi dung hien tai
    val tenNguoiDung: StateFlow<String> = quanLyPhien.tenNguoiDung
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ""
        )

    // Luu phien lam viec va ten nguoi dung vao DataStore
    fun thietLapPhienLamViec(tenNguoiDung: String) {
        viewModelScope.launch {
            quanLyPhien.luuPhienLamViec(tenNguoiDung)
        }
    }

    // Xoa phien lam viec (su dung cho chuc nang dang xuat sau nay)
    fun dangXuat() {
        viewModelScope.launch {
            quanLyPhien.xoaPhienLamViec()
        }
    }

    companion object {
        fun taoFactory(quanLyPhien: QuanLyPhienLamViec): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PhienLamViecViewModel(quanLyPhien) as T
                }
            }
        }
    }
}

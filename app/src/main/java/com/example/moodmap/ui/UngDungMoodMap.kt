package com.example.moodmap.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.moodmap.ui.screens.ManHinhDangNhap
import com.example.moodmap.ui.screens.ManHinhDanhSach
import com.example.moodmap.ui.screens.ManHinhLich
import com.example.moodmap.ui.screens.ManHinhSuaNhatKy
import com.example.moodmap.ui.screens.ManHinhThongKe
import com.example.moodmap.ui.screens.ManHinhTrangChu
import com.example.moodmap.ui.screens.ManHinhVietNhatKy
import com.example.moodmap.viewmodel.NhatKyViewModel
import com.example.moodmap.viewmodel.PhienLamViecViewModel

// Object chua cac hang so dinh nghia duong dan (route) trong Navigation
object DuongDan {
    const val DANG_NHAP = "dang_nhap"
    const val TRANG_CHU = "trang_chu"
    const val VIET_NHAT_KY = "viet_nhat_ky?maNhatKy={maNhatKy}"
    const val LICH = "lich"
    const val THONG_KE = "thong_ke"
    const val TIM_KIEM = "tim_kiem"
    const val DANH_SACH = "danh_sach?maCamXuc={maCamXuc}"
    // Route sua nhat ky: maNhatKy la tham so bat buoc (khong tuy chon)
    const val SUA_NHAT_KY = "sua_nhat_ky/{maNhatKy}"
}

// Composable goc cua ung dung, quan ly NavHost va kiem tra trang thai phien
@Composable
fun UngDungMoodMap(
    phienViewModel: PhienLamViecViewModel,
    nhatKyViewModel: NhatKyViewModel
) {
    // Collect trang thai phien tu ViewModel
    val daThietLapPhien by phienViewModel.daThietLapPhien.collectAsState()

    // Hien thi CircularProgressIndicator trong khi DataStore dang tai (gia tri null)
    if (daThietLapPhien == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    // Xac dinh diem bat dau dua tren trang thai phien da tai xong
    val diemBatDau = if (daThietLapPhien == true) DuongDan.TRANG_CHU else DuongDan.DANG_NHAP

    val navController = rememberNavController()

    // NavHost dinh nghia toan bo do thi dieu huong cua ung dung
    NavHost(
        navController = navController,
        startDestination = diemBatDau
    ) {
        // Man hinh Dang Nhap (chi hien neu chua co phien)
        composable(route = DuongDan.DANG_NHAP) {
            ManHinhDangNhap(
                onDangNhapThanhCong = {
                    // Chuyen sang TrangChu va xoa DangNhap khoi Backstack
                    navController.navigate(DuongDan.TRANG_CHU) {
                        popUpTo(DuongDan.DANG_NHAP) { inclusive = true }
                    }
                },
                phienViewModel = phienViewModel
            )
        }

        // Man hinh Trang Chu
        composable(route = DuongDan.TRANG_CHU) {
            ManHinhTrangChu(
                navController = navController,
                nhatKyViewModel = nhatKyViewModel,
                // Truyen phienViewModel de hien thi ten nguoi dung tren TopAppBar
                phienViewModel = phienViewModel
            )
        }

        // Man hinh Viet Nhat Ky — nhan tham so maNhatKy (nullable Int)
        composable(
            route = DuongDan.VIET_NHAT_KY,
            arguments = listOf(
                navArgument("maNhatKy") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            // Chuyen -1 thanh null de bieu thi che do tao moi
            val maNhatKy = backStackEntry.arguments?.getInt("maNhatKy")
                ?.takeIf { it != -1 }
            ManHinhVietNhatKy(
                navController = navController,
                nhatKyViewModel = nhatKyViewModel,
                maNhatKy = maNhatKy
            )
        }

        // Man hinh Lich
        composable(route = DuongDan.LICH) {
            ManHinhLich(
                navController = navController,
                nhatKyViewModel = nhatKyViewModel
            )
        }

        // Man hinh Thong Ke
        composable(route = DuongDan.THONG_KE) {
            ManHinhThongKe(
                navController = navController,
                nhatKyViewModel = nhatKyViewModel
            )
        }

        // Man hinh Danh Sach - ho tro loc theo cam xuc
        composable(
            route = DuongDan.DANH_SACH,
            arguments = listOf(
                navArgument("maCamXuc") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val maCamXuc = backStackEntry.arguments?.getInt("maCamXuc")?.takeIf { it != -1 }
            ManHinhDanhSach(
                navController = navController,
                nhatKyViewModel = nhatKyViewModel,
                maCamXucMacDinh = maCamXuc
            )
        }

        // Man hinh Sua Nhat Ky: maNhatKy la tham so bat buoc
        composable(
            route = DuongDan.SUA_NHAT_KY,
            arguments = listOf(
                navArgument("maNhatKy") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val maNhatKy = backStackEntry.arguments!!.getInt("maNhatKy")
            ManHinhSuaNhatKy(
                navController = navController,
                nhatKyViewModel = nhatKyViewModel,
                maNhatKy = maNhatKy
            )
        }
    }
}

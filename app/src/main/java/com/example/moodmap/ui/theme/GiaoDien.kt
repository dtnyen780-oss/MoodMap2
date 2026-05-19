package com.example.moodmap.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Định nghĩa bảng màu cho Light Theme
private val BangMauSang = lightColorScheme(
    background = MauNenChinh_Sang,
    surface = MauTheBaoCao_Sang,
    primary = MauNhanChinh_Sang,
    secondary = MauNhanPhu_Sang,
    onBackground = MauChuChinh_Sang,
    onSurface = MauChuChinh_Sang,
    onPrimary = MauChuTrenNhanChinh_Sang,
    onSecondary = MauChuTrenNhanPhu_Sang,
    primaryContainer = MauContainerNhanChinh_Sang,
    secondaryContainer = MauContainerNhanPhu_Sang,
    onPrimaryContainer = MauChuChinh_Sang,
    onSecondaryContainer = MauChuChinh_Sang
)

// Định nghĩa bảng màu cho Dark Theme
private val BangMauToi = darkColorScheme(
    background = MauNenChinh_Toi,
    surface = MauTheBaoCao_Toi,
    primary = MauNhanChinh_Toi,
    secondary = MauNhanPhu_Toi,
    onBackground = MauChuChinh_Toi,
    onSurface = MauChuChinh_Toi,
    onPrimary = MauChuTrenNhanChinh_Toi,
    onSecondary = MauChuTrenNhanPhu_Toi,
    primaryContainer = MauContainerNhanChinh_Toi,
    secondaryContainer = MauContainerNhanPhu_Toi,
    onPrimaryContainer = MauChuChinh_Toi,
    onSecondaryContainer = MauChuChinh_Toi
)

// Composable function áp dụng MaterialTheme cho toàn bộ ứng dụng
@Composable
fun GiaoDienMoodMap(
    // Tham số nhận trạng thái dark/light từ hệ thống
    cheDoDen: Boolean = isSystemInDarkTheme(),
    // Nội dung UI bên trong theme
    content: @Composable () -> Unit
) {
    // Chọn bảng màu tương ứng với chế độ hệ thống
    val bangMau = if (cheDoDen) BangMauToi else BangMauSang

    // Lấy tham chiếu View hiện tại để cấu hình màu status bar
    val view = LocalView.current

    // SideEffect cap nhat mau ca status bar va navigation bar theo theme
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val insetsController = WindowCompat.getInsetsController(window, view)

            // Dat mau status bar (thanh tren) khop voi mau nen chinh
            window.statusBarColor = bangMau.background.toArgb()
            // Dat mau navigation bar (thanh duoi co nut Back/Home/Recent) khop voi mau nen
            window.navigationBarColor = bangMau.background.toArgb()

            // Cau hinh mau icon status bar: toi neu light mode, sang neu dark mode
            insetsController.isAppearanceLightStatusBars = !cheDoDen
            // Cau hinh mau icon navigation bar: toi neu light mode, sang neu dark mode
            insetsController.isAppearanceLightNavigationBars = !cheDoDen
        }
    }

    // Khởi tạo MaterialTheme với bảng màu và typography đã định nghĩa
    MaterialTheme(
        colorScheme = bangMau,
        typography = KieuChuMoodMap,
        content = content
    )
}

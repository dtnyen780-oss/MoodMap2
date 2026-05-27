package com.example.moodmap.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.moodmap.ui.DuongDan

// BottomBar tuy chinh: [Home] [Calendar] [+ FAB] [Search] [Stats]
// onTaoMoi: callback khi nhan FAB tao nhat ky moi
@Composable
fun ThanhDieuHuong(
    navController: NavController,
    onTaoMoi: () -> Unit
) {
    // Lay route hien tai de highlight icon dang active
    val routeHienTai by navController.currentBackStackEntryAsState()
    val duongDanHienTai = routeHienTai?.destination?.route

    // Doc mau tu MaterialTheme o cap do Composable truoc khi dung trong ham thuong
    val mauPrimary = MaterialTheme.colorScheme.primary
    val mauInactive = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
    val mauBackground = MaterialTheme.colorScheme.background

    // Ham dieu huong an toan: tranh push nhieu ban copy vao Backstack
    fun dieuHuong(route: String) {
        if (duongDanHienTai != route) {
            navController.navigate(route) {
                popUpTo(DuongDan.TRANG_CHU) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    // Ham tra ve mau icon dua tren trang thai active
    fun mauIcon(route: String) = if (duongDanHienTai == route) mauPrimary else mauInactive

    // Surface tao nen va bong do cho thanh dieu huong
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 12.dp,
        color = mauBackground
    ) {
        // Row chinh: 3 phan -- [nhom trai] [FAB giua] [nhom phai]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Nhom trai: Home + Calendar (moi icon chiem 1 phan bang nhau)
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon Home - dieu huong ve Trang Chu
                IconButton(onClick = { dieuHuong(DuongDan.TRANG_CHU) }) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = "Trang chu",
                        modifier = Modifier.size(30.dp),
                        tint = mauIcon(DuongDan.TRANG_CHU)
                    )
                }
                // Icon Lich - dieu huong sang Man Hinh Lich
                IconButton(onClick = { dieuHuong(DuongDan.LICH) }) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = "Lich",
                        modifier = Modifier.size(26.dp),
                        tint = mauIcon(DuongDan.LICH)
                    )
                }
            }

            // FAB (+) dat chinh giua bang padding can doi
            FloatingActionButton(
                onClick = onTaoMoi,
                modifier = Modifier.padding(horizontal = 8.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Tao nhat ky moi",
                    modifier = Modifier.size(28.dp)
                )
            }

            // Nhom phai: Search + Stats
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon Tim Kiem - dieu huong truc tiep sang ManHinhDanhSach
                IconButton(onClick = { dieuHuong("danh_sach") }) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Tim kiem",
                        modifier = Modifier.size(26.dp),
                        tint = if (duongDanHienTai?.startsWith("danh_sach") == true) mauPrimary else mauInactive
                    )
                }
                // Icon Thong Ke - dieu huong sang Man Hinh Thong Ke
                IconButton(onClick = { dieuHuong(DuongDan.THONG_KE) }) {
                    Icon(
                        imageVector = Icons.Rounded.BarChart,
                        contentDescription = "Thong ke",
                        modifier = Modifier.size(26.dp),
                        tint = mauIcon(DuongDan.THONG_KE)
                    )
                }
            }
        }
    }
}

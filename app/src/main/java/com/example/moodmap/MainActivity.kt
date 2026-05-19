package com.example.moodmap

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.moodmap.ui.UngDungMoodMap
import com.example.moodmap.ui.theme.GiaoDienMoodMap
import com.example.moodmap.viewmodel.NhatKyViewModel
import com.example.moodmap.viewmodel.PhienLamViecViewModel

// Entry point duy nhat cua ung dung Android
class MainActivity : ComponentActivity() {

    // Callback vong doi: Activity duoc tao lan dau hoac sau khi bi huy
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("VongDoi_MainActivity", "onCreate: Activity duoc khoi tao")

        // Lay tham chieu MoodMapApplication chua cac singleton
        val ungDung = application as MoodMapApplication

        // Khoi tao NhatKyViewModel voi Factory nhan Repository tu Application
        val nhatKyViewModel: NhatKyViewModel by viewModels {
            NhatKyViewModel.taoFactory(ungDung.repository)
        }

        // Khoi tao PhienLamViecViewModel voi Factory nhan QuanLyPhienLamViec
        val phienViewModel: PhienLamViecViewModel by viewModels {
            PhienLamViecViewModel.taoFactory(ungDung.quanLyPhien)
        }

        enableEdgeToEdge()

        setContent {
            GiaoDienMoodMap {
                // UngDungMoodMap la composable goc quan ly NavHost
                UngDungMoodMap(
                    phienViewModel = phienViewModel,
                    nhatKyViewModel = nhatKyViewModel
                )
            }
        }
    }

    // Callback vong doi: Activity hien thi len man hinh
    override fun onStart() {
        super.onStart()
        Log.d("VongDoi_MainActivity", "onStart: Activity bat dau hien thi")
    }

    // Callback vong doi: Activity nhan focus va tuong tac nguoi dung
    override fun onResume() {
        super.onResume()
        Log.d("VongDoi_MainActivity", "onResume: Activity dang chay foreground")
    }

    // Callback vong doi: Activity mat focus
    override fun onPause() {
        super.onPause()
        Log.d("VongDoi_MainActivity", "onPause: Activity mat focus")
    }
}

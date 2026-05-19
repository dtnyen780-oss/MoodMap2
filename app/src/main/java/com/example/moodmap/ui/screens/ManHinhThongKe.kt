package com.example.moodmap.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.moodmap.viewmodel.NhatKyViewModel

// Man hinh Thong Ke — placeholder, se xay dung day du o Buoc 8
@Composable
fun ManHinhThongKe(
    navController: NavController,
    nhatKyViewModel: NhatKyViewModel
) {
    Scaffold { innerPadding ->
        // innerPadding duoc ap dung de Scaffold tinh dung khoang cach voi system bars
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Man Hinh Thong Ke — Buoc 8",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

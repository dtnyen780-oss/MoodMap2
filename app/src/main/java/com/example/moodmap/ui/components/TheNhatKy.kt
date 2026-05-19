package com.example.moodmap.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moodmap.data.local.entity.ThucTheNhatKy
import com.example.moodmap.utils.dinhDangNgay

// Map maCamXuc sang emoji hien thi trong Card
private val BANG_EMOJI_CAM_XUC = mapOf(
    1 to "\uD83D\uDE0A",
    2 to "\uD83D\uDE22",
    3 to "\uD83D\uDE10",
    4 to "\uD83D\uDE30",
    5 to "\uD83D\uDE20",
    6 to "\uD83D\uDE34"
)

// Component SwipeToDismissBox bao boc Card hien thi 1 bai nhat ky
// onXoa: callback khi nguoi dung vuot phai de trai (EndToStart)
// onSua: callback khi nguoi dung vuot trai sang phai (StartToEnd)
// onClick: callback khi nhan vao card de xem chi tiet
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TheNhatKy(
    nhatKy: ThucTheNhatKy,
    onXoa: () -> Unit,
    onSua: () -> Unit,
    onClick: () -> Unit
) {
    // State quan ly vi tri vuot, reset ve Settled sau khi xu ly
    val trangThaiVuot = rememberSwipeToDismissBoxState(
        confirmValueChange = { giaTriMoi ->
            when (giaTriMoi) {
                // Vuot tu phai sang trai (EndToStart) = Xoa
                SwipeToDismissBoxValue.EndToStart -> {
                    onXoa()
                    false
                }
                // Vuot tu trai sang phai (StartToEnd) = Sua
                SwipeToDismissBoxValue.StartToEnd -> {
                    onSua()
                    false
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    SwipeToDismissBox(
        state = trangThaiVuot,
        // backgroundContent: giao dien hien ra phia sau khi dang vuot
        backgroundContent = {
            // Xac dinh mau nen va icon dua tren huong vuot hien tai
            val (mauNen, icon, moTa) = when (trangThaiVuot.targetValue) {
                SwipeToDismissBoxValue.StartToEnd -> Triple(
                    Color(0xFF4CAF50), Icons.Rounded.Edit, "Sua"
                )
                SwipeToDismissBoxValue.EndToStart -> Triple(
                    Color(0xFFE53935), Icons.Rounded.Delete, "Xoa"
                )
                SwipeToDismissBoxValue.Settled -> Triple(
                    Color.Transparent, Icons.Rounded.Delete, ""
                )
            }
            val canChinh = if (trangThaiVuot.targetValue == SwipeToDismissBoxValue.StartToEnd) {
                Alignment.CenterStart
            } else {
                Alignment.CenterEnd
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(mauNen)
                    .padding(horizontal = 20.dp),
                contentAlignment = canChinh
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = moTa,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) {
        // Noi dung chinh: Card hien thi thong tin nhat ky
        Card(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Vung hien thi emoji cam xuc
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = BANG_EMOJI_CAM_XUC[nhatKy.maCamXuc] ?: "\uD83D\uDE10",
                        fontSize = 26.sp
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Vung hien thi tieu de, noi dung, ngay gio
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Tieu de bai viet, gioi han 1 dong
                    Text(
                        text = nhatKy.tieuDe,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    // Snippet noi dung, gioi han 2 dong
                    Text(
                        text = nhatKy.noiDung,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    // Thoi gian tao, dinh dang dd/MM/yyyy
                    Text(
                        text = dinhDangNgay(nhatKy.thoiGianTao),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

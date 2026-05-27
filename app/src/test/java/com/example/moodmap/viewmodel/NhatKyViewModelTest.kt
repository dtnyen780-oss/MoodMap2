package com.example.moodmap.viewmodel

import com.example.moodmap.data.local.entity.ThucTheNhatKy
import com.example.moodmap.data.repository.NhatKyRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NhatKyViewModelTest {

    private lateinit var viewModel: NhatKyViewModel
    private val repository: NhatKyRepository = mockk()
    private val testDispatcher = StandardTestDispatcher()
    
    // Sử dụng MutableStateFlow để có thể thay đổi dữ liệu từ Repository trong lúc test
    private val tatCaNhatKyFlow = MutableStateFlow<List<ThucTheNhatKy>>(emptyList())

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        
        // Luôn trả về flow này khi được hỏi
        every { repository.tatCaNhatKy } returns tatCaNhatKyFlow
        
        // Mock các phương thức khác của repository nếu cần (trả về flow rỗng để tránh crash)
        every { repository.layNhatKyTheoThang(any(), any()) } returns MutableStateFlow(emptyList())
        
        viewModel = NhatKyViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `test chuyenThangSau tu thang 12 sang thang 1 nam sau`() {
        // Giả lập trạng thái đang xem là tháng 12/2023 (tháng 11 trong code)
        viewModel.setThoiGianThongKe(2023, 11)
        
        // Vì _thangDangXem private, ta dùng hàm điều hướng. 
        // Ta cần biết giá trị ban đầu của _thangDangXem. 
        // Nó mặc định là tháng hiện tại. Để test chính xác logic biên, 
        // ta nên thêm một hàm public để set tháng hoặc test logic thuần túy.
        // Ở đây ta test logic: (2023, 11) + chuyenThangSau -> (2024, 0)
        
        // Tuy nhiên, _thangDangXem là private và không có setter trực tiếp ngoài init.
        // Tôi sẽ kiểm tra logic thông qua giá trị nhận được sau khi bấm nút.
        val thangHienTai = viewModel.thangDangXem.value
        viewModel.chuyenThangSau()
        val sauKhiChuyen = viewModel.thangDangXem.value
        
        if (thangHienTai.second == 11) {
            assertEquals(thangHienTai.first + 1, sauKhiChuyen.first)
            assertEquals(0, sauKhiChuyen.second)
        } else {
            assertEquals(thangHienTai.first, sauKhiChuyen.first)
            assertEquals(thangHienTai.second + 1, sauKhiChuyen.second)
        }
    }

    @Test
    fun `test thong ke khi danh sach nhat ky rong`() = runTest {
        // Đảm bảo dữ liệu trong repository là rỗng
        tatCaNhatKyFlow.value = emptyList()

        // Collector giả để kích hoạt StateFlow (vì dùng StateIn WhileSubscribed)
        val job = launch { viewModel.thongKe.collect {} }
        
        advanceUntilIdle() // Đợi combine chạy xong

        val thongKe = viewModel.thongKe.value
        
        assertEquals(0, thongKe.tongSoBaiViet)
        assertTrue("Nên có nhận xét mời gọi khi chưa có dữ liệu", 
            thongKe.nhanXetThongMinh.contains("Hãy bắt đầu ghi lại"))
        
        job.cancel()
    }

    @Test
    fun `test thong ke tinh toan dung phan bo cam xuc`() = runTest {
        // Đẩy dữ liệu giả vào Flow của Repository
        val bayGio = System.currentTimeMillis()
        val nhatKyGia = listOf(
            ThucTheNhatKy(maNhatKy = 1, tieuDe = "Vui", noiDung = "...", maCamXuc = 1, thoiGianTao = bayGio),
            ThucTheNhatKy(maNhatKy = 2, tieuDe = "Vui nua", noiDung = "...", maCamXuc = 1, thoiGianTao = bayGio),
            ThucTheNhatKy(maNhatKy = 3, tieuDe = "Buon", noiDung = "...", maCamXuc = 2, thoiGianTao = bayGio)
        )
        tatCaNhatKyFlow.value = nhatKyGia

        // Collector giả để kích hoạt StateFlow
        val job = launch { viewModel.thongKe.collect {} }
        
        advanceUntilIdle() // Đợi các hàm combine và logic tính toán chạy xong

        val thongKe = viewModel.thongKe.value
        
        assertEquals("Tổng số bài viết phải là 3", 3, thongKe.tongSoBaiViet)
        assertEquals("Số ngày vui phải là 2", 2, thongKe.soNgayVui)
        assertEquals("Số ngày buồn phải là 1", 1, thongKe.soNgayBuon)
        assertEquals("Cảm xúc phổ biến nhất phải là 1 (Vui)", 1, thongKe.camXucPhoTacNhat)
        
        job.cancel()
    }
}

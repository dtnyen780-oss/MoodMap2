package com.example.moodmap.utils

// Kho dữ liệu tĩnh: Map<maCamXuc, List<String>>
// Key là ID cảm xúc, Value là danh sách câu nói tương ứng
// Khi người dùng chọn cảm xúc, ViewModel gọi .random() để bốc ngẫu nhiên 1 câu
val KHO_CAU_NOI: Map<Int, List<String>> = mapOf(

    // maCamXuc = 1: Vui vẻ / Hạnh phúc
    1 to listOf(
        "Hạnh phúc không phải là đích đến, mà là cách bạn đi trên hành trình.",
        "Một nụ cười nhỏ có thể thay đổi cả một ngày dài.",
        "Hãy để niềm vui hôm nay là động lực cho ngày mai.",
        "Trân trọng từng khoảnh khắc vui vẻ — chúng là món quà hiếm có."
    ),

    // maCamXuc = 2: Buồn bã
    2 to listOf(
        "Mưa không kéo dài mãi mãi. Sau cơn mưa, trời lại sáng.",
        "Cảm xúc tiêu cực cũng là một phần của quá trình phát triển.",
        "Cho phép bản thân buồn — rồi đứng dậy mạnh mẽ hơn.",
        "Nỗi buồn hôm nay sẽ trở thành sức mạnh của ngày mai."
    ),

    // maCamXuc = 3: Bình thường / Ổn định
    3 to listOf(
        "Những ngày bình thường cũng có vẻ đẹp riêng của nó.",
        "Sự ổn định là nền tảng để xây dựng những điều lớn lao hơn.",
        "Không phải mọi ngày đều phải đặc biệt — bình yên cũng là đủ.",
        "Hãy tận hưởng sự yên tĩnh khi bạn có nó."
    ),

    // maCamXuc = 4: Lo lắng / Căng thẳng
    4 to listOf(
        "Hít thở sâu. Bạn đã vượt qua mọi khó khăn trước đây.",
        "Lo lắng là trả trước cho những vấn đề chưa chắc xảy ra.",
        "Tập trung vào những gì bạn kiểm soát được, buông bỏ phần còn lại.",
        "Từng bước nhỏ vẫn là tiến về phía trước."
    ),

    // maCamXuc = 5: Tức giận
    5 to listOf(
        "Hãy để cơn giận qua đi trước khi đưa ra bất kỳ quyết định nào.",
        "Bình tĩnh là sức mạnh, không phải điểm yếu.",
        "Hiểu nguyên nhân của cơn giận giúp bạn kiểm soát nó tốt hơn.",
        "Phản ứng khôn ngoan hơn phản ứng theo cảm xúc."
    ),

    // maCamXuc = 6: Mệt mỏi
    6 to listOf(
        "Nghỉ ngơi không phải là từ bỏ. Đó là nạp lại năng lượng.",
        "Cơ thể cần thời gian phục hồi để tiếp tục mạnh mẽ.",
        "Hôm nay mệt mỏi — ngày mai bạn sẽ sẵn sàng hơn.",
        "Đừng so sánh tốc độ của mình với người khác."
    )
)

// Câu nói mặc định khi maCamXuc không có trong KHO_CAU_NOI
const val CAU_NOI_MAC_DINH = "Hãy ghi lại cảm xúc của bạn hôm nay."

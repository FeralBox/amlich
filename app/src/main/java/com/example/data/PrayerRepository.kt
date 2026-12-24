package com.example.data

import com.example.lunar.LunarDayInfo

data class PrayerTemplate(
    val id: String,
    val title: String,
    val category: String,
    val occasion: String,
    val bodyTemplate: String,
)

object PrayerRepository {

    val categories: List<String> = listOf(
        "Tất cả",
        "Hàng tháng",
        "Lễ Tết",
        "Truyền thống",
        "Gia đình",
        "Kinh doanh",
    )

    val prayers: List<PrayerTemplate> = listOf(
        PrayerTemplate(
            id = "mung_1_ram",
            title = "Văn khấn Mùng 1 & Rằm hàng tháng",
            category = "Hàng tháng",
            occasion = "Ngày Sóc (1) & Vọng (15) âm lịch",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.
Con kính lạy ngài Đông Trù Tư mệnh Táo phủ Thần quân.
Con kính lạy ngài Bản gia Thổ địa Long Mạch Tôn thần.
Con kính lạy các ngài Ngũ phương, Ngũ thổ, Phúc đức chính thần.
Con kính lạy Tổ tiên nội ngoại họ gia đình con.

Tín chủ (chúng) con là: {{HOMEOWNER_LINE}}
Cùng toàn thể gia quyến gồm:
{{MEMBERS_BLOCK}}
Ngụ tại địa chỉ: {{ADDRESS}}

Hôm nay là ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} (tức ngày {{SOLAR_DATE}} dương lịch).
Tín chủ con thành tâm sửa biện hương hoa, lễ vật, trà quả thắp nén tâm hương dâng lên trước án.

Chúng con kính mời các chư vị Tôn thần, Gia tiên tiền tổ nội ngoại, cảm thương tín chủ, giáng lâm trước án, chứng giám lòng thành, thụ hưởng lễ vật.

Cúi xin các Ngài phù hộ độ trì cho toàn thể gia đình chúng con được sức khỏe dồi dào, bình an vô sự, vạn sự hanh thông, làm ăn phát đạt, gia đạo an khang thịnh vượng, lộc tài vượng tiến, tâm đạo mở mang, sở cầu tất ứng, sở nguyện tòng tâm.

Chúng con lễ bạc tâm thành, trước án kính lễ, cúi xin được phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "than_tai_hang_ngay",
            title = "Văn khấn Thần Tài – Thổ Địa hàng ngày",
            category = "Hàng tháng",
            occasion = "Buổi sáng, Mùng 10 (Vía Thần Tài)",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
Con kính lạy ngài Hoàng Thiên Hậu Thổ chư vị Tôn thần.
Con kính lạy ngài Đông Trù Tư mệnh Táo phủ Thần quân.
Con kính lạy Thần Tài vị tiền.
Con kính lạy các ngài Thần linh, Thổ địa cai quản trong khu vực này.

Tín chủ con là: {{HOMEOWNER_LINE}}
Cùng gia quyến gồm:
{{MEMBERS_BLOCK}}
Ngụ tại: {{ADDRESS}}

Hôm nay là ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} ({{SOLAR_DATE}}).
Tín chủ thành tâm sửa biện hương hoa, lễ vật, kim ngân, trà quả thắp nén hương thơm dâng lên trước án.

Cúi xin các ngài thương xót tín chủ, giáng lâm trước án, chứng giám lòng thành, thụ hưởng lễ vật. Phù hộ độ trì cho gia chủ an ninh khang thái, vạn sự tốt lành, gia đạo hưng long thịnh vượng, lộc tài tăng tiến, công việc thuận lợi hanh thông, mua may bán đắt.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "gia_tien_binh_an",
            title = "Văn khấn cầu bình an gia đạo",
            category = "Hàng tháng",
            occasion = "Cúng cầu an, ngày lành tháng tốt",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
Con kính lạy ngài Bản gia Thổ địa, Đông Trù Tư mệnh Táo phủ Thần quân.
Con kính lạy chư vị Tổ tiên nội ngoại.

Tín chủ con là: {{HOMEOWNER_LINE}}
Cùng các thành viên trong nhà:
{{MEMBERS_BLOCK}}
Ngụ tại: {{ADDRESS}}

Hôm nay ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} (dương lịch: {{SOLAR_DATE}}).
Tín chủ con thành tâm thắp nén tâm hương, dâng chút lễ mọn bày tỏ lòng thành kính biết ơn.

Cúi xin chư vị Tôn thần, Gia tiên phù hộ độ trì cho gia đình chúng con thân tâm an lạc, gặp nhiều nhân duyên lành, tai qua nạn khỏi, công việc thuận lợi, tình cảm gia đình thêm bền chặt.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "ong_cong_ong_tao",
            title = "Văn khấn Ông Công Ông Táo",
            category = "Lễ Tết",
            occasion = "23 tháng Chạp âm lịch",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
Con kính lạy ngài Đông Trù Tư mệnh Táo phủ Thần quân.

Tín chủ (chúng) con là: {{HOMEOWNER_LINE}}
Cùng các thành viên trong gia đình:
{{MEMBERS_BLOCK}}
Ngụ tại: {{ADDRESS}}

Hôm nay, ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} (dương lịch: {{SOLAR_DATE}}).
Tín chủ con thành tâm sắm sửa lễ vật, hương hoa, phẩm oản, xiêm hài áo mũ, kính dâng lên trước án tôn thần.

Kính thưa ngài Đông Trù Tư mệnh Táo phủ Thần quân, nhờ ơn đức thần linh phù hộ gia đình chúng con suốt năm qua được bình an may mắn. Nay nhân tiết cuối năm, ngài về chầu Thiên đình, chúng con kính cẩn tiễn đưa ngài thượng lộ bình an.

Kính xin Tôn thần tâu trình những điều tốt lành, giáng phúc trừ tai, phù hộ cho gia đạo chúng con năm mới sức khỏe viên mãn, hòa thuận yên vui, công việc thuận buồm xuôi gió.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "giao_thua_ngoai_troi",
            title = "Văn khấn Giao thừa (ngoài trời)",
            category = "Lễ Tết",
            occasion = "Đêm 30 / 29 tháng Chạp âm lịch",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
Con kính lạy Đức Đương lai hạ sinh Di Lặc Tôn Phật.
Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.
Con kính lạy ngài Đương niên Hành khiển, các ngài Bản cảnh Thành hoàng, Ngũ phương, Ngũ thổ, Long mạch Tôn thần.

Tín chủ (chúng) con là: {{HOMEOWNER_LINE}}
Cùng toàn thể gia quyến:
{{MEMBERS_BLOCK}}
Ngụ tại: {{ADDRESS}}

Nay là phút Giao thừa năm cũ chuyển sang năm mới, ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} ({{SOLAR_DATE}}).
Nhân lễ trừ tịch ngoài trời, chúng con thành tâm sắm sửa hương hoa lễ vật kính dâng lên các vị Tôn thần cai quản năm cũ và đón rước chư vị Tôn thần cai quản năm mới.

Cúi xin các Ngài phù hộ độ trì cho gia đình chúng con được mạnh khỏe bình an, vạn sự cát tường, làm ăn tấn tới, bốn mùa không hạn ách nào xâm, tám tiết hưởng điềm lành tiếp ứng.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "giao_thua_trong_nha",
            title = "Văn khấn Giao thừa (trong nhà)",
            category = "Lễ Tết",
            occasion = "Đêm 30 / 29 tháng Chạp âm lịch",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
Con kính lạy Đức Đương lai hạ sinh Di Lặc Tôn Phật.
Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.
Con kính lạy ngài Bản gia Thổ địa, Đông Trù Tư mệnh Táo phủ Thần quân.
Con kính lạy chư vị Tổ tiên nội ngoại.

Tín chủ (chúng) con là: {{HOMEOWNER_LINE}}
Cùng toàn thể gia quyến:
{{MEMBERS_BLOCK}}
Ngụ tại: {{ADDRESS}}

Nay là phút Giao thừa thiêng liêng bước sang năm mới, ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} ({{SOLAR_DATE}}).
Gia đình chúng con thành tâm sắm sửa hương hoa, lễ vật, thắp nén hương thơm dâng lên trước án, kính mời chư vị Tôn thần cùng Gia tiên nội ngoại về chứng giám và vui hưởng lễ vật đầu năm.

Cúi xin các Ngài che chở, phù hộ cho gia đình chúng con năm mới an khang thịnh vượng, thân tâm an lạc, bách bệnh tiêu tan, vạn sự cát tường như ý.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "mung_1_tet",
            title = "Văn khấn Mùng 1 Tết Nguyên Đán",
            category = "Lễ Tết",
            occasion = "Mùng 1 tháng Giêng âm lịch",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.
Con kính lạy ngài Bản cảnh Thành hoàng, Bản xứ Thổ địa, Đông Trù Tư mệnh Táo phủ Thần quân.
Con kính lạy Cao Tằng Tổ Khảo, Cao Tằng Tổ Tỷ, chư vị Hương linh gia tiên nội ngoại.

Tín chủ (chúng) con là: {{HOMEOWNER_LINE}}
Cùng toàn thể con cháu gia quyến:
{{MEMBERS_BLOCK}}
Hiện ngụ tại: {{ADDRESS}}

Hôm nay là ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} (dương lịch: {{SOLAR_DATE}}).
Nhân tiết Nguyên Đán đầu xuân năm mới, tín chủ chúng con thành tâm dâng hương hoa, trà quả, lễ vật lên trước án, kính mời chư vị Tôn thần và Tổ tiên nội ngoại lai lâm thụ hưởng.

Chúng con kính chúc Tổ tiên an vui nơi cõi vĩnh hằng, cúi xin các Ngài phù hộ độ trì cho gia đình chúng con trọn năm mới bình an, dồi dào sức khỏe, hòa thuận hiếu kính, công việc hanh thông, tài lộc tấn tới.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "hoa_vang_tet",
            title = "Văn khấn Hóa vàng (Lễ tạ năm mới)",
            category = "Lễ Tết",
            occasion = "Mùng 3 – Mùng 5 Tết Nguyên Đán",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.
Con kính lạy ngài Bản cảnh Thành hoàng, ngài Bản xứ Thổ địa, ngài Đông Trù Tư mệnh Táo phủ Thần quân.
Con kính lạy Tổ tiên nội ngoại chư vị Hương linh.

Tín chủ con là: {{HOMEOWNER_LINE}}
Cùng toàn thể gia quyến:
{{MEMBERS_BLOCK}}
Ngụ tại: {{ADDRESS}}

Hôm nay là ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} ({{SOLAR_DATE}}).
Nay lễ Tết đã mãn, gia đình chúng con thành tâm sắm sửa hương hoa lễ vật, kim ngân hóa vàng kính dâng trước án, kính tiễn Tổ tiên cùng chư vị Tôn thần trở về cõi vĩnh hằng.

Cúi xin các Ngài phù hộ độ trì cho con cháu suốt cả năm bình an mạnh khỏe, học hành tấn tới, làm ăn phát đạt, gia đạo an khang thịnh vượng.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "ram_thang_gieng",
            title = "Văn khấn Rằm tháng Giêng",
            category = "Lễ Tết",
            occasion = "15 tháng Giêng (Tết Nguyên Tiêu)",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.
Con kính lạy ngài Bản gia Thổ địa, Long Mạch, Táo quân, Ngũ phương Phúc đức chính thần.
Con kính lạy chư vị Tổ tiên nội ngoại.

Tín chủ (chúng) con là: {{HOMEOWNER_LINE}}
Cùng các thành viên trong gia đình:
{{MEMBERS_BLOCK}}
Ngụ tại: {{ADDRESS}}

Hôm nay là ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} ({{SOLAR_DATE}}), nhằm tiết Thượng Nguyên rằm tháng Giêng.
Chúng con thành tâm biện lễ, dâng hương hoa trà quả, kính mời chư vị Tôn thần cùng Gia tiên lai lâm chứng giám.

Cầu xin một năm mưa thuận gió hòa, cả nhà bình an, sức khỏe dồi dào, học hành tiến bộ, sự nghiệp vững vàng, gia đạo cát tường.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "han_thuc",
            title = "Văn khấn Tết Hàn Thực (3/3)",
            category = "Truyền thống",
            occasion = "Mùng 3 tháng 3 âm lịch",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.
Con kính lạy chư vị Tổ tiên nội ngoại.

Tín chủ con là: {{HOMEOWNER_LINE}}
Cùng gia quyến:
{{MEMBERS_BLOCK}}
Ngụ tại: {{ADDRESS}}

Hôm nay là ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} ({{SOLAR_DATE}}), nhân tiết Hàn Thực nhớ về cội nguồn tổ tiên.
Chúng con thành tâm làm bánh trôi, bánh chay, dâng hương hoa trà quả kính lên các bậc tiền nhân.

Cúi xin các Ngài chứng giám lòng thành, phù hộ độ trì cho gia đình chúng con bình an, hòa thuận, mạnh khỏe và gặp nhiều may mắn.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "thanh_minh",
            title = "Văn khấn Lễ Thanh minh (Tảo mộ)",
            category = "Truyền thống",
            occasion = "Tiết Thanh minh (tháng 3 dương)",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
Con kính lạy ngài Bản xứ Thổ địa, Hoàng thiên Hậu Thổ, các vị Thần linh cai quản khu nghĩa trang này.
Con kính lạy chư vị Hương linh Tổ tiên nội ngoại.

Tín chủ con là: {{HOMEOWNER_LINE}}
Cùng con cháu trong gia đình:
{{MEMBERS_BLOCK}}
Hiện ngụ tại: {{ADDRESS}}

Hôm nay ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} ({{SOLAR_DATE}}), nhân tiết Thanh minh, chúng con tìm về phần mộ Tổ tiên sửa sang, dâng nén tâm hương và lễ vật.

Cúi xin các vị Thần linh che chở cho phần mộ được yên ổn thanh tịnh; kính xin Tổ tiên phù hộ độ trì cho con cháu luôn khỏe mạnh, hiếu thảo, làm ăn thuận lợi và bình an.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "gio_to_hung_vuong",
            title = "Văn khấn Giỗ Tổ Hùng Vương (10/3)",
            category = "Truyền thống",
            occasion = "Mùng 10 tháng 3 âm lịch",
            bodyTemplate = """
Con kính lạy Trời Đất, chín phương Trời, mười phương Chư Phật.
Con kính lạy các Vua Hùng đã có công dựng nước và giữ nước.
Con kính lạy chư vị Thần linh, Thành hoàng và Tổ tiên nội ngoại.

Tín chủ con là: {{HOMEOWNER_LINE}}
Cùng toàn thể gia quyến:
{{MEMBERS_BLOCK}}
Ngụ tại: {{ADDRESS}}

Hôm nay là ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} ({{SOLAR_DATE}}), nhân ngày Quốc giỗ Giỗ Tổ Hùng Vương.
Gia đình chúng con thành tâm dâng nén hương thơm, tưởng nhớ công đức tổ tiên, nguồn cội dân tộc.

Nguyện cầu cho quốc thái dân an, nhà nhà bình an, gia đình chúng con sức khỏe dồi dào, đoàn kết yêu thương và thành công trong cuộc sống.
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "phat_dan",
            title = "Văn khấn Lễ Phật Đản (15/4)",
            category = "Truyền thống",
            occasion = "Rằm tháng 4 âm lịch",
            bodyTemplate = """
Nam mô Bổn Sư Thích Ca Mâu Ni Phật! (3 lần, 3 lạy)

Con kính lạy mười phương Chư Phật, Chư Đại Bồ Tát, Chư Hiền Thánh Tăng.
Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần và Gia tiên nội ngoại.

Tín chủ con là: {{HOMEOWNER_LINE}}
Cùng toàn thể gia quyến:
{{MEMBERS_BLOCK}}
Ngụ tại: {{ADDRESS}}

Hôm nay là ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} ({{SOLAR_DATE}}), nhân ngày Khánh đản Đức Phật Thích Ca Mâu Ni.
Chúng con thành tâm dâng hương hoa trà quả, nguyện giữ tâm thanh tịnh, hướng thiện gieo duyên lành.

Cầu nguyện cho thế giới hòa bình, chúng sinh an lạc, gia đình chúng con thân tâm khỏe mạnh, trí tuệ sáng suốt, vạn sự an lành.

Nam mô Bổn Sư Thích Ca Mâu Ni Phật! (3 lần)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "doan_ngo",
            title = "Văn khấn Tết Đoan Ngọ (5/5)",
            category = "Truyền thống",
            occasion = "Mùng 5 tháng 5 âm lịch",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.
Con kính lạy ngài Bản gia Thổ địa, Táo quân và Tổ tiên nội ngoại.

Tín chủ con là: {{HOMEOWNER_LINE}}
Cùng gia quyến:
{{MEMBERS_BLOCK}}
Ngụ tại: {{ADDRESS}}

Hôm nay là ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} ({{SOLAR_DATE}}), nhân ngày Tết Đoan Ngọ giữa năm.
Chúng con thành tâm bày biện hương hoa, cơm rượu nếp, trái cây thanh khiết dâng lên trước án.

Cúi xin các Ngài chứng giám lòng thành, xua tan bệnh tật xui rủi, phù hộ cho gia đình chúng con sức khỏe dẻo dai, bình an và hưng thịnh trong nửa năm còn lại.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "vu_lan",
            title = "Văn khấn Lễ Vu Lan (Rằm tháng 7)",
            category = "Truyền thống",
            occasion = "15 tháng 7 âm lịch",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con kính lạy mười phương Chư Phật, Chư vị Bồ Tát.
Con kính lạy Đức Địa Tạng Vương Bồ Tát, Đức Mục Kiền Liên Tôn Giả.
Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.
Con kính lạy Gia tiên tiền tổ nội ngoại nhiều đời.

Tín chủ (chúng) con là: {{HOMEOWNER_LINE}}
Cùng gia quyến gồm:
{{MEMBERS_BLOCK}}
Ngụ tại: {{ADDRESS}}

Hôm nay là ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} ({{SOLAR_DATE}}), nhân mùa Vu Lan Báo Hiếu.
Tín chủ con thành tâm sửa biện lễ vật hương hoa, dâng lên Tam Bảo, chư vị Tôn thần cùng Tổ tiên nội ngoại để tưởng nhớ công ơn sinh thành dưỡng dục.

Nguyện cầu cho cha mẹ, ông bà hiện tiền tăng long phước thọ, thân tâm an lạc; cửu huyền thất tổ, chư vị hương linh quá vãng được siêu sinh về cõi tịnh độ an vui.

Nam mô Đại Hiếu Mục Kiền Liên Bồ Tát! (3 lần)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "trung_thu",
            title = "Văn khấn Tết Trung Thu (15/8)",
            category = "Truyền thống",
            occasion = "15 tháng 8 âm lịch",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.
Con kính lạy chư vị Gia tiên nội ngoại.

Tín chủ (chúng) con là: {{HOMEOWNER_LINE}}
Cùng toàn thể gia quyến:
{{MEMBERS_BLOCK}}
Ngụ tại: {{ADDRESS}}

Hôm nay là ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} ({{SOLAR_DATE}}), nhân tiết Trung Thu trăng tròn đoàn viên.
Gia đình chúng con thành tâm bày mâm ngũ quả, bánh trái, hương hoa trà thanh, kính mời chư vị Tôn thần cùng Tổ tiên nội ngoại chứng giám lòng thành, thụ hưởng lễ vật.

Cúi xin phù hộ cho gia đình đoàn viên ấm áp, ông bà cha mẹ mạnh khỏe, con cháu chăm ngoan học giỏi, mọi sự bình an tốt đẹp.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "cung_gio",
            title = "Văn khấn Cúng Giỗ (Chính kỵ)",
            category = "Gia đình",
            occasion = "Ngày giỗ ông bà, cha mẹ, người thân",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.
Con kính lạy chư vị Tổ tiên nội ngoại, cùng Hương linh người được cúng giỗ hôm nay.

Tín chủ con là: {{HOMEOWNER_LINE}}
Cùng toàn thể con cháu gia quyến:
{{MEMBERS_BLOCK}}
Ngụ tại: {{ADDRESS}}

Hôm nay là ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} ({{SOLAR_DATE}}), nhằm ngày chính kỵ tưởng niệm người thân đã khuất.
Chúng con thành tâm sắm sửa lễ vật, cơm canh thanh tịnh, hương hoa trà quả dâng lên trước linh vị, kính mời Hương linh về chứng giám và thụ hưởng lòng thành của con cháu.

Cúi xin Hương linh phù hộ độ trì cho gia đình con cháu bình an, khỏe mạnh, hòa thuận, nhớ ơn cội nguồn.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "nhap_trach",
            title = "Văn khấn Nhập trạch (Về nhà mới)",
            category = "Gia đình",
            occasion = "Lễ chuyển về nhà mới",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.
Con kính lạy các ngài Thần linh, Thổ địa, Long Mạch cai quản trong xứ này.
Con kính lạy Gia tiên nội ngoại.

Tín chủ con là: {{HOMEOWNER_LINE}}
Cùng các thành viên trong gia đình:
{{MEMBERS_BLOCK}}
Nay chuyển đến cư ngụ tại địa chỉ mới: {{ADDRESS}}

Hôm nay là ngày lành tháng tốt, ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} ({{SOLAR_DATE}}).
Chúng con thành tâm sắm sửa lễ vật, hương hoa trà quả, kính cáo chư vị Thần linh xin phép được nhập trạch, an cư lạc nghiệp tại ngôi nhà này.

Cúi xin các Ngài cùng Gia tiên che chở phù hộ cho gia đạo chúng con luôn yên ấm thuận hòa, sức khỏe dồi dào, tài lộc vượng tiến, vạn sự cát tường.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "day_thang_thoi_noi",
            title = "Văn khấn Đầy tháng / Thôi nôi cho bé",
            category = "Gia đình",
            occasion = "Lễ tạ 12 Bà Mụ & Đức Ông",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con kính lạy Đệ nhất Thiên tỷ đại tiên chúa, cùng 12 Bà Mụ tiên nương.
Con kính lạy 3 Đức Ông cùng Hoàng thiên Hậu Thổ chư vị Tôn thần.
Con kính lạy Gia tiên nội ngoại.

Gia đình chúng con là: {{HOMEOWNER_LINE}}
Cùng các thành viên:
{{MEMBERS_BLOCK}}
Ngụ tại: {{ADDRESS}}

Hôm nay ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} ({{SOLAR_DATE}}).
Gia đình chúng con thành tâm bày biện lễ vật, xôi chè hương hoa dâng lên tạ ơn 12 Bà Mụ và Đức Ông đã nặn hình, che chở cho cháu bé khỏe mạnh, bình an đến ngày hôm nay.

Cúi xin các Ngài tiếp tục thương yêu phù hộ cho bé hay ăn chóng lớn, ngủ ngon giấc, ngoan ngoãn thông minh, cả đời gặp nhiều may mắn bình an.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "khai_truong",
            title = "Văn khấn Khai trương cửa hàng / công ty",
            category = "Kinh doanh",
            occasion = "Ngày đầu mở bán, khai trương năm mới",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
Con kính lạy quan Đương niên Hành khiển, các ngài Bản cảnh Thành hoàng, Thổ địa, Ngũ phương Phúc đức chính thần, Thần Tài vị tiền.

Tín chủ con là: {{HOMEOWNER_LINE}}
Cùng cộng sự / thành viên:
{{MEMBERS_BLOCK}}
Tại địa chỉ kinh doanh: {{ADDRESS}}

Hôm nay ngày lành tháng tốt, ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} ({{SOLAR_DATE}}).
Chúng con thành tâm sắm sửa lễ vật, hương hoa quả phẩm dâng lên trước án, xin phép khai trương mở cửa kinh doanh.

Cúi xin chư vị Tôn thần phù hộ độ trì cho công việc làm ăn buôn bán được thuận buồm xuôi gió, khách hàng tấp nập, tín nhiệm vững bền, tài lộc hưng thịnh, mọi sự bình an cát lợi.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
        PrayerTemplate(
            id = "cung_xe_moi",
            title = "Văn khấn Cúng xe mới (Thượng lộ bình an)",
            category = "Kinh doanh",
            occasion = "Mua xe mới, đầu năm xuất hành",
            bodyTemplate = """
Nam mô A Di Đà Phật! (3 lần, 3 lạy)

Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần, cùng ngài Bản xứ Thổ địa, các vị Thần linh cai quản cung đường.

Tín chủ con là: {{HOMEOWNER_LINE}}
Ngụ tại: {{ADDRESS}}

Hôm nay ngày {{LUNAR_DAY}} {{LUNAR_MONTH}}, năm {{CAN_CHI_YEAR}} ({{SOLAR_DATE}}).
Tín chủ con thành tâm sắm sửa hương hoa lễ vật, xin phép dâng lễ cúng xe mới cầu bình an.

Cúi xin các Ngài chứng giám lòng thành, phù hộ độ trì cho mỗi chuyến đi đều vạn dặm bình an, đi đến nơi về đến chốn, tránh xa tai nạn rủi ro, gặp nhiều may mắn thuận lợi trên mọi nẻo đường.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)
            """.trimIndent(),
        ),
    )

    fun renderPrayer(
        template: PrayerTemplate,
        profile: FamilyProfile,
        dayInfo: LunarDayInfo,
    ): String {
        val currentLunarYear = dayInfo.lunar.year

        val homeownerLine = if (profile.homeownerName.isBlank()) {
            "[Chưa điền tên gia chủ]"
        } else {
            val year = profile.parsedHomeownerYear
            val age = profile.homeownerLunarAge(currentLunarYear)
            val canChi = profile.homeownerCanChi()
            if (year != null && age != null && canChi != null) {
                "${profile.homeownerName.trim()}, sinh năm $year ($canChi), $age tuổi âm"
            } else {
                profile.homeownerName.trim()
            }
        }

        val membersBlock = if (profile.members.isEmpty()) {
            "  • [Chưa thêm danh sách thành viên gia đình]"
        } else {
            profile.members.joinToString("\n") { member ->
                val rel = if (member.relation.isNotBlank()) "${member.relation}: " else ""
                val age = member.lunarAge(currentLunarYear)
                "  • $rel${member.name}, sinh năm ${member.birthYear} (${member.canChiYear()}), $age tuổi âm"
            }
        }

        val addressText = profile.address.trim().ifEmpty { "[Chưa điền địa chỉ]" }

        return template.bodyTemplate
            .replace("{{HOMEOWNER_LINE}}", homeownerLine)
            .replace("{{MEMBERS_BLOCK}}", membersBlock)
            .replace("{{ADDRESS}}", addressText)
            .replace("{{LUNAR_DAY}}", dayInfo.lunar.day.toString())
            .replace("{{LUNAR_MONTH}}", dayInfo.lunar.monthName(short = false))
            .replace("{{CAN_CHI_YEAR}}", dayInfo.canChiYear)
            .replace("{{SOLAR_DATE}}", dayInfo.solar.formatShort())
    }
}

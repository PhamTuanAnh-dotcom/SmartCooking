package com.example.smart_cooking.data.local.database

import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.smart_cooking.BuildConfig

/**
 * Bộ công thức mẫu (26 món) nạp sẵn vào app, bổ sung cho 4 món ban đầu.
 * Nạp khi tạo database mới và khi nâng cấp database từ version 5 lên 6.
 */
object SeedRecipes {

    private data class Seed(
        val title: String,
        val description: String,
        val category: String,
        val prepMinutes: Int,
        val cookMinutes: Int,
        val servings: Int,
        val calories: Int,
        val difficulty: String,
        val emoji: String,
        val ingredients: List<String>,
        val steps: List<String>,
        val byAdmin: Boolean,
        val likes: Int
    )

    private val recipes = listOf(
        // ---------- Món chính ----------
        Seed(
            "Phở Bò Tái Nạm", "Nước dùng ninh xương trong, thơm quế hồi, ăn kèm bánh phở mềm và thịt bò tái.",
            "Món chính", 30, 180, 4, 450, "Khó", "🍜",
            listOf("1kg Xương ống bò", "300g Thịt bò thăn (thái mỏng)", "300g Nạm bò", "1kg Bánh phở",
                "1 củ Gừng", "2 củ Hành tây", "3 cánh Hoa hồi, 1 thanh Quế, 3 Thảo quả",
                "Hành lá, Rau thơm, Giá đỗ, Chanh, Ớt", "Nước mắm, Muối, Đường phèn"),
            listOf("Chần xương bò qua nước sôi 5 phút, rửa sạch để nước dùng trong.",
                "Nướng gừng, hành tây cho thơm; rang quế, hồi, thảo quả rồi cho vào túi lọc.",
                "Ninh xương với 4 lít nước, gừng, hành tây và túi gia vị trong 3 giờ, thả nạm vào ninh cùng khi còn 1,5 giờ.",
                "Nêm nước mắm, muối, đường phèn vừa ăn; vớt nạm ra thái mỏng.",
                "Trụng bánh phở, xếp nạm và thịt bò tái lên trên, chan nước dùng thật sôi, thêm hành lá và rau thơm."),
            true, 42
        ),
        Seed(
            "Bún Chả Hà Nội", "Chả viên và chả miếng nướng than hoa, chấm nước mắm chua ngọt với đu đủ xanh.",
            "Món chính", 40, 20, 4, 520, "Trung bình", "🍢",
            listOf("500g Thịt ba chỉ", "300g Thịt nạc vai xay", "1kg Bún tươi", "1/4 quả Đu đủ xanh, 1 củ Cà rốt",
                "3 củ Hành khô, 1 củ Tỏi", "Nước mắm, Đường, Giấm, Nước màu", "Rau sống, Ớt, Tỏi băm"),
            listOf("Thái ba chỉ miếng mỏng; ướp cả thịt thái và thịt xay với hành tỏi băm, nước mắm, đường, nước màu trong 30 phút.",
                "Viên thịt xay thành chả viên dẹt.",
                "Nướng thịt và chả trên than hoa (hoặc nồi chiên không dầu 200°C khoảng 15 phút) đến khi xém cạnh.",
                "Pha nước chấm: 1 phần nước mắm, 1 phần đường, 1 phần giấm, 4 phần nước ấm; thêm đu đủ, cà rốt thái lát mỏng.",
                "Thả chả vào bát nước chấm, ăn kèm bún và rau sống."),
            true, 38
        ),
        Seed(
            "Cơm Tấm Sườn Nướng", "Sườn cốt lết nướng mật ong thơm lừng, ăn với cơm tấm, mỡ hành và nước mắm.",
            "Món chính", 20, 25, 2, 680, "Trung bình", "🍚",
            listOf("2 miếng Sườn cốt lết", "2 chén Gạo tấm", "2 thìa Mật ong", "1 thìa Sả băm, 1 thìa Tỏi băm",
                "Nước mắm, Dầu hào, Đường", "Hành lá, Dầu ăn", "Dưa leo, Cà chua, Đồ chua"),
            listOf("Dần mỏng sườn, ướp với sả, tỏi, mật ong, nước mắm, dầu hào và đường ít nhất 1 giờ.",
                "Vo gạo tấm, nấu với lượng nước ít hơn gạo thường một chút.",
                "Nướng sườn trên bếp than hoặc lò 200°C khoảng 20 phút, lật mặt và quét nước ướp cho bóng.",
                "Làm mỡ hành: phi hành lá cắt nhỏ với dầu nóng.",
                "Bày cơm, sườn, rưới mỡ hành, ăn kèm dưa leo, đồ chua và nước mắm pha."),
            false, 29
        ),
        Seed(
            "Bánh Xèo Miền Tây", "Vỏ bánh vàng giòn rụm nhân tôm thịt giá đỗ, cuốn rau sống chấm nước mắm.",
            "Món chính", 30, 30, 4, 430, "Trung bình", "🥞",
            listOf("300g Bột bánh xèo", "200ml Nước cốt dừa", "1 thìa Bột nghệ", "200g Tôm", "200g Thịt ba chỉ",
                "200g Giá đỗ", "Hành lá", "Rau sống, Cải bẹ xanh", "Nước mắm chua ngọt"),
            listOf("Pha bột với nước cốt dừa, bột nghệ, hành lá và 400ml nước, để nghỉ 30 phút.",
                "Thái mỏng thịt ba chỉ, bóc vỏ tôm.",
                "Đun nóng chảo với ít dầu, cho thịt và tôm vào xào sơ.",
                "Tráng một lớp bột mỏng, cho giá lên, đậy nắp 2 phút rồi mở nắp cho bánh giòn, gập đôi.",
                "Cuốn bánh với cải bẹ và rau sống, chấm nước mắm chua ngọt."),
            false, 26
        ),
        Seed(
            "Gà Kho Gừng", "Thịt gà săn chắc kho cùng gừng cay ấm, nước kho sánh đậm, rất đưa cơm.",
            "Món chính", 15, 30, 3, 360, "Dễ", "🍗",
            listOf("500g Thịt gà chặt miếng", "1 củ Gừng to", "3 củ Hành khô", "2 thìa Nước mắm",
                "1 thìa Đường", "1 thìa Nước màu", "Tiêu, Hành lá"),
            listOf("Gừng thái sợi, hành khô băm nhỏ.",
                "Ướp gà với nửa phần gừng, hành, nước mắm, đường trong 20 phút.",
                "Phi thơm hành và gừng còn lại, cho gà vào đảo săn.",
                "Thêm nước màu và một ít nước, kho lửa nhỏ 25 phút đến khi nước sánh lại.",
                "Rắc tiêu và hành lá, ăn nóng với cơm."),
            true, 21
        ),
        Seed(
            "Cá Kho Tộ", "Cá basa kho trong niêu đất với nước màu, tiêu và ớt, đậm đà hương vị miền Nam.",
            "Món chính", 15, 40, 3, 340, "Dễ", "🐟",
            listOf("500g Cá basa cắt khúc", "3 thìa Nước mắm", "2 thìa Đường", "1 thìa Nước màu",
                "3 củ Hành khô, 3 tép Tỏi", "2 quả Ớt", "Tiêu, Hành lá", "100ml Nước dừa"),
            listOf("Rửa cá với nước muối loãng, để ráo.",
                "Ướp cá với nước mắm, đường, hành tỏi băm, nước màu trong 30 phút.",
                "Xếp cá vào tộ đất, đun lửa vừa cho cá săn rồi thêm nước dừa.",
                "Hạ lửa nhỏ kho 35 phút, thỉnh thoảng rưới nước kho lên mặt cá.",
                "Khi nước sệt lại, thêm ớt, tiêu và hành lá rồi tắt bếp."),
            false, 24
        ),
        Seed(
            "Thịt Kho Trứng", "Thịt ba chỉ mềm rục kho nước dừa cùng trứng vịt, món không thể thiếu ngày Tết.",
            "Món chính", 20, 90, 5, 560, "Dễ", "🥚",
            listOf("700g Thịt ba chỉ", "6 quả Trứng vịt", "500ml Nước dừa tươi", "3 thìa Nước mắm",
                "1 thìa Đường", "4 củ Hành khô, 1 củ Tỏi", "Tiêu"),
            listOf("Thịt cắt miếng vuông, chần qua nước sôi; trứng luộc chín, bóc vỏ.",
                "Ướp thịt với nước mắm, đường, hành tỏi băm trong 30 phút.",
                "Thắng đường làm nước màu, cho thịt vào đảo đều cho săn và lên màu.",
                "Đổ nước dừa ngập thịt, kho lửa nhỏ 60 phút, vớt bọt thường xuyên.",
                "Cho trứng vào kho thêm 20 phút cho thấm, rắc tiêu."),
            true, 33
        ),
        Seed(
            "Bún Bò Huế", "Nước dùng cay nồng mùi sả và mắm ruốc, ăn với bò bắp, giò heo và chả cua.",
            "Món chính", 30, 150, 5, 540, "Khó", "🌶️",
            listOf("500g Bắp bò", "1 cái Giò heo", "500g Xương ống heo", "1kg Bún sợi to",
                "5 cây Sả", "2 thìa Mắm ruốc Huế", "2 thìa Ớt sa tế", "Hành tây, Hành lá, Rau thơm, Bắp chuối bào"),
            listOf("Chần xương, giò heo và bắp bò qua nước sôi cho sạch.",
                "Ninh xương với sả đập dập và hành tây khoảng 2 giờ; cho bắp bò, giò heo vào ninh cùng khi còn 1 giờ.",
                "Hòa mắm ruốc với nước, để lắng rồi lấy phần nước trong đổ vào nồi.",
                "Phi sa tế với sả băm, cho vào nồi, nêm muối, đường, nước mắm vừa ăn.",
                "Trụng bún, xếp bò thái mỏng và giò heo, chan nước dùng, ăn kèm rau sống."),
            true, 31
        ),
        Seed(
            "Gỏi Cuốn Tôm Thịt", "Món cuốn thanh mát với tôm, thịt, bún và rau sống, chấm tương đậu phộng.",
            "Món chính", 30, 15, 4, 300, "Dễ", "🌯",
            listOf("300g Tôm", "300g Thịt ba chỉ", "20 lá Bánh tráng", "200g Bún tươi",
                "Xà lách, Húng quế, Hẹ", "3 thìa Tương đen, 2 thìa Bơ đậu phộng", "Đậu phộng rang giã nhỏ"),
            listOf("Luộc thịt ba chỉ chín, thái lát mỏng; luộc tôm, bóc vỏ, chẻ đôi.",
                "Nhúng bánh tráng qua nước cho mềm.",
                "Xếp xà lách, bún, rau thơm, thịt và tôm lên bánh tráng, cuộn chặt tay, để hẹ thò ra một đầu.",
                "Pha tương: phi tỏi, cho tương đen, bơ đậu phộng và một ít nước, khuấy sánh.",
                "Rắc đậu phộng lên chén tương, chấm gỏi cuốn."),
            false, 27
        ),
        Seed(
            "Cơm Chiên Dương Châu", "Cơm chiên tơi hạt với trứng, lạp xưởng, tôm và rau củ nhiều màu sắc.",
            "Món chính", 15, 15, 3, 520, "Dễ", "🍛",
            listOf("3 chén Cơm nguội", "2 quả Trứng gà", "1 cây Lạp xưởng", "100g Tôm nõn",
                "1/2 chén Đậu Hà Lan, Cà rốt, Bắp", "Hành lá, Tỏi", "Nước tương, Hạt nêm, Tiêu"),
            listOf("Lạp xưởng, cà rốt thái hạt lựu; tôm cắt nhỏ.",
                "Xào chín lạp xưởng, tôm và rau củ, để riêng.",
                "Phi tỏi, cho cơm nguội vào đảo tơi trên lửa lớn.",
                "Đẩy cơm sang một bên, đập trứng vào đánh tơi rồi trộn đều với cơm.",
                "Cho phần nhân đã xào vào, nêm nước tương, hạt nêm, tiêu, thêm hành lá."),
            true, 19
        ),

        // ---------- Món xào ----------
        Seed(
            "Rau Muống Xào Tỏi", "Rau muống xanh giòn, thơm mùi tỏi phi, món rau quen thuộc mâm cơm Việt.",
            "Món xào", 10, 5, 3, 120, "Dễ", "🥬",
            listOf("1 bó Rau muống", "1 củ Tỏi", "1 thìa Dầu ăn", "1/2 thìa Hạt nêm", "1 thìa Nước mắm"),
            listOf("Nhặt rau muống, rửa sạch, để ráo.",
                "Chần rau qua nước sôi có chút muối 30 giây rồi vớt ra ngâm nước lạnh cho xanh.",
                "Phi thơm tỏi đập dập với dầu ăn.",
                "Cho rau vào xào nhanh tay trên lửa lớn, nêm hạt nêm và nước mắm.",
                "Tắt bếp ngay khi rau vừa chín để rau giữ độ giòn."),
            false, 17
        ),
        Seed(
            "Mực Xào Chua Ngọt", "Mực giòn sần sật xào cùng dứa, cà chua và ớt chuông, vị chua ngọt hài hòa.",
            "Món xào", 15, 10, 3, 260, "Trung bình", "🦑",
            listOf("400g Mực ống", "1/4 quả Dứa", "1 quả Cà chua", "1/2 quả Ớt chuông", "1/2 củ Hành tây",
                "2 thìa Tương cà, 1 thìa Đường, 1 thìa Giấm", "Tỏi, Hành lá"),
            listOf("Làm sạch mực, khứa vảy rồng, cắt miếng vừa ăn.",
                "Chần mực qua nước sôi có gừng 20 giây cho bớt tanh.",
                "Phi tỏi, xào dứa, cà chua, ớt chuông và hành tây.",
                "Cho mực vào, thêm tương cà, đường, giấm, đảo nhanh trên lửa lớn 2 phút.",
                "Nêm lại vừa ăn, rắc hành lá rồi tắt bếp."),
            true, 15
        ),
        Seed(
            "Bò Xào Súp Lơ", "Thịt bò mềm ngọt xào súp lơ xanh giòn, nhanh gọn và giàu dinh dưỡng.",
            "Món xào", 15, 10, 3, 310, "Dễ", "🥦",
            listOf("300g Thịt bò thăn", "1 bông Súp lơ xanh", "1 củ Cà rốt", "3 tép Tỏi",
                "1 thìa Dầu hào", "1 thìa Nước tương", "1/2 thìa Bột năng"),
            listOf("Thái bò mỏng ngang thớ, ướp với dầu hào, tỏi băm và chút dầu ăn.",
                "Súp lơ tách nhánh, cà rốt thái lát, chần sơ qua nước sôi.",
                "Xào bò trên lửa lớn đến khi tái thì xúc ra.",
                "Xào súp lơ và cà rốt, thêm nước tương và bột năng pha loãng.",
                "Cho bò vào đảo đều 30 giây rồi tắt bếp."),
            false, 14
        ),
        Seed(
            "Mì Xào Bò", "Mì trứng xào giòn với thịt bò, cải ngọt và nước sốt dầu hào đậm vị.",
            "Món xào", 15, 15, 2, 590, "Dễ", "🍝",
            listOf("2 vắt Mì trứng", "200g Thịt bò", "1 bó Cải ngọt", "1/2 củ Hành tây",
                "2 thìa Dầu hào", "1 thìa Nước tương", "Tỏi, Tiêu"),
            listOf("Trụng mì qua nước sôi, xả nước lạnh, để ráo.",
                "Thái bò mỏng, ướp tỏi, tiêu và dầu hào.",
                "Áp chảo mì với chút dầu cho vàng giòn hai mặt, bày ra đĩa.",
                "Xào bò tái, thêm cải ngọt, hành tây, dầu hào, nước tương và một ít nước.",
                "Rưới phần bò xào và nước sốt lên mì."),
            true, 13
        ),

        // ---------- Món canh ----------
        Seed(
            "Canh Chua Cá Lóc", "Vị chua thanh của me, ngọt của dứa và cà chua, thơm rau om ngò gai.",
            "Món canh", 20, 20, 4, 210, "Trung bình", "🍲",
            listOf("500g Cá lóc cắt khúc", "50g Me chua", "1/4 quả Dứa", "2 quả Cà chua",
                "1 cây Bạc hà (dọc mùng), 100g Giá đỗ, Đậu bắp", "Rau om, Ngò gai", "Nước mắm, Đường, Tỏi phi"),
            listOf("Ngâm me với nước ấm, lọc lấy nước cốt.",
                "Đun sôi 1,5 lít nước, cho nước me, dứa, cà chua vào nấu.",
                "Thả cá vào nấu chín khoảng 7 phút, vớt bọt.",
                "Nêm nước mắm và đường cho vị chua ngọt hài hòa, cho bạc hà, đậu bắp, giá đỗ.",
                "Tắt bếp, thêm rau om, ngò gai và tỏi phi."),
            false, 22
        ),
        Seed(
            "Canh Bí Đỏ Thịt Bằm", "Bí đỏ bùi ngọt nấu cùng thịt bằm, món canh bổ dưỡng cho cả nhà.",
            "Món canh", 10, 20, 4, 180, "Dễ", "🎃",
            listOf("500g Bí đỏ", "150g Thịt heo xay", "2 củ Hành khô", "Hành lá, Ngò",
                "Nước mắm, Hạt nêm, Tiêu"),
            listOf("Bí đỏ gọt vỏ, cắt miếng vừa ăn.",
                "Ướp thịt xay với hành khô băm, chút nước mắm và tiêu.",
                "Phi hành, xào thịt cho săn rồi đổ 1 lít nước vào đun sôi.",
                "Cho bí đỏ vào nấu 15 phút đến khi bí mềm.",
                "Nêm vừa ăn, thêm hành lá và ngò."),
            true, 11
        ),
        Seed(
            "Canh Rau Ngót Thịt Băm", "Canh rau ngót xanh mướt, ngọt mát, nấu nhanh trong 15 phút.",
            "Món canh", 10, 10, 4, 140, "Dễ", "🥣",
            listOf("1 bó Rau ngót", "100g Thịt heo xay", "1 củ Hành khô", "Nước mắm, Hạt nêm"),
            listOf("Tuốt lá rau ngót, rửa sạch, vò nhẹ cho canh xanh và ngọt.",
                "Phi thơm hành khô, xào thịt băm cho săn.",
                "Đổ 1 lít nước vào nấu sôi, vớt bọt.",
                "Cho rau ngót vào nấu thêm 3 phút.",
                "Nêm nước mắm, hạt nêm vừa ăn rồi tắt bếp."),
            false, 9
        ),
        Seed(
            "Canh Khổ Qua Nhồi Thịt", "Khổ qua nhồi thịt nấm mèo, vị đắng nhẹ thanh mát, giải nhiệt ngày hè.",
            "Món canh", 25, 25, 4, 230, "Trung bình", "🥒",
            listOf("3 quả Khổ qua", "250g Thịt heo xay", "2 tai Nấm mèo", "Miến (tùy thích)",
                "Hành lá, Ngò", "Nước mắm, Hạt nêm, Tiêu"),
            listOf("Khổ qua bổ dọc một đường, bỏ ruột, ngâm nước muối cho bớt đắng.",
                "Trộn thịt xay với nấm mèo băm, hành, nước mắm, tiêu.",
                "Nhồi chặt thịt vào khổ qua.",
                "Đun sôi 1,5 lít nước, thả khổ qua vào nấu lửa nhỏ 20 phút.",
                "Nêm vừa ăn, thêm hành lá và ngò."),
            true, 10
        ),

        // ---------- Món chay ----------
        Seed(
            "Đậu Hũ Sốt Cà Chua", "Đậu hũ chiên vàng sốt cà chua đỏ au, món chay đơn giản mà đưa cơm.",
            "Món chay", 10, 15, 3, 240, "Dễ", "🧈",
            listOf("4 bìa Đậu hũ", "3 quả Cà chua", "Hành lá", "Nước tương, Đường, Muối", "Dầu ăn"),
            listOf("Đậu hũ cắt miếng vuông, chiên vàng các mặt.",
                "Cà chua thái hạt lựu, xào mềm với chút dầu.",
                "Thêm nước tương, đường, muối và một ít nước, đun đến khi sốt sánh.",
                "Cho đậu hũ vào rim 5 phút cho thấm sốt.",
                "Rắc hành lá rồi tắt bếp."),
            false, 16
        ),
        Seed(
            "Nấm Kho Tiêu", "Nấm rơm kho tiêu xanh đậm đà, thơm cay, món chay hao cơm.",
            "Món chay", 10, 20, 3, 160, "Dễ", "🍄",
            listOf("400g Nấm rơm", "1 thìa Tiêu xanh", "2 thìa Nước tương", "1 thìa Đường",
                "1 thìa Dầu ăn", "Ớt, Ngò"),
            listOf("Nấm rơm cắt chân, rửa sạch, chẻ đôi.",
                "Ướp nấm với nước tương, đường và tiêu xanh 15 phút.",
                "Phi thơm tiêu với dầu ăn, cho nấm vào đảo đều.",
                "Kho lửa nhỏ 15 phút đến khi nước kho sệt lại.",
                "Thêm ớt và ngò, ăn với cơm trắng."),
            true, 12
        ),
        Seed(
            "Rau Củ Xào Thập Cẩm Chay", "Đĩa rau củ nhiều màu sắc xào giòn, nêm nước tương, giàu vitamin.",
            "Món chay", 15, 10, 3, 150, "Dễ", "🥕",
            listOf("1 củ Cà rốt", "1 bông Súp lơ", "100g Đậu Hà Lan", "100g Nấm đông cô",
                "1/2 quả Ớt chuông", "2 thìa Nước tương", "1 thìa Dầu hào chay"),
            listOf("Rau củ rửa sạch, thái miếng vừa ăn; nấm đông cô ngâm mềm.",
                "Chần súp lơ và cà rốt qua nước sôi 1 phút.",
                "Xào nấm với chút dầu cho thơm.",
                "Cho toàn bộ rau củ vào xào lửa lớn, nêm nước tương và dầu hào chay.",
                "Đảo đều 2 phút rồi tắt bếp để rau còn giòn."),
            false, 8
        ),

        // ---------- Tráng miệng ----------
        Seed(
            "Chè Đậu Xanh Nước Cốt Dừa", "Chè đậu xanh bùi mịn hòa quyện nước cốt dừa béo ngậy.",
            "Tráng miệng", 120, 40, 4, 320, "Dễ", "🍵",
            listOf("200g Đậu xanh cà vỏ", "150g Đường", "200ml Nước cốt dừa", "1 lá Dứa",
                "Chút muối", "Bột năng"),
            listOf("Ngâm đậu xanh 2 giờ, vo sạch.",
                "Nấu đậu với 1 lít nước và lá dứa đến khi đậu nở mềm.",
                "Cho đường vào khuấy tan, nấu thêm 10 phút.",
                "Đun nước cốt dừa với chút muối và bột năng pha loãng đến khi sánh.",
                "Múc chè ra chén, rưới nước cốt dừa lên trên."),
            true, 18
        ),
        Seed(
            "Bánh Flan Caramen", "Bánh flan mềm mịn, thơm mùi trứng sữa, phủ lớp caramen đắng nhẹ.",
            "Tráng miệng", 20, 40, 6, 210, "Trung bình", "🍮",
            listOf("4 quả Trứng gà", "400ml Sữa tươi", "1 hộp Sữa đặc", "100g Đường (làm caramen)", "Vani"),
            listOf("Thắng đường với chút nước thành caramen vàng nâu, đổ một lớp mỏng vào khuôn.",
                "Đun ấm sữa tươi với sữa đặc, không để sôi.",
                "Đánh nhẹ trứng, từ từ đổ sữa vào khuấy đều, thêm vani rồi lọc qua rây.",
                "Đổ hỗn hợp vào khuôn, hấp lửa nhỏ 30–35 phút, hé nắp để mặt bánh không rỗ.",
                "Để nguội rồi cho vào tủ lạnh ít nhất 3 giờ trước khi ăn."),
            false, 25
        ),
        Seed(
            "Chè Bưởi", "Cùi bưởi giòn sần sật, đậu xanh bùi, nước cốt dừa thơm béo.",
            "Tráng miệng", 60, 30, 4, 280, "Trung bình", "🍧",
            listOf("Vỏ của 1 quả Bưởi", "100g Đậu xanh cà vỏ", "150g Bột năng", "150g Đường",
                "200ml Nước cốt dừa", "Muối"),
            listOf("Lấy phần cùi trắng của vỏ bưởi, cắt hạt lựu, bóp muối rồi ngâm nước nhiều lần cho hết đắng.",
                "Vắt khô cùi bưởi, áo đều trong bột năng.",
                "Hấp chín đậu xanh.",
                "Đun sôi nước với đường, thả cùi bưởi vào nấu đến khi trong, thêm đậu xanh.",
                "Múc ra chén, rưới nước cốt dừa."),
            true, 14
        ),

        // ---------- Ăn kiêng ----------
        Seed(
            "Cá Hồi Áp Chảo Măng Tây", "Cá hồi giàu omega-3 áp chảo da giòn, ăn kèm măng tây và chanh.",
            "Ăn kiêng", 10, 15, 2, 380, "Dễ", "🍣",
            listOf("2 miếng Phi lê cá hồi", "1 bó Măng tây", "1 quả Chanh vàng", "2 tép Tỏi",
                "1 thìa Dầu olive", "Muối, Tiêu đen"),
            listOf("Thấm khô cá hồi, ướp muối và tiêu 10 phút.",
                "Áp chảo cá với dầu olive, mặt da xuống trước 4 phút đến khi da giòn, lật mặt 2 phút.",
                "Xào măng tây với tỏi băm và chút muối 3 phút.",
                "Bày cá và măng tây ra đĩa.",
                "Vắt chanh vàng lên cá trước khi ăn."),
            false, 20
        ),
        Seed(
            "Salad Cá Ngừ Trứng Luộc", "Salad nhiều đạm, ít béo với cá ngừ, trứng luộc và rau xanh.",
            "Ăn kiêng", 15, 10, 2, 290, "Dễ", "🥗",
            listOf("1 hộp Cá ngừ ngâm nước", "2 quả Trứng gà", "Xà lách, Cà chua bi, Dưa leo",
                "1/4 củ Hành tây", "1 thìa Dầu olive, 1 thìa Giấm táo", "Muối, Tiêu"),
            listOf("Luộc trứng 9 phút, bóc vỏ, cắt múi cau.",
                "Rửa rau, cắt cà chua bi, dưa leo, hành tây thái mỏng.",
                "Chắt nước cá ngừ, tách nhỏ thịt cá.",
                "Pha sốt dầu olive, giấm táo, muối, tiêu.",
                "Trộn rau với sốt, xếp cá ngừ và trứng lên trên."),
            true, 13
        )
    )

    /** Danh sách tên món mẫu, dùng để kiểm tra. */
    val titles: List<String> get() = recipes.map { it.title }

    /**
     * Ảnh thật đóng gói trong res/drawable-nodpi (nguồn: docs/CREDITS-anh.md).
     * Món không có trong danh sách vẫn hiện emoji.
     */
    private val photos = mapOf(
        "Trứng Chiên Cà Chua" to "seed_trung_chien",
        "Canh Trứng Cà Chua (Canh Mây)" to "seed_canh_trung",
        "Thịt Lợn Rang Cháy Cạnh" to "seed_thit_rang",
        "Phở Bò Tái Nạm" to "seed_pho",
        "Bún Chả Hà Nội" to "seed_bun_cha",
        "Cơm Tấm Sườn Nướng" to "seed_com_tam",
        "Bánh Xèo Miền Tây" to "seed_banh_xeo",
        "Cá Kho Tộ" to "seed_ca_kho",
        "Bún Bò Huế" to "seed_bun_bo",
        "Gỏi Cuốn Tôm Thịt" to "seed_goi_cuon",
        "Cơm Chiên Dương Châu" to "seed_com_chien",
        "Rau Muống Xào Tỏi" to "seed_rau_muong",
        "Mực Xào Chua Ngọt" to "seed_muc_xao",
        "Mì Xào Bò" to "seed_mi_xao",
        "Canh Chua Cá Lóc" to "seed_canh_chua",
        "Canh Bí Đỏ Thịt Bằm" to "seed_canh_bi",
        "Canh Khổ Qua Nhồi Thịt" to "seed_kho_qua",
        "Đậu Hũ Sốt Cà Chua" to "seed_dau_hu",
        "Rau Củ Xào Thập Cẩm Chay" to "seed_rau_cu",
        "Bánh Flan Caramen" to "seed_flan",
        "Chè Bưởi" to "seed_che_buoi",
        "Cá Hồi Áp Chảo Măng Tây" to "seed_ca_hoi"
    )

    // Tạo đường dẫn tới ảnh mẫu đóng gói trong app, rỗng nếu món không có ảnh
    private fun photoUri(title: String): String =
        photos[title]?.let { "android.resource://${BuildConfig.APPLICATION_ID}/drawable/$it" }.orEmpty()

    /**
     * Gắn ảnh cho các món mẫu đã có sẵn (4 món ban đầu, hoặc món tạo trước khi có ảnh).
     * Chỉ gắn khi món chưa có ảnh, không ghi đè ảnh người dùng đã chọn.
     */
    // Gắn ảnh mẫu cho các món đã có nhưng chưa có ảnh
    fun attachPhotos(db: SupportSQLiteDatabase) {
        photos.keys.forEach { title ->
            db.execSQL(
                "UPDATE recipes SET imageUrl = ? WHERE title = ? AND imageUrl = ''",
                arrayOf<Any>(photoUri(title), title)
            )
        }
    }

    /**
     * Thêm các món mẫu; bỏ qua món đã có cùng tên để không tạo bản trùng.
     * Tác giả là tài khoản admin (id 1) hoặc tài khoản demo (id 2) có sẵn.
     */
    // Thêm các món mẫu, bỏ qua món đã tồn tại cùng tên
    fun insertAll(db: SupportSQLiteDatabase, now: Long = System.currentTimeMillis()) {
        recipes.forEachIndexed { index, r ->
            val ingredients = r.ingredients.joinToString("\n") { "• $it" }
            val instructions = r.steps.mapIndexed { i, step -> "Bước ${i + 1}: $step" }.joinToString("\n")
            db.execSQL(
                """
                INSERT INTO recipes (title, description, category, prepTimeMinutes, cookTimeMinutes, servings,
                    calories, difficulty, ingredients, instructions, iconEmoji, imageUrl, galleryImages, videoUri,
                    videoUrl, authorId, authorName, authorAvatar, isPublic, likeCount, isFavorite, isAiGenerated, createdAt)
                SELECT ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, '', '', '', ?, ?, ?, 1, ?, 0, 0, ?
                WHERE NOT EXISTS (SELECT 1 FROM recipes WHERE title = ?)
                """.trimIndent(),
                arrayOf<Any>(
                    r.title, r.description, r.category, r.prepMinutes, r.cookMinutes, r.servings,
                    r.calories, r.difficulty, ingredients, instructions, r.emoji, photoUri(r.title),
                    if (r.byAdmin) 1 else 2,
                    if (r.byAdmin) "Admin Smart Cooking" else "Nguyễn Văn Đầu Bếp",
                    if (r.byAdmin) "👨‍🍳" else "🥗",
                    r.likes,
                    // Mỗi món cách nhau 1 phút để thứ tự "mới nhất" ổn định
                    now - index * 60_000L,
                    r.title
                )
            )
        }
    }
}

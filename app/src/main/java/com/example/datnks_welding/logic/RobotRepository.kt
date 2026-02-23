package com.example.datnks_welding.logic

import com.example.datnks_welding.model.RobotConfig

object RobotRepository {
    /**
     * DANH SÁCH THƯ VIỆN ROBOT ABB
     * Thông số Reach (tầm với) được tính bằng milimet (mm).
     * Tọa độ Base (X, Y, Z) để mặc định là 0.0 vì sẽ được gán lại trong MainActivity.
     */
    val availableRobots = mutableListOf(

        // --- DÒNG ROBOT HÀN CHUYÊN DỤNG (CỠ NHỎ/TRUNG) ---

        // IRB 1410: Dòng robot hàn hồ quang kinh điển, độ tin cậy cao, rất phổ biến.
        RobotConfig("IRB 1410", 0.0, 0.0, 0.0, 1440.0),

        // IRB 1600: Robot đa năng, tốc độ cao, độ chính xác cực tốt.
        RobotConfig("IRB 1600", 0.0, 0.0, 0.0, 1450.0),

        // IRB 1600ID: Chữ "ID" nghĩa là Integrated Dressing (Dây hàn đi bên trong cánh tay).
        // Giúp bảo vệ dây cáp, tầm với thực tế ngắn hơn một chút nhưng ổn định hơn.
        RobotConfig("IRB 1600ID", 0.0, 0.0, 0.0, 1500.0),

        // IRB 1660ID: Model đời mới, cánh tay thiết kế tối ưu cho hàn các không gian hẹp.
        RobotConfig("IRB 1660ID", 0.0, 0.0, 0.0, 1550.0),

        // --- DÒNG ROBOT TẦM VỚI TRUNG BÌNH (CÓ THỂ VƯƠN XA) ---

        // IRB 2600: Cấu trúc nhỏ gọn nhưng tầm với tốt, tải trọng lên tới 12-20kg.
        RobotConfig("IRB 2600", 0.0, 0.0, 0.0, 1650.0),

        // IRB 2600ID: Phiên bản dây trong cánh tay, vươn xa hơn để hàn các linh kiện lớn.
        RobotConfig("IRB 2600ID", 0.0, 0.0, 0.0, 1850.0),

        // --- DÒNG ROBOT TẢI TRỌNG LỚN (HÀN CHI TIẾT CỒNG KỀNH) ---

        // IRB 4600: Cánh tay cực kỳ linh hoạt, được dùng cho cả hàn và lắp ráp.
        RobotConfig("IRB 4600", 0.0, 0.0, 0.0, 2510.0),

        // IRB 6700: Robot tải trọng cao, tầm với cực rộng, thường dùng cho hàn điểm (Spot Welding).
        RobotConfig("IRB 6700", 0.0, 0.0, 0.0, 2850.0)
    )

    /**
     * Hàm hỗ trợ thêm Robot mới thủ công từ giao diện
     * @param name: Tên model robot
     * @param reach: Tầm với tối đa (mm) theo Catalog
     */
    fun addRobot(name: String, x: Double, y: Double, z: Double, reach: Double) {
        availableRobots.add(RobotConfig(name, x, y, z, reach))
    }
}
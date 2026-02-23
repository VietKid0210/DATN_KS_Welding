package com.example.datnks_welding.logic

import com.example.datnks_welding.model.*
import kotlin.math.pow
import kotlin.math.sqrt

object Reachability {

    /**
     * Kiểm tra xem Robot có thể với tới TOÀN BỘ các điểm trong đường hàn hay không.
     * Một WeldPath chỉ được coi là "Reach" nếu tất cả các Segment và tất cả các Point đều thỏa mãn.
     */
    fun canReach(robot: RobotConfig, weld: WeldPath): Boolean {

        // Duyệt qua từng đoạn hàn (ví dụ: 15.1, 15.2)
        for (segment in weld.segments) {

            // Duyệt qua từng điểm trong đoạn đó
            for (point in segment.points) {

                // Tính khoảng cách từ gốc Robot (baseX, baseY, baseZ) đến điểm hàn (x, y, z)
                val dx = point.x - robot.baseX
                val dy = point.y - robot.baseY
                val dz = point.z - robot.baseZ

                val distance = sqrt(dx.pow(2.0) + dy.pow(2.0) + dz.pow(2.0))

                // Nếu chỉ cần MỘT điểm vượt quá tầm với (ví dụ 1750.0), trả về false ngay
                if (distance > robot.reach) {
                    return false
                }
            }
        }

        // Nếu tất cả các điểm đều nằm trong tầm với
        return true
    }
}
package com.example.datnks_welding.logic

import com.example.datnks_welding.model.*

object LoadBalancer {

    fun assign(
        welds: List<WeldPath>,
        rb1: RobotConfig,
        rb2: RobotConfig
    ): Pair<List<WeldPath>, List<WeldPath>> {

        val list1 = mutableListOf<WeldPath>()
        val list2 = mutableListOf<WeldPath>()

        // Biến theo dõi tổng độ dài đã giao cho mỗi robot để cân bằng tải
        var currentTotalLen1 = 0.0
        var currentTotalLen2 = 0.0

        welds.forEach { weld ->
            // Kiểm tra khả năng với tới của từng robot đối với TOÀN BỘ các đoạn trong đường hàn
            // Reachability.canReach sẽ phải kiểm tra mọi điểm trong mọi segment
            val r1ok = Reachability.canReach(rb1, weld)
            val r2ok = Reachability.canReach(rb2, weld)

            when {
                // Chỉ Robot 1 với tới được
                r1ok && !r2ok -> {
                    list1.add(weld)
                    currentTotalLen1 += weld.totalLength // Sử dụng biến length từ model WeldPath
                }
                // Chỉ Robot 2 với tới được
                r2ok && !r1ok -> {
                    list2.add(weld)
                    currentTotalLen2 += weld.totalLength
                }
                // Cả hai cùng với tới được -> Giao cho robot đang rảnh hơn (tổng độ dài ít hơn)
                r1ok && r2ok -> {
                    if (currentTotalLen1 <= currentTotalLen2) {
                        list1.add(weld)
                        currentTotalLen1 += weld.totalLength
                    } else {
                        list2.add(weld)
                        currentTotalLen2 += weld.totalLength
                    }
                }
                // Trường hợp đặc biệt: Không robot nào với tới được (Sẽ bị bỏ qua hoặc log lỗi)
            }
        }
        return Pair(list1, list2)
    }
}
package com.example.datnks_welding.model

// Đại diện cho một đoạn hàn (ví dụ: "14", "15.1", "15.2")
data class WeldSegment(
    val segmentId: String,
    val points: List<WeldPoint>
)

// Đại diện cho một đường hàn tổng (ví dụ: WeldID 14 hoặc 15)
data class WeldPath(
    val weldId: Int,
    val segments: List<WeldSegment>, // Chứa danh sách các đoạn hàn
    val totalLength: Double
)
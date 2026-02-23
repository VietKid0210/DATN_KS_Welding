package com.example.datnks_welding.logic

import com.example.datnks_welding.model.*
import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.InputStream

object ExcelReader {

    fun read(input: InputStream): List<WeldPath> {
        val workbook = XSSFWorkbook(input)
        val sheet = workbook.getSheetAt(0)

        // Dùng Map để gom nhóm: WeldID -> (SegmentID -> List điểm)
        val masterMap = mutableMapOf<Int, MutableMap<String, MutableList<WeldPoint>>>()
        val lengthMap = mutableMapOf<Int, Double>()

        var lastWeldId = -1 // Biến tạm để nhớ ID của hàng phía trên

        // Duyệt từ dòng 2 (index 1) đến hết
        for (i in 1..sheet.lastRowNum) {
            val row = sheet.getRow(i) ?: continue

            // 1. Đọc WeldID (Cột A - index 0) - Xử lý ô bị gộp
            val cell0 = row.getCell(0)
            val weldId = if (cell0 != null && cell0.cellType != CellType.BLANK) {
                cell0.numericCellValue.toInt().also { lastWeldId = it }
            } else {
                lastWeldId
            }
            if (weldId == -1) continue

            // 2. Đọc WeldID_detail (Cột B - index 1)
            // Nếu trống (như đường 14), lấy luôn WeldID làm ID đoạn để tổng quát hóa
            val detailId = row.getCell(1)?.toString()?.takeIf { it.isNotBlank() } ?: weldId.toString()

            // 3. Đọc Điểm hàn (Cột C đến I)
            val point = WeldPoint(
                idx = row.getCell(2).numericCellValue.toInt(),
                x = row.getCell(3).numericCellValue,
                y = row.getCell(4).numericCellValue,
                z = row.getCell(5).numericCellValue,
                qx = row.getCell(6).numericCellValue,
                qy = row.getCell(7).numericCellValue,
                qz = row.getCell(8).numericCellValue
            )

            // 4. Đưa vào cấu trúc dữ liệu đa cấp
            val segmentsOfPath = masterMap.getOrPut(weldId) { mutableMapOf() }
            segmentsOfPath.getOrPut(detailId) { mutableListOf() }.add(point)

            // 5. Lưu độ dài (Cột J - index 9) nếu có
            val cell9 = row.getCell(9)
            if (cell9 != null && !lengthMap.containsKey(weldId)) {
                lengthMap[weldId] = cell9.numericCellValue
            }
        }
        workbook.close()

        // 6. Chuyển Map thành List<WeldPath> chuẩn theo Model bạn vừa sửa
        return masterMap.map { (id, segMap) ->
            WeldPath(
                weldId = id,
                segments = segMap.map { (sId, pts) ->
                    WeldSegment(sId, pts.sortedBy { it.idx })
                },
                totalLength = lengthMap[id] ?: 0.0
            )
        }
    }
}
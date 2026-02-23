package com.example.datnks_welding

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.datnks_welding.logic.*
import com.example.datnks_welding.model.*
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var layoutLogin: View
    private lateinit var layoutProcess: View
    private lateinit var layoutResult: View

    private var selectedRB1: RobotConfig? = null
    private var selectedRB2: RobotConfig? = null

    // Logic Import File Excel (Giữ nguyên khoảng cách 1900mm)
    private val pickExcel = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            try {
                if (selectedRB1 == null && selectedRB2 == null) {
                    Toast.makeText(this, "Vui lòng chọn ít nhất 1 Robot!", Toast.LENGTH_SHORT).show()
                    return@let
                }
                val input = contentResolver.openInputStream(it)!!
                val welds = ExcelReader.read(input)

                // Robot 2 cách Robot 1 là 1900mm theo trục Y
                val rb1Final = selectedRB1?.copy(baseX = 0.0, baseY = 0.0, baseZ = 0.0)
                val rb2Final = selectedRB2?.copy(baseX = 0.0, baseY = -1900.0, baseZ = 0.0)
                val dummyRobot = RobotConfig("None", 999999.0, 999999.0, 999999.0, 0.0)

                val (listR1, listR2) = LoadBalancer.assign(welds, rb1Final ?: dummyRobot, rb2Final ?: dummyRobot)

                displayResult(listR1, listR2)
                layoutProcess.visibility = View.GONE
                layoutResult.visibility = View.VISIBLE
            } catch (e: Exception) {
                Toast.makeText(this, "Lỗi file: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Ánh xạ các Layout chính
        layoutLogin = findViewById(R.id.layoutLogin)
        layoutProcess = findViewById(R.id.layoutProcess)
        layoutResult = findViewById(R.id.layoutResult)

        // --- 2. XỬ LÝ ĐĂNG NHẬP (Bắt buộc tài khoản) ---
        val etLogin = layoutLogin.findViewById<TextInputEditText>(R.id.etLogin)
        val etPassword = layoutLogin.findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = layoutLogin.findViewById<Button>(R.id.btnLogin)

        btnLogin?.setOnClickListener {
            val user = etLogin?.text.toString().trim()
            val pass = etPassword?.text.toString().trim()

            if (user == "admin" && pass == "6789") {
                layoutLogin.visibility = View.GONE
                layoutProcess.visibility = View.VISIBLE
                Toast.makeText(this, "Chào mừng Admin!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Tài khoản hoặc mật khẩu không đúng!", Toast.LENGTH_SHORT).show()
            }
        }

        // --- 3. XỬ LÝ CHỌN MODEL XE (Đổi ảnh chính) ---
        val imgMain = layoutProcess.findViewById<ImageView>(R.id.imgMain)
        val btnSelectModelXe = layoutProcess.findViewById<Button>(R.id.btnSelectModelXe)
        val btnResetModel = layoutProcess.findViewById<Button>(R.id.btnResetModel)

        btnSelectModelXe?.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menu.add("DG")
            popup.menu.add("Feliz")
            popup.menu.add("Strike")

            popup.setOnMenuItemClickListener { item ->
                btnSelectModelXe.text = "Model: ${item.title}"
                // Cập nhật ảnh chính trên màn hình
                when (item.title) {
                    "DG" -> imgMain?.setImageResource(R.drawable.img_khung_dg)
                    "Feliz" -> imgMain?.setImageResource(R.drawable.img_khung_feliz)
                    "Strike" -> imgMain?.setImageResource(R.drawable.img_khung_strike)
                }
                true
            }
            popup.show()
        }

        btnResetModel?.setOnClickListener {
            imgMain?.setImageResource(R.drawable.img_xmd_vf)
            btnSelectModelXe?.text = "--- NHẤN ĐỂ CHỌN MODEL XE ---"
        }

        // --- 4. QUẢN LÝ CHỌN ROBOT (Giữ nguyên logic cũ) ---
        val btnRB1 = layoutProcess.findViewById<Button>(R.id.btnSelectRB1)
        val btnRB2 = layoutProcess.findViewById<Button>(R.id.btnSelectRB2)
        val btnResetRobots = layoutProcess.findViewById<Button>(R.id.btnResetRobots)
        val btnImport = layoutProcess.findViewById<Button>(R.id.btnImport)

        btnRB1?.setOnClickListener { view ->
            showRobotMenu(view) { robot ->
                selectedRB1 = robot
                btnRB1.text = robot?.name ?: "CHỌN RB1"
            }
        }

        btnRB2?.setOnClickListener { view ->
            showRobotMenu(view) { robot ->
                selectedRB2 = robot
                btnRB2.text = robot?.name ?: "CHỌN RB2"
            }
        }

        btnResetRobots?.setOnClickListener {
            selectedRB1 = null
            selectedRB2 = null
            btnRB1?.text = "CHỌN RB1"
            btnRB2?.text = "CHỌN RB2"
            Toast.makeText(this, "Đã xóa lựa chọn Robot", Toast.LENGTH_SHORT).show()
        }

        btnImport?.setOnClickListener {
            pickExcel.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
        }

        // Quay lại màn hình xử lý từ kết quả
        layoutResult.findViewById<Button>(R.id.btnBackToMain)?.setOnClickListener {
            layoutResult.visibility = View.GONE
            layoutProcess.visibility = View.VISIBLE
        }
    }

    // --- HÀM HỖ TRỢ ---

    private fun showRobotMenu(anchor: View, onSelected: (RobotConfig?) -> Unit) {
        val popup = PopupMenu(this, anchor)
        val robots = RobotRepository.availableRobots
        popup.menu.add(0, -1, 0, "[ Bỏ trống ]")
        robots.forEachIndexed { index, robot ->
            popup.menu.add(0, index, index + 1, robot.name)
        }
        popup.setOnMenuItemClickListener { item ->
            if (item.itemId == -1) onSelected(null)
            else onSelected(robots[item.itemId])
            true
        }
        popup.show()
    }

    private fun displayResult(r1: List<WeldPath>, r2: List<WeldPath>) {
        val tvResult = layoutResult.findViewById<TextView>(R.id.tvDisplayResult)
        val sb = StringBuilder()
        sb.append("KẾT QUẢ PHÂN CHIA (D-1900mm)\n\n")
        appendDetailData(sb, "ROBOT 1: ${selectedRB1?.name ?: "KHÔNG DÙNG"}", r1)
        sb.append("\n--------------------------\n\n")
        appendDetailData(sb, "ROBOT 2: ${selectedRB2?.name ?: "KHÔNG DÙNG"}", r2)
        tvResult?.text = sb.toString()
    }

    private fun appendDetailData(sb: StringBuilder, title: String, list: List<WeldPath>) {
        sb.append("$title\n")
        if (list.isEmpty()) {
            sb.append(" (Không có đường hàn phù hợp)\n")
            return
        }
        var totalTime = 0.0
        list.forEach { path ->
            val time = 2.0 + (path.totalLength / 100)
            totalTime += time
            sb.append(" - W${String.format("%02d", path.weldId)} | ${String.format("%.1fs", time)}\n")
        }
        sb.append("=> Tổng: ${list.size} đường - ${String.format("%.1fs", totalTime)}\n")
    }
}
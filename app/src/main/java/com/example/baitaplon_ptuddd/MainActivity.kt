package com.example.baitaplon_ptuddd

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import Database.DatabaseHelp
import com.example.baitaplon_ptuddd.QuanLyBaoCao.DanhSachBaoCao
import com.example.baitaplon_ptuddd.QuanLyGiaoVien.DanhSachGiaoVien
import com.example.baitaplon_ptuddd.QuanLyLopHoc.DanhSachLopHoc
import com.example.baitaplon_ptuddd.QuanLyMonHoc.DanhSachMonHoc
import com.example.baitaplon_ptuddd.QuanLySinhVien.QuanLyCacKhoa



class MainActivity : AppCompatActivity() {

    private val TAG = "MAIN_ACTIVITY_DB"
    private lateinit var dbHelper: DatabaseHelp

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // KIỂM TRA KẾT NỐI DATABASE
        checkDatabaseConnection()

        // Thiết lập menu và gán sự kiện click
        setupAllMenuItems()
    }

    private fun setupAllMenuItems() {
        // 1. Quản lý Sinh viên
        setupMenuWithClick(
            R.id.menu_sinh_vien,
            R.drawable.sinhvien,
            "Quản lý sinh viên",
            QuanLyCacKhoa::class.java
        )

        // 2. Quản lý Giảng viên
        setupMenuWithClick(
            R.id.menu_giang_vien,
            R.drawable.giangvien,
            "Quản lý giảng viên",
            DanhSachGiaoVien::class.java
        )

        // 3. Quản lý Lớp học
        setupMenuWithClick(
            R.id.menu_lop_hoc,
            R.drawable.lophoc,
            "Quản lý lớp học",
            DanhSachLopHoc::class.java
        )

        // 4. Quản lý Môn học (Giả định Activity: DanhSachMonHoc)
        setupMenuWithClick(
            R.id.menu_mon_hoc,
            R.drawable.monhoc,
            "Quản lý môn học",
            DanhSachMonHoc::class.java
        )
        // 5. Quản lý Điểm số (Giả định Activity: QuanLyDiemSoActivity)

        // 6. Quản lý Báo cáo (Đã sửa lỗi logic gán)
        setupMenuWithClick(
            R.id.menu_bao_cao,
            R.drawable.baocao,
            "Quản lý báo cáo",
            DanhSachBaoCao::class.java
        )
    }


    private fun setupMenuWithClick(
        viewId: Int,
        iconRes: Int,
        text: String,
        targetActivity: Class<*>
    ) {
        val menuView = findViewById<CardView>(viewId)
        if (menuView != null) {
            // 1. Setup Content
            val icon = menuView.findViewById<ImageView>(R.id.item_icon)
            val textView = menuView.findViewById<TextView>(R.id.item_text)

            icon?.setImageResource(iconRes)
            textView?.text = text

            // 2. Setup Click Listener
            menuView.setOnClickListener {
                val intent = Intent(this, targetActivity)
                startActivity(intent)
            }
        } else {
            Log.e(TAG, "Lỗi: Không tìm thấy CardView với ID $viewId. Menu $text không được hiển thị.")
            Toast.makeText(this, "Lỗi ứng dụng: Thiếu mục $text trong Layout.", Toast.LENGTH_LONG).show()
        }
    }


    private fun checkDatabaseConnection() {
        // Đảm bảo bạn có DatabaseHelp class và constructor nhận Context
        dbHelper = DatabaseHelp(this)
        try {
            val db = dbHelper.writableDatabase
            Log.d(TAG, "Kết nối Database thành công! Database đã được mở/tạo.")
            Toast.makeText(this, "Kết nối CSDL thành công!", Toast.LENGTH_SHORT).show()
            db.close()
        } catch (e: Exception) {
            Log.e(TAG, "LỖI KẾT NỐI DATABASE: ${e.message}")
            Toast.makeText(this, "LỖI kết nối CSDL: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
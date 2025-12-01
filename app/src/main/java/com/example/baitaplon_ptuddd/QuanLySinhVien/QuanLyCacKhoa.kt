package com.example.baitaplon_ptuddd.QuanLySinhVien

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
// import Database.DatabaseHelp // Đã xóa import DatabaseHelp
import android.content.Intent
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.ListView
import com.example.baitaplon_ptuddd.MainActivity
import com.example.baitaplon_ptuddd.R
// Thêm import cho lớp quản lý mới
import com.example.baitaplon_ptuddd.QuanLySinhVien.QuanLyLopHocChinhQuy
import Database.QuanLySinhVien.CacKhoa as KhoaManager // Đặt biệt danh để tránh xung đột tên lớp

class QuanLyCacKhoa : AppCompatActivity() {

    // Thay thế db: DatabaseHelp bằng lớp quản lý mới
    private lateinit var khoaManager: KhoaManager
    private lateinit var listviewkhoa: ListView

    // Hằng số truyền qua Intent
    companion object{
        const val  EXTRA_TEN_KHOA = "ten_khoa_chon"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.quanlysinhvien_khoa)

        // Khởi tạo lớp quản lý mới
        khoaManager = KhoaManager(this)

        // Ánh xạ View
        listviewkhoa = findViewById(R.id.listview_danhsachkhoa)

        // Lấy dữ liệu từ lớp quản lý mới
        val danhsachtenkhoa :List<String> = try{
            // Thay thế db.getAllKhoaNames() bằng khoaManager.getAllKhoaNames()
            khoaManager.getAllKhoaNames()
        }catch (e: Exception){
            Log.e("QuanLyKhoa", "Lỗi đọc dữ liệu từ DB: ${e.message}")
            Toast.makeText(this, "Lỗi: Không thể tải danh sách khoa.", Toast.LENGTH_LONG).show()
            ArrayList() // Trả về danh sách trống nếu có lỗi
        }

        // Kiểm tra và hiển thị danh sách
        if(danhsachtenkhoa.isNotEmpty()){
            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                danhsachtenkhoa
            )
            listviewkhoa.adapter = adapter

            listviewkhoa.setOnItemClickListener { parent, view, position, id ->
                val tenKhoaDuocChon = danhsachtenkhoa[position]
                // Tạo intent để chuyển sang trang lớp học hành chính
                val chuyenIntent = Intent(this, QuanLyLopHocChinhQuy::class.java)
                chuyenIntent.putExtra(EXTRA_TEN_KHOA, tenKhoaDuocChon) // Dữ liệu được truyền vào intent mới
                // Thực hiện chuyển màn hình
                startActivity(chuyenIntent)
                Toast.makeText(this, "Đã chọn khoa: $tenKhoaDuocChon", Toast.LENGTH_SHORT).show()
            }
        }
        else{
            Toast.makeText(this, "Không tìm thấy dữ liệu Khoa nào.", Toast.LENGTH_LONG).show()
        }
        // 4. Xử lý nút Home
        val buttonHome = findViewById<ImageView>(R.id.QuayLai)
        buttonHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
}

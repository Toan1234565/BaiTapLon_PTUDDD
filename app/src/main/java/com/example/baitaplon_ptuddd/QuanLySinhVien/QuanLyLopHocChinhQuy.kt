package com.example.baitaplon_ptuddd.QuanLySinhVien

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
// import Database.DatabaseHelp // Xóa import DatabaseHelp
import android.content.Intent
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Spinner
import com.example.baitaplon_ptuddd.MainActivity
import com.example.baitaplon_ptuddd.R
// Import lớp Manager mới (Đã sửa từ QuanLyLopHoc sang CacKhoa theo file Java Manager)
import Database.QuanLySinhVien.CacKhoa
//import com.example.baitaplon_ptuddd.QuanLySinhVien.QuanLyCacKhoa

class QuanLyLopHocChinhQuy : AppCompatActivity() {

    private val TAG = "LopHocChinhQuy"

    // Khai báo lại hằng số EXTRA_TEN_KHOA để khớp với QuanLyCacKhoa.kt
    private companion object {
        private const val EXTRA_TEN_KHOA = "ten_khoa_chon" //  Phải khớp với giá trị key
    }

    // 2. Thêm khai báo Manager class mới
    private lateinit var lopHocManager: CacKhoa // SỬ DỤNG LỚP CAC KHOA

    private lateinit var listviewlophoc: ListView
    private lateinit var tvTenKhoa: TextView
    private lateinit var spinnerKhoaHoc: Spinner
    private lateinit var spinnerTenNganh: Spinner
    private lateinit var imgThoatLopHoc: ImageView

    private var tenKhoaDuocChon: String? = null
    private var khoaHocHienTai: String? = null
    private var tenNganhHienTai: String? = "Tất cả ngành"



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.quanlysinhvien_lophocchinhquy)

        // 3. Khởi tạo Manager Class mới
        lopHocManager = CacKhoa(this)
        mapview()

        // 1. Nhận dữ liệu từ Khoa
        tenKhoaDuocChon = intent.getStringExtra(EXTRA_TEN_KHOA) // Sử dụng hằng số đã định nghĩa

        if (tenKhoaDuocChon != null) {
            tvTenKhoa.text = tenKhoaDuocChon

            // 2. Tải và thiết lập Spinner Khóa học
            setupKhoaHocSpinner(tenKhoaDuocChon!!)

            // 3. Tải và thiết lập Spinner Ngành học
            setupTenNganhSpinner(tenKhoaDuocChon!!)

        } else {
            // Lỗi ở đây sẽ xảy ra nếu key Intent không khớp
            Toast.makeText(this, "Lỗi: Không nhận được thông tin Khoa.", Toast.LENGTH_LONG).show()
            finish()
        }

        // 4. Xử lý nút Home
        val buttonHome = findViewById<ImageView>(R.id.Home)
        buttonHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
        imgThoatLopHoc.setOnClickListener {
            // Option 1: Dùng finish() để quay lại Activity trước đó (QuanLyKhoaActivity)
            finish()
        }
    }
    private  fun mapview(){
        listviewlophoc = findViewById(R.id.list_view_lop_hoc)
        tvTenKhoa = findViewById(R.id.ten_khoa)
        spinnerKhoaHoc = findViewById(R.id.KhoaHoc)
        spinnerTenNganh = findViewById(R.id.TenNganh)
        imgThoatLopHoc = findViewById(R.id.ThoatLopHoc)

    }
    private fun setupKhoaHocSpinner(tenKhoa: String) {
        val danhSachKhoaHoc: List<String> = try {
            // Lời gọi hàm Manager class
            lopHocManager.getAllKhoaHocForKhoa(tenKhoa)
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi tải danh sách Khóa học: ${e.message}")
            ArrayList()
        }

        if (danhSachKhoaHoc.isEmpty()) {
            Toast.makeText(this, "Khoa $tenKhoa chưa có dữ liệu Khóa học.", Toast.LENGTH_LONG).show()
            listviewlophoc.adapter = null
            return
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            danhSachKhoaHoc
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        spinnerKhoaHoc.adapter = adapter
        khoaHocHienTai = danhSachKhoaHoc.firstOrNull()

        if (khoaHocHienTai != null) {
            LoadLopHocByFilters()
        }

        spinnerKhoaHoc.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val newKhoaHoc = parent.getItemAtPosition(position).toString()
                if (khoaHocHienTai != newKhoaHoc) {
                    khoaHocHienTai = newKhoaHoc
                    Log.d(TAG, "Spinner chọn khóa: $khoaHocHienTai")
                    LoadLopHocByFilters()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun setupTenNganhSpinner(tenKhoa: String) {
        val danhSachNganh: List<String> = try {
            // Lời gọi hàm Manager class
            lopHocManager.getAllNganhNamesForKhoa(tenKhoa)
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi tải danh sách Ngành học: ${e.message}")
            ArrayList(listOf("Tất cả ngành"))
        }
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            danhSachNganh
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        spinnerTenNganh.adapter = adapter
        tenNganhHienTai = danhSachNganh.firstOrNull() ?: "Tất cả ngành"

        spinnerTenNganh.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val newTenNganh = parent.getItemAtPosition(position).toString()
                if (tenNganhHienTai != newTenNganh) {
                    tenNganhHienTai = newTenNganh
                    Log.d(TAG, "Spinner chọn ngành: $tenNganhHienTai")
                    LoadLopHocByFilters()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        LoadLopHocByFilters()
    }

    private fun LoadLopHocByFilters() {
        val currentKhoa = tenKhoaDuocChon
        val currentKhoaHoc = khoaHocHienTai
        val currentTenNganh = tenNganhHienTai

        if (currentKhoa == null || currentKhoaHoc == null || currentTenNganh == null) {
            Log.w(TAG, "Bộ lọc chưa sẵn sàng. Bỏ qua tải lớp học.")
            listviewlophoc.adapter = null
            return
        }

        tvTenKhoa.text = "$currentKhoa ($currentKhoaHoc / $currentTenNganh)"

        val danhsach: List<String> = try {
            // Lời gọi hàm Manager class
            lopHocManager.getLopHocByKhoaKhoaHocAndNganh(currentKhoa, currentKhoaHoc, currentTenNganh)
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi tải lớp học theo Bộ lọc: ${e.message}")
            // Toast này được hiển thị khi có lỗi DB
            Toast.makeText(this, "Lỗi: Không thể tải danh sách lớp.", Toast.LENGTH_LONG).show()
            ArrayList()
        }

        if (danhsach.isNotEmpty()) {
            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                danhsach
            )
            listviewlophoc.adapter = adapter
            listviewlophoc.setOnItemClickListener { parent, view, position, id ->
                val tenLopDuocChon = danhsach[position]
                //toao intent den Activity hien thi danh sach sinhvien
                val intent = Intent(this, QuanLySinhVien123::class.java).apply {
                    // 2. Gửi Tên Lớp được chọn sang Activity mới
                    putExtra(QuanLySinhVien123.EXTRA_TEN_LOP, tenLopDuocChon)
                }
                startActivity(intent)
                Toast.makeText(this, "Đã chọn lớp: $tenLopDuocChon", Toast.LENGTH_SHORT).show()
            }
        } else {
            listviewlophoc.adapter = null
            Toast.makeText(this, "Không tìm thấy lớp học nào phù hợp.", Toast.LENGTH_LONG).show()
        }
    }
}

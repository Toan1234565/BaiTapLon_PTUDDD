package com.example.baitaplon_ptuddd.QuanLyGiaoVien

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import com.example.baitaplon_ptuddd.R
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import java.util.ArrayList
import android.content.Intent
import android.widget.AdapterView
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import Database.QuanLyGiaoVien.ChiTietGiaoVien as ChiTietGiaoVienManager // Sử dụng alias cho Manager
import Database.QuanLyGiaoVien.ChiTietGiaoVien.GiaoVienDetail
import Database.QuanLyGiaoVien.ChiTietGiaoVien
import java.util.Calendar
import kotlin.random.Random


class ThemGiangVien : AppCompatActivity() {
    private val TAG = "ThemGiangVienActivity"
    private lateinit var ThoatThem: ImageView
    private lateinit var HuyAdd: Button
    private lateinit var addGiangVien: Button
    private lateinit var btnChonFile: Button

    private lateinit var tvHoTen: EditText
    private lateinit var radioGroupGioiTinh: RadioGroup
    private lateinit var tvTenKhoa: Spinner
    private lateinit var etNgaySinh: EditText
    private lateinit var etSDT: EditText
    private lateinit var etEmail: EditText
    private lateinit var etTrinhDo: EditText
    private lateinit var etNgayVaoLam: EditText

    private lateinit var giaovienManager: ChiTietGiaoVienManager
    private var tenKhoaDuocChon: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            // Layout được lấy theo tên bạn cung cấp
            setContentView(R.layout.quan_ly_giao_vien_them)

            // Khởi tạo Database Manager
            giaovienManager = ChiTietGiaoVienManager(this)

            viewmap()
            comeback()
            setupKhoaSpinner()
            setupThemListener()

        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khởi tạo Activity: ${e.message}")
            throw e
        }
    }

    private fun viewmap(){
        // Ánh xạ các thành phần
        ThoatThem = findViewById(R.id.ThoatThem)
        HuyAdd = findViewById(R.id.HuyAdd)
        addGiangVien = findViewById(R.id.addGiangVien)
        btnChonFile = findViewById(R.id.fab_upload_document)

        tvHoTen = findViewById(R.id.tv_HoTen)

        // Input Fields
        tvTenKhoa = findViewById(R.id.ChonKhoa)
        etNgaySinh = findViewById(R.id.et_NgaySinh)
        radioGroupGioiTinh = findViewById(R.id.radioGroupGioiTinh)
        etSDT = findViewById(R.id.et_SDT)
        etEmail = findViewById(R.id.et_Email)
        etTrinhDo = findViewById(R.id.et_TrinhDo)
        etNgayVaoLam = findViewById(R.id.et_NgayVaoLam)
    }


    private fun comeback(){
        val navigateBackListener = View.OnClickListener {
            val intent = Intent(this, DanhSachGiaoVien::class.java )
            startActivity(intent)
            finish()
        }

        ThoatThem.setOnClickListener(navigateBackListener)
        HuyAdd.setOnClickListener(navigateBackListener)

        btnChonFile.setOnClickListener {
            Toast.makeText(this, "Mở trình chọn tệp tin...", Toast.LENGTH_SHORT).show()
        }
    }

    // Hàm tạo Mã Giảng Viên (MaGV) theo định dạng YYYYGVXXXXXX
    private fun generateMaGV(): String {
        // 1. Lấy năm hiện tại (YYYY)
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)

        // 2. Tạo 6 ký tự số ngẫu nhiên (XXXXXX)
        val randomDigits = String.format("%06d", Random.nextInt(1000000))

        // 3. Ghép chuỗi theo định dạng YYYYGVXXXXXX
        return "${currentYear}GV$randomDigits"
    }

    // Hiển thị danh sách các khoa trong Spinner
    private fun setupKhoaSpinner(){
        val danhsachKhoa :List<String> = try{
            giaovienManager.getAllKhoaNames()
        }catch (e: Exception){
            Log.e(TAG, "Lỗi tải danh sách Khoa: ${e.message}")
            ArrayList(listOf("Chọn khoa (Lỗi)"))
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            danhsachKhoa
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        tvTenKhoa.adapter = adapter
        tenKhoaDuocChon = danhsachKhoa.firstOrNull() ?: "Chưa chọn khoa"

        tvTenKhoa.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                tenKhoaDuocChon = parent.getItemAtPosition(position).toString()
                Log.d(TAG, "Đã chọn Khoa: $tenKhoaDuocChon")
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun setupThemListener() {
        addGiangVien.setOnClickListener {
            themGiangVienMoi()
        }
    }

    private fun themGiangVienMoi() {
        val maGV = generateMaGV()

        val hoTen = tvHoTen.text.toString()
        val ngaySinh = etNgaySinh.text.toString()
        val sdt = etSDT.text.toString()
        val email = etEmail.text.toString()
        val trinhDo = etTrinhDo.text.toString()
        val ngayVaoLam = etNgayVaoLam.text.toString()
        val khoa = tenKhoaDuocChon // Tên Khoa

        // Lấy Giới tính
        val selectedId = radioGroupGioiTinh.checkedRadioButtonId
        val gioiTinh = if (selectedId != -1) {
            findViewById<RadioButton>(selectedId).text.toString()
        } else {
            Toast.makeText(this, "Vui lòng chọn Giới tính.", Toast.LENGTH_SHORT).show()
            return
        }

        // Bước 1: Kiểm tra dữ liệu
        if (hoTen.isBlank() || ngaySinh.isBlank() || sdt.isBlank() || email.isBlank() || trinhDo.isBlank() || ngayVaoLam.isBlank() || khoa.contains("Chọn khoa")) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin.", Toast.LENGTH_LONG).show()
            return
        }

        // Bước 2: Tạo đối tượng giáo viên mới (Sử dụng GiaoVienDetail và `apply` để tránh lỗi named arguments trên Java constructor)
        val newGiaoVien = GiaoVienDetail().apply {
            MaGV = maGV
            HoTen = hoTen
            NgaySinh = ngaySinh
            GioiTinh = gioiTinh
            SDT = sdt
            Email = email
            TrinhDoHocVan = trinhDo // Trùng với tên cột TrinhDoHocVan trong DB
            TenKhoa = khoa // Tên Khoa được chọn (sẽ được chuyển thành MaKhoa trong Java Manager)
            NgayVaoLam = ngayVaoLam
            // Cột ChuyenNganh: Do không có EditText riêng, gán rỗng ("") để tránh gán nhầm Tên Khoa
            ChuyenNganh = ""
        }

        Log.d(TAG, "Giảng viên mới được thêm với MaGV: $maGV")

        // Bước 3: Thêm vào database
        val result = giaovienManager.addGiaoVien(newGiaoVien)

        if (result > 0) {
            Toast.makeText(this, "Thêm giảng viên '$hoTen' thành công! Mã GV: $maGV", Toast.LENGTH_LONG).show()

            // Quay về màn hình danh sách sau khi thêm
            val intent = Intent(this, DanhSachGiaoVien::class.java)
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Thêm giảng viên thất bại. Vui lòng thử lại.", Toast.LENGTH_LONG).show()
        }
    }
}

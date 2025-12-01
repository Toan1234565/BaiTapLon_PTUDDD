package com.example.baitaplon_ptuddd.QuanLySinhVien

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.baitaplon_ptuddd.MainActivity
import com.example.baitaplon_ptuddd.R
import Database.QuanLySinhVien.ChiTietSinhVien as SinhVienDBManager
import Database.QuanLySinhVien.ChiTietSinhVien.SinhVienDetail

// Lớp Activity hiển thị chi tiết sinh viên
class ChiTietSinhVien : AppCompatActivity() {

    // Khai báo các TextView (header info)
    private lateinit var tvMaSV: TextView
    private lateinit var tvHoTenSV: TextView
    private lateinit var tvTenKhoaSV: TextView
    private lateinit var imgQuayLai: ImageView

    // Khai báo các EditText (detail info)
    private lateinit var etLopHoc: EditText
    private lateinit var etNgaySinhSV: EditText
    private lateinit var etGioiTinhSV: EditText
    private lateinit var etSDTSV: EditText
    private lateinit var etEmailSV: EditText
    private lateinit var etDiaChiSV: EditText

    private lateinit var dbManager: SinhVienDBManager
    private var maSinhVien: String? = null

    companion object {
        // SỬA: Dùng lại hằng số đã định nghĩa trong QuanLySinhVien123
        const val MA_SINH_VIEN_CHON_KEY = "ma_sinh_vien_duoc_chon"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.quanlysinhvien_thongtinsinhvien)

        dbManager = SinhVienDBManager(this)

        // SỬA LỖI NHẬN INTENT: Dùng hằng số mới (MA_SINH_VIEN_CHON_KEY)
        maSinhVien = intent.getStringExtra(MA_SINH_VIEN_CHON_KEY)?.trim()

        if(maSinhVien.isNullOrEmpty()){
            Toast.makeText(this, "Lỗi: Không tìm thấy Mã sinh Viên.", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        mapView()
        setupListeners()
        loadSinhVienDetail(maSinhVien!!)
    }

    private fun mapView() {
        // Ánh xạ các View - Đảm bảo ID khớp với XML
        tvMaSV = findViewById(R.id.tv_MaSV)
        tvHoTenSV = findViewById(R.id.tv_HoTen_SV)
        tvTenKhoaSV = findViewById(R.id.tv_TenKhoa_SV)
        imgQuayLai = findViewById(R.id.QuayLai_ChiTietSV)

        etLopHoc = findViewById(R.id.et_LopHoc)
        etNgaySinhSV = findViewById(R.id.et_NgaySinh_SV)
        etGioiTinhSV = findViewById(R.id.et_GioiTinh_SV)
        etSDTSV = findViewById(R.id.et_SDT_SV)
        etEmailSV = findViewById(R.id.et_Email_SV)
        etDiaChiSV = findViewById(R.id.et_DiaChi_SV)

        findViewById<TextView>(R.id.TenGiaoVien).text = "Chi Tiết Sinh Viên"
    }

    private fun setupListeners() {
        imgQuayLai.setOnClickListener { finish() }
        findViewById<ImageView>(R.id.Home).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }


    private fun loadSinhVienDetail(maSV: String) {
        val detail: SinhVienDetail? = dbManager.getChiTietSinhVien(maSV)

        if (detail != null) {
            tvMaSV.text = "Mã SV: ${detail.MaSV}"
            tvHoTenSV.text = detail.TenSV
            tvTenKhoaSV.text = "Khoa: ${detail.TenKhoa}"

            etLopHoc.setText(detail.LopHoc)
            etNgaySinhSV.setText(detail.NgaySinh)
            etGioiTinhSV.setText(detail.GioiTinh)
            etSDTSV.setText(detail.SDT)
            etEmailSV.setText(detail.Email)
            etDiaChiSV.setText(detail.DiaChi)

        } else {
            Toast.makeText(this, "Không tìm thấy thông tin sinh viên có Mã: $maSV", Toast.LENGTH_LONG).show()
            Log.w("ChiTietSV", "Không có dữ liệu cho Mã SV: $maSV")
            tvHoTenSV.text = "Không tìm thấy sinh viên"
        }
    }
}
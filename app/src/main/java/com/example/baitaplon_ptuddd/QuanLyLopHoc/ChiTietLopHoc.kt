package com.example.baitaplon_ptuddd.QuanLyLopHoc

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.baitaplon_ptuddd.MainActivity
import com.example.baitaplon_ptuddd.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

import Database.QuanLyLopHoc.DanhSachLopHoc as DBLopHoc
import com.example.baitaplon_ptuddd.models.LopHocModel

class ChiTietLopHoc : AppCompatActivity() {
    private lateinit var trangchu: ImageView
    private lateinit var quaylai: ImageView
    private lateinit var maLop: TextView
    private lateinit var tenLop: TextView
    private lateinit var giangVien: TextView
    private lateinit var soLuong: TextView
    private lateinit var hocky: TextView

    // Các View mới cho chức năng chỉnh sửa
    private lateinit var btnEditLopHoc: ImageView // Nút "Sửa lớp học"
    private lateinit var llThongTinChiTiet: LinearLayout // Layout hiển thị chi tiết (ll_thong_tin_chi_tiet)
    private lateinit var llFormChinhSua: LinearLayout // Layout Form chỉnh sửa (ll_form_chinh_sua)
    private lateinit var btnLuu: MaterialButton // Nút Lưu
    private lateinit var btnHuy: MaterialButton // Nút Hủy

    // Các trường nhập liệu trong form
    private lateinit var edtTenLop: TextInputEditText
    private lateinit var edtHocKy: TextInputEditText
    private lateinit var edtNamHoc: TextInputEditText
    private lateinit var edtGiangVien: TextInputEditText


    private  lateinit var dbLopHoc: DBLopHoc

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.quanlylophoc_chitietlophoc)
        dbLopHoc = DBLopHoc(this)

        mapview()
        comback()
        setupEditFunctionality() // Thiết lập logic ẩn/hiện form

        val maLopGiangDay = intent.getStringExtra(DanhSachLopHoc.MA_LOP_DUOC_CHON)

        if (maLopGiangDay != null) {
            loadChiTietLopHoc(maLopGiangDay)
        } else {
            Toast.makeText(this, "Không tìm thấy Mã lớp học.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun mapview(){
        // Ánh xạ các View hiển thị chi tiết
        trangchu = findViewById(R.id.Trangchu)
        quaylai = findViewById(R.id.img_back)
        maLop = findViewById(R.id.tv_ma_lop)
        tenLop = findViewById(R.id.tv_ten_lop)
        giangVien = findViewById(R.id.tv_giang_vien)
        soLuong = findViewById(R.id.tv_so_luong_sv)
        hocky = findViewById(R.id.tv_hoc_ky)

        // Ánh xạ các View cho chức năng chỉnh sửa
        btnEditLopHoc = findViewById(R.id.btn_edit_lophoc)
        llThongTinChiTiet = findViewById(R.id.ll_thong_tin_chi_tiet)
        llFormChinhSua = findViewById(R.id.ll_form_chinh_sua)
        btnLuu = findViewById(R.id.btn_Luu)
        btnHuy = findViewById(R.id.btn_Huy)

        // Ánh xạ các trường nhập liệu
        edtTenLop = findViewById(R.id.edt_ten_lop)
        edtHocKy = findViewById(R.id.edt_hoc_ky)
        edtNamHoc = findViewById(R.id.edt_nam_hoc)
        edtGiangVien = findViewById(R.id.edt_giang_vien)
    }

    private fun comback(){
        quaylai.setOnClickListener {
            finish()
        }
        trangchu.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun setupEditFunctionality() {
        // Xử lý khi nhấn nút SỬA
        btnEditLopHoc.setOnClickListener {
            val maLopGiangDay = intent.getStringExtra(DanhSachLopHoc.MA_LOP_DUOC_CHON)

            // 1. Lấy dữ liệu lớp học để điền vào form
            if (maLopGiangDay != null) {
                val lopHocDetail = dbLopHoc.getLopHocByMaLop(maLopGiangDay)
                if (lopHocDetail != null) {
                    edtTenLop.setText(lopHocDetail.tenLop)
                    edtHocKy.setText(lopHocDetail.hocKy.toString())
                    edtNamHoc.setText(lopHocDetail.namHoc)
                    edtGiangVien.setText(lopHocDetail.tenGV)
                }
            }

            // 2. Chuyển đổi trạng thái hiển thị
            llThongTinChiTiet.visibility = View.GONE
            llFormChinhSua.visibility = View.VISIBLE

            Toast.makeText(this, "Đang ở chế độ chỉnh sửa", Toast.LENGTH_SHORT).show()
        }

        // Xử lý khi nhấn nút HỦY
        btnHuy.setOnClickListener {
            // Chuyển đổi trạng thái hiển thị: Hiện chi tiết, ẩn form
            llThongTinChiTiet.visibility = View.VISIBLE
            llFormChinhSua.visibility = View.GONE
            Toast.makeText(this, "Đã hủy chỉnh sửa", Toast.LENGTH_SHORT).show()
        }

        // Xử lý khi nhấn nút LƯU
        btnLuu.setOnClickListener {
            // TODO: Triển khai logic lấy dữ liệu từ EditText và gọi hàm update vào DB
            Toast.makeText(this, "Đang thực hiện Lưu dữ liệu", Toast.LENGTH_SHORT).show()

            // Sau khi lưu thành công, bạn nên:
            // 1. Cập nhật lại TextView (loadChiTietLopHoc)
            // 2. Ẩn form, hiện chi tiết
            llThongTinChiTiet.visibility = View.VISIBLE
            llFormChinhSua.visibility = View.GONE
        }
    }

    private fun loadChiTietLopHoc(maLopGiangDay: String) {
        val lopHocDetail: LopHocModel? = dbLopHoc.getLopHocByMaLop(maLopGiangDay)

        if(lopHocDetail != null){
            maLop.text = lopHocDetail.maLop
            tenLop.text = lopHocDetail.tenLop
            val hocKyNamHoc = "HK${lopHocDetail.hocKy} ${lopHocDetail.namHoc}"
            hocky.text =  hocKyNamHoc
            giangVien.text = lopHocDetail.tenGV

            Toast.makeText(this, "Đang xem chi tiết lớp: ${lopHocDetail.maLop}", Toast.LENGTH_SHORT).show()
        }else {
            Toast.makeText(this, "Không tìm thấy dữ liệu lớp $maLopGiangDay.", Toast.LENGTH_SHORT).show()
        }
    }
}
package com.example.baitaplon_ptuddd.QuanLyGiaoVien
import Database.QuanLyGiaoVien.ChiTietGiaoVien
import Database.QuanLyGiaoVien.ChiTietGiaoVien.GiaoVienDetail
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.baitaplon_ptuddd.MainActivity
import com.example.baitaplon_ptuddd.R
class ChiTietGiaoVien : AppCompatActivity() {

    private lateinit var trangchu: ImageView
    private lateinit var quaylai : ImageView
    private lateinit var tvTitleName: TextView
    private lateinit var gvDetailManager: ChiTietGiaoVien // Manager DB
    private var maGiaoVien: String? = null // Biến để lưu trữ MaGV nhận được
    private var originalDetail: GiaoVienDetail? = null // Lưu trữ dữ liệu gốc để hủy bỏ

    // Thông tin cơ bản
    private lateinit var anhDaiDien: ImageView
    private lateinit var tvMaGV: TextView
    private lateinit var tvHoTen: TextView
    private lateinit var tvTenKhoa: TextView

    // Thông tin chi tiết (dùng EditText để có thể chỉnh sửa)
    private lateinit var etSoLopDay: EditText
    private lateinit var etNgaySinh: EditText
    private lateinit var etGioiTinh: EditText
    private lateinit var etSDT: EditText
    private lateinit var etEmail: EditText
    private lateinit var etTrinhDo: EditText
    private lateinit var etChuyenNganh: EditText
    private lateinit var etNgayVaoLam: EditText

    // Nút điều khiển
    private lateinit var btnChinhSua: Button
    private lateinit var btnCapNhat: Button
    private lateinit var btnHuyBo: Button

    private val TAG = "ChiTietGVActivity"

    companion object{
        const val Ten_Giao_vien_Duoc_Chon = "ten_giao_vien"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.quanlygiaovien_chitietgiaovien)
            gvDetailManager = ChiTietGiaoVien(this) // Khởi tạo DB manager

            val tenGVDuocChon = intent.getStringExtra(Ten_Giao_vien_Duoc_Chon)

            // Trích xuất MaGV: Ví dụ chuỗi là "GV001 - Nguyễn Văn A - Khoa CNTT"
            // Ta lấy phần đầu tiên trước dấu " - "
            maGiaoVien = tenGVDuocChon?.split(" - ")?.getOrNull(0)

            if (maGiaoVien.isNullOrEmpty()) {
                Toast.makeText(this, "Không tìm thấy Mã Giáo Viên.", Toast.LENGTH_LONG).show()
                finish()
                return
            }
            Log.d(TAG, "Mã GV nhận được: $maGiaoVien")

            viewmap()
            setupListeners()
            LoadGiaoVienData(maGiaoVien!!)

        } catch (e: Exception) {
            Log.e(TAG, "Lỗi nghiêm trọng trong onCreate: ${e.message}", e)
            Toast.makeText(this, "Lỗi khởi tạo màn hình chi tiết.", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun viewmap(){
        trangchu = findViewById(R.id.Home)
        quaylai = findViewById(R.id.QuayLai_ChiTietGV)
        tvTitleName = findViewById(R.id.TenGiaoVien)

        // Thông tin cơ bản
        anhDaiDien = findViewById(R.id.AnhDaiDien)
        tvMaGV = findViewById(R.id.tv_MaGV)
        tvHoTen = findViewById(R.id.tv_HoTen)
        tvTenKhoa = findViewById(R.id.tv_TenKhoa)

        // Thông tin chi tiết
        etSoLopDay = findViewById(R.id.et_SoLopDay)
        etNgaySinh = findViewById(R.id.et_NgaySinh)
        etGioiTinh = findViewById(R.id.et_GioiTinh)
        etSDT = findViewById(R.id.et_SDT)
        etEmail = findViewById(R.id.et_Email)
        etTrinhDo = findViewById(R.id.et_TrinhDo)
        etChuyenNganh = findViewById(R.id.et_ChuyenNganh)
        etNgayVaoLam = findViewById(R.id.et_NgayVaoLam)

        // Nút điều khiển
        btnChinhSua = findViewById(R.id.btn_ChinhSua)
        btnCapNhat = findViewById(R.id.btn_CapNhat)
        btnHuyBo = findViewById(R.id.btn_HuyBo)

        // Thiết lập ban đầu: Không cho phép chỉnh sửa
        setEditMode(false)
    }

    private fun setupListeners(){
        trangchu.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java )
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            finish()
        }
        quaylai.setOnClickListener { finish() }

        btnChinhSua.setOnClickListener {
            originalDetail = getCurrentDataFromFields() // Lưu lại trạng thái gốc
            setEditMode(true)
        }

        btnHuyBo.setOnClickListener {
            // Khôi phục dữ liệu gốc và tắt chế độ chỉnh sửa
            originalDetail?.let { restoreData(it) }
            setEditMode(false)
        }

        btnCapNhat.setOnClickListener {
            handleUpdate()
        }
    }

    private fun setEditMode(isEditing: Boolean) {
        // etSoLopDay và etNgayVaoLam (thường là trường tĩnh) không cho sửa
        // etSoLopDay.isEnabled = isEditing // Số lớp đang dạy thường tính toán, không sửa
        // etNgayVaoLam.isEnabled = false // Ngày vào làm thường không sửa

        // Chỉ cho phép sửa các trường sau:
        etNgaySinh.isEnabled = isEditing
        etGioiTinh.isEnabled = isEditing
        etSDT.isEnabled = isEditing
        etEmail.isEnabled = isEditing
        etTrinhDo.isEnabled = isEditing
        etChuyenNganh.isEnabled = isEditing

        // Ẩn/Hiện nút
        btnChinhSua.visibility = if (isEditing) View.GONE else View.VISIBLE
        btnCapNhat.visibility = if (isEditing) View.VISIBLE else View.GONE
        btnHuyBo.visibility = if (isEditing) View.VISIBLE else View.GONE

        // Thay đổi background/focus để dễ nhận biết (Tùy chọn)
        // Ví dụ: Đặt background cho EditText khi chỉnh sửa
        val editableBackground = if (isEditing) R.drawable.edittext_border else android.R.color.transparent
        etNgaySinh.setBackgroundResource(editableBackground)
        etGioiTinh.setBackgroundResource(editableBackground)
        etSDT.setBackgroundResource(editableBackground)
        etEmail.setBackgroundResource(editableBackground)
        etTrinhDo.setBackgroundResource(editableBackground)
        etChuyenNganh.setBackgroundResource(editableBackground)
    }

    // Đọc dữ liệu từ DB và hiển thị lên giao diện
    private fun LoadGiaoVienData(maGV :String){
        val detail: GiaoVienDetail? = try{
            // Sử dụng MaGV để truy vấn
            gvDetailManager.getChiTietGiaoVien(maGV)
        }catch (e: Exception){
            Log.e(TAG, "Lỗi đọc chi tiết giáo viên: ${e.message}", e)
            null
        }

        if(detail != null){
            originalDetail = detail
            tvTitleName.text = detail.HoTen // Đặt tên trên header
            restoreData(detail) // Hiển thị dữ liệu
        } else {
            Toast.makeText(this, "Không tìm thấy dữ liệu cho giáo viên $maGV.", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    // Hiển thị dữ liệu từ GiaoVienDetail lên các View
    private fun restoreData(detail: GiaoVienDetail) {
        // Thông tin cơ bản (Header)
        tvMaGV.text = detail.MaGV
        tvHoTen.text = detail.HoTen
        tvTenKhoa.text = detail.TenKhoa

        // Thông tin chi tiết
        etSoLopDay.setText(detail.SoLopDay)
        etNgaySinh.setText(detail.NgaySinh)
        etGioiTinh.setText(detail.GioiTinh)
        etSDT.setText(detail.SDT)
        etEmail.setText(detail.Email)
        etTrinhDo.setText(detail.TrinhDoHocVan)
        etChuyenNganh.setText(detail.ChuyenNganh)
        etNgayVaoLam.setText(detail.NgayVaoLam)
    }

    // Lấy dữ liệu hiện tại từ các trường EditText để lưu/cập nhật
    private fun getCurrentDataFromFields(): GiaoVienDetail {
        return GiaoVienDetail().apply {
            MaGV = maGiaoVien ?: ""
            HoTen = tvHoTen.text.toString() // Tên không sửa trên màn này, lấy từ TextView
            TenKhoa = tvTenKhoa.text.toString() // Khoa không sửa, lấy từ TextView

            // Lấy các trường có thể sửa
            SoLopDay = etSoLopDay.text.toString()
            NgaySinh = etNgaySinh.text.toString()
            GioiTinh = etGioiTinh.text.toString()
            SDT = etSDT.text.toString()
            Email = etEmail.text.toString()
            TrinhDoHocVan = etTrinhDo.text.toString()
            ChuyenNganh = etChuyenNganh.text.toString()
            NgayVaoLam = etNgayVaoLam.text.toString()
        }
    }

    // Xử lý logic cập nhật dữ liệu
    private fun handleUpdate() {
        val updatedDetail = getCurrentDataFromFields()

        if (updatedDetail.HoTen.isNullOrEmpty() || updatedDetail.MaGV.isNullOrEmpty()) {
            Toast.makeText(this, "Thông tin Họ Tên hoặc Mã GV không được để trống.", Toast.LENGTH_LONG).show()
            return
        }

        val success = gvDetailManager.updateGiaoVien(updatedDetail)

        if (success) {
            Toast.makeText(this, "Cập nhật thông tin Giáo viên thành công!", Toast.LENGTH_SHORT).show()
            // Sau khi cập nhật thành công, lưu lại dữ liệu mới làm gốc và tắt chế độ sửa
            originalDetail = updatedDetail
            setEditMode(false)
        } else {
            Toast.makeText(this, "Cập nhật thất bại. Vui lòng kiểm tra lại.", Toast.LENGTH_LONG).show()
        }
    }

}
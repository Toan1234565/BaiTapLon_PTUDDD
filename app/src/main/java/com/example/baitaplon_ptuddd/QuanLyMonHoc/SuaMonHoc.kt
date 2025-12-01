package com.example.baitaplon_ptuddd.QuanLyMonHoc

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.baitaplon_ptuddd.R
import com.example.baitaplon_ptuddd.models.MonHoc // Cần import MonHoc data class
import Database.QuanLyMonHoc.DanhSachMonHoc as MonHocDB

class SuaMonHoc : AppCompatActivity() {

    private lateinit var monHocDB: MonHocDB
    private var maMonHoc: String? = null
    private var currentMonHoc: MonHoc? = null
    private var isEditMode: Boolean = false

    // UI elements (Giữ nguyên)
    private lateinit var tvTitle: TextView
    private lateinit var btnEdit: ImageView
    private lateinit var btnBack: ImageView

    // TextViews (Chỉ hiển thị)
    private lateinit var tvMaMonHoc: TextView
    // etTenNganh đã thay thế tvTenNganh cũ

    // EditTexts (Có thể sửa)
    private lateinit var etTenMonHoc: EditText
    private lateinit var etSoTinChi: EditText
    private lateinit var etMoTa: EditText
    private lateinit var etThongTinChiTiet: EditText
    private lateinit var etTenNganh: EditText // Ánh xạ từ ID tv_ten_nganh trong XML


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.quanlymonhoc_chitietmonhoc)

        monHocDB = MonHocDB(this)

        // Lấy Mã Môn Học khi đi từ màn hình Danh sách
        maMonHoc = intent.getStringExtra("MA_MON_HOC")

        // Hoặc lấy Object nếu Activity này được gọi từ chính nó sau khi Sửa (chỉ là ví dụ)
        if (maMonHoc == null) {
            val monHocObj = intent.getSerializableExtra("MON_HOC_OBJ") as? MonHoc
            maMonHoc = monHocObj?.maMonHoc
        }

        viewMap()

        // Khởi tạo trạng thái chi tiết (Detail Mode)
        toggleEditMode(false)

        if (maMonHoc != null) {
            loadChiTietMonHoc(maMonHoc!!)
            setupEditButton()
        } else {
            Toast.makeText(this, "Không tìm thấy Mã Môn Học.", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun viewMap() {
        tvTitle = findViewById(R.id.tv_title_mon_hoc)
        btnEdit = findViewById(R.id.btn_edit_mon_hoc)
        btnBack = findViewById(R.id.btn_back)

        // Text Views (Chỉ hiển thị)
        tvMaMonHoc = findViewById(R.id.tv_ma_mon_hoc)

        // EditTexts (Sử dụng ID của TextView/EditText trong XML)
        etTenMonHoc = findViewById(R.id.tv_ten_mon_hoc)
        etSoTinChi = findViewById(R.id.tv_so_tin_chi)
        etMoTa = findViewById(R.id.tv_mo_ta)
        etThongTinChiTiet = findViewById(R.id.tv_thong_tin_chi_tiet)
        etTenNganh = findViewById(R.id.tv_ten_nganh)

        btnBack.setOnClickListener {
            // Nếu đang sửa, hỏi người dùng có muốn thoát không
            if (isEditMode) {
                Toast.makeText(this, "Vui lòng Lưu hoặc Hủy chỉnh sửa trước.", Toast.LENGTH_SHORT).show()
            } else {
                onBackPressed()
            }
        }

        tvTitle.text = "CHI TIẾT MÔN HỌC"
    }

    // Tải dữ liệu từ DB và hiển thị lên UI
    private fun loadChiTietMonHoc(ma: String) {
        currentMonHoc = monHocDB.getMonHocByMaMonHoc(ma)

        if (currentMonHoc != null) {
            tvMaMonHoc.text = currentMonHoc!!.maMonHoc

            // Set giá trị vào EditText
            etTenNganh.setText(currentMonHoc!!.tenNganh) // SỬ DỤNG etTenNganh
            etTenMonHoc.setText(currentMonHoc!!.tenMonHoc)

            // Chuyển SoTinChi từ Int (hoặc String) trong model sang String cho EditText
            // Giả định model.MonHoc có trường soTinChi là String
            etSoTinChi.setText(currentMonHoc!!.soTinChi)

            etMoTa.setText(currentMonHoc!!.moTaTomTat ?: "(Chưa có mô tả tóm tắt)")
            etThongTinChiTiet.setText(currentMonHoc!!.thongTinChiTiet ?: "(Chưa có thông tin chi tiết)")

            // Ẩn Mã chi tiết nếu không cần thiết
            findViewById<TextView>(R.id.tv_ma_chi_tiet).visibility = View.GONE

        } else {
            Toast.makeText(this, "Không thể tải chi tiết môn học.", Toast.LENGTH_SHORT).show()
            Log.e("ChiTietMH", "Không tìm thấy dữ liệu cho Mã: $ma")
            finish()
        }
    }

    // Thiết lập nút SỬA/LƯU
    private fun setupEditButton() {
        btnEdit.setOnClickListener {
            if (isEditMode) {
                // Đang ở chế độ SỬA -> Thực hiện LƯU
                if (saveMonHoc()) {
                    toggleEditMode(false) // Chuyển về chế độ Chi tiết
                }
            } else {
                // Đang ở chế độ CHI TIẾT -> Chuyển sang SỬA
                toggleEditMode(true)
            }
        }
    }

    // Phương thức chuyển đổi giao diện và trạng thái chỉnh sửa
    private fun toggleEditMode(enable: Boolean) {
        isEditMode = enable

        // THÊM etTenNganh vào danh sách các trường có thể chỉnh sửa
        val editableFields = listOf(etTenMonHoc, etSoTinChi, etMoTa, etThongTinChiTiet, etTenNganh)

        for (field in editableFields) {
            field.isEnabled = enable
            field.isFocusable = enable
            field.isFocusableInTouchMode = enable

            // Đặt background tùy thuộc vào chế độ (để dễ nhận biết)
            if (enable) {
                field.setBackgroundResource(R.drawable.edittext_border) // Giả định có drawable border
            } else {
                field.background = null // Xóa border để trông giống TextView
            }
        }

        // Cập nhật nút Edit/Save
        if (enable) {
            btnEdit.setImageResource(R.drawable.download) // Giả định icon save đã có
            tvTitle.text = "SỬA MÔN HỌC"
            Toast.makeText(this, "Đã bật chế độ SỬA. Nhấn nút Lưu để hoàn tất.", Toast.LENGTH_LONG).show()
        } else {
            btnEdit.setImageResource(R.drawable.baseline_mode_edit_24) // Icon edit
            tvTitle.text = "CHI TIẾT MÔN HỌC"
            // Tắt focus sau khi lưu
            currentFocus?.clearFocus()
        }
    }

    // Logic lưu dữ liệu vào Database
    private fun saveMonHoc(): Boolean {
        if (currentMonHoc == null) return false

        val newTen = etTenMonHoc.text.toString().trim()
        val newTinChiStr = etSoTinChi.text.toString().trim()
        val newMoTa = etMoTa.text.toString().trim()
        val newChiTiet = etThongTinChiTiet.text.toString().trim()
        val newTenNganh = etTenNganh.text.toString().trim() // LẤY TÊN NGÀNH MỚI

        val newTinChi = newTinChiStr.toIntOrNull()

        if (newTen.isEmpty() || newTinChi == null || newTenNganh.isEmpty()) {
            Toast.makeText(this, "Tên, Số Tín chỉ và Ngành học không được để trống.", Toast.LENGTH_SHORT).show()
            return false
        }

        // BƯỚC QUAN TRỌNG: Lấy MaNganh từ TenNganh
        // Hàm này giả định đã có trong DanhSachMonHoc.java và trả về MaNganh
        val newMaNganh = monHocDB.getMaNganhFromTenNganh(newTenNganh)
        if (newMaNganh.isEmpty()) {
            Toast.makeText(this, "Tên Ngành '$newTenNganh' không tồn tại trong CSDL. Vui lòng kiểm tra lại.", Toast.LENGTH_LONG).show()
            return false
        }


        // GỌI DB HELPER CẬP NHẬT
        // PHẢI CHẮC CHẮN updateMonHoc nhận MaNganh (String) ở vị trí thứ 4.
        val success = monHocDB.updateMonHoc(
            currentMonHoc!!.maMonHoc,
            newTen,
            newTinChi,
            newMaNganh, // TRUYỀN MA NGÀNH MỚI
            newMoTa,
            newChiTiet
        )

        if (success) {
            Toast.makeText(this, "Cập nhật môn học thành công!", Toast.LENGTH_SHORT).show()
            // Tải lại dữ liệu mới sau khi lưu thành công
            loadChiTietMonHoc(currentMonHoc!!.maMonHoc)
        } else {
            Toast.makeText(this, "Cập nhật thất bại. Vui lòng kiểm tra Log.", Toast.LENGTH_SHORT).show()
        }
        return success
    }


    // Khi quay lại màn hình chi tiết (từ màn hình Sửa - nếu có Activity trung gian), cần refresh
    override fun onResume() {
        super.onResume()
        if (maMonHoc != null && !isEditMode) {
            loadChiTietMonHoc(maMonHoc!!)
        }
    }
}
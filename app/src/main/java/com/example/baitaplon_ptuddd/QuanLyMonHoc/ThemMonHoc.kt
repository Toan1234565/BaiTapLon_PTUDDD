package com.example.baitaplon_ptuddd.QuanLyMonHoc

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.baitaplon_ptuddd.R
import Database.QuanLyMonHoc.ThemMonHoc as ThemMonHocDB

class ThemMonHoc : AppCompatActivity() {
    private lateinit var maMon: EditText
    private lateinit var tenMonHoc: EditText
    private lateinit var soTinChi: EditText
    private lateinit var maNganhSpinner: Spinner // Đổi tên cho rõ ràng hơn
    private lateinit var moTa: EditText
    private lateinit var maChiTiet: EditText
    private lateinit var thongTin: EditText
    private lateinit var button_luu: Button

    private lateinit var dbHelper: ThemMonHocDB
    private var selectedTenNganh: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.quanlymonhoc_themmonhoc)

        // Khởi tạo dbHelper trước khi sử dụng
        dbHelper = ThemMonHocDB(this)

        viewmap()
        loadNganhData()
        luuMonHoc()
        back()
    }

    private fun viewmap(){
        maMon = findViewById(R.id.et_ma_mon_hoc)
        tenMonHoc = findViewById(R.id.et_ten_mon_hoc)
        soTinChi = findViewById(R.id.et_so_tin_chi)
        maNganhSpinner = findViewById(R.id.spinner_ma_nganh) // Gán vào Spinner
        moTa = findViewById(R.id.et_mo_ta)
        maChiTiet = findViewById(R.id.et_ma_chi_tiet)
        thongTin = findViewById(R.id.et_thong_tin_chi_tiet)
        button_luu = findViewById(R.id.btn_luu_mon_hoc)
    }

    private fun back(){
        findViewById<View>(R.id.btn_back).setOnClickListener {
            // Chuyển hướng về Activity DanhSachMonHoc
            val chuyeniten = Intent(this, DanhSachMonHoc::class.java)
            startActivity(chuyeniten)
            finish()
        }
    }

    private fun loadNganhData(){
        // Gọi phương thức mới để lấy TÊN NGÀNH
        val tenNganhList = dbHelper.getAllTenNganh()

        if(tenNganhList.isEmpty()){
            Toast.makeText(this, "Không tìm thấy Tên Ngành nào trong CSDL.", Toast.LENGTH_LONG).show()
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, tenNganhList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        maNganhSpinner.adapter = adapter

        maNganhSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // LƯU TRỮ TÊN NGÀNH ĐÃ CHỌN
                selectedTenNganh = tenNganhList[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedTenNganh = tenNganhList.firstOrNull() ?: ""
            }
        }
        // Khởi tạo biến lưu trữ Tên ngành ban đầu
        selectedTenNganh = tenNganhList.firstOrNull() ?: ""
    }

    private fun luuMonHoc() {
        button_luu.setOnClickListener {
            val sMaMon = maMon.text.toString().trim()
            val sTenMon = tenMonHoc.text.toString().trim()
            val sSoTinChi = soTinChi.text.toString().trim()
            val sMoTa = moTa.text.toString().trim()
            val sMaChiTiet = maChiTiet.text.toString().trim()
            val sThongTin = thongTin.text.toString().trim()

            // 1. CHUYỂN TÊN NGÀNH THÀNH MÃ NGÀNH (Dùng cho việc lưu)
            val sMaNganhToSave = dbHelper.getMaNganhFromTenNganh(selectedTenNganh)

            // 1. KIỂM TRA DỮ LIỆU BẮT BUỘC

            if (sMaMon.isEmpty() || sTenMon.isEmpty() || sSoTinChi.isEmpty() || sMaNganhToSave.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ Mã Môn, Tên Môn, Số Tín Chỉ và chọn Ngành hợp lệ.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val tinChiInt = sSoTinChi.toIntOrNull()
            if (tinChiInt == null || tinChiInt <= 0) {
                Toast.makeText(this, "Số Tín chỉ phải là số nguyên dương.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }


            // 2. LƯU VÀO DATABASE
            val db = dbHelper.getWritableDatabase()
            db.beginTransaction()
            var monHocSuccess = false
            var chiTietSuccess = true

            try {
                // 2a. Chèn MON_HOC, sử dụng Mã Ngành đã tìm thấy
                monHocSuccess = dbHelper.insertMonHoc(sMaMon, sTenMon, tinChiInt, sMoTa, sMaNganhToSave)

                if (monHocSuccess) {
                    // 2b. Chèn CHI_TIET_MON_HOC (nếu có dữ liệu)
                    if (sMaChiTiet.isNotEmpty() && sThongTin.isNotEmpty()) {
                        chiTietSuccess = dbHelper.insertChiTietMonHoc(sMaChiTiet, sMaMon, sThongTin)
                    }

                    if (chiTietSuccess) {
                        db.setTransactionSuccessful()
                        Toast.makeText(this, "Thêm Môn học thành công!", Toast.LENGTH_SHORT).show()

                        val intent = Intent(this, DanhSachMonHoc::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this, "Lỗi khi thêm Chi tiết Môn học.", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Toast.makeText(this, "Lỗi khi thêm Môn học. Mã Môn học có thể đã tồn tại.", Toast.LENGTH_LONG).show()
                }

            } catch (e: Exception) {
                Log.e("ThemMonHoc", "Lỗi Transaction: ${e.message}")
                Toast.makeText(this, "Lỗi hệ thống: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                db.endTransaction()
            }
        }
    }
}
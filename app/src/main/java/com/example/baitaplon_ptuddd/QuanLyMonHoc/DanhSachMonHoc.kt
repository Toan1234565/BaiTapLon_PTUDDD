package com.example.baitaplon_ptuddd.QuanLyMonHoc

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.ListView
import android.widget.SearchView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.baitaplon_ptuddd.QuanLyGiaoVien.ThemGiangVien
import com.example.baitaplon_ptuddd.R
import Database.QuanLyMonHoc.DanhSachMonHoc as MonHocDB

class DanhSachMonHoc : AppCompatActivity() {

    // Khai báo các biến UI
    private lateinit var lvMonHoc: ListView
    private lateinit var spinnerNganh: Spinner
    private lateinit var searchView: SearchView
    private lateinit var tvTongMonHoc: TextView
    private lateinit var monHocDB: MonHocDB
    private lateinit var themMonHoc: ImageView

    // Biến lưu trạng thái lọc
    private var selectedMaNganh: String? = "" // Mã ngành đang được chọn để lọc
    private var currentSearchQuery: String? = "" // Chuỗi tìm kiếm hiện tại
    private var monHocMaList: List<String> = listOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.quanlymonhoc_danhsachmonhoc)

        // 1. Khởi tạo Database và ánh xạ View
       viewmap()

        // 2. Thiết lập Spinner (Lọc theo Ngành)
        setupSpinner()

        // 3. Thiết lập SearchView (Tìm kiếm)
        setupSearchView()

        // 4. Tải dữ liệu ban đầu
        loadMonHocData()

        // 5. Xử lý nút Back (Tùy chọn)
        findViewById<View>(R.id.btn_back).setOnClickListener {
            onBackPressed()
        }
        // chuyen sang tab them mon hoc
        AddMonHoc()
        setupListViewClick()
    }
    private fun viewmap(){
        monHocDB = MonHocDB(this)
        lvMonHoc = findViewById(R.id.list_mon_hoc)
        spinnerNganh = findViewById(R.id.LocTheoNganh)
        searchView = findViewById(R.id.my_search_view)
        tvTongMonHoc = findViewById(R.id.TongMonHoc)
        themMonHoc = findViewById(R.id.btn_add_monhoc)
    }
    // --- Phương thức thiết lập Spinner Lọc theo Ngành ---
    private fun setupSpinner() {
        val nganhNames = monHocDB.getAllNganhNames()
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, nganhNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerNganh.adapter = adapter

        spinnerNganh.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedTenNganh = parent?.getItemAtPosition(position).toString()

                // Lấy Mã Ngành (nếu là "Tất cả Ngành" thì MaNganh = "")
                selectedMaNganh = monHocDB.getMaNganhFromTenNganh(selectedTenNganh)

                Log.d("MonHocFilter", "Lọc theo Ngành: $selectedTenNganh (Mã: $selectedMaNganh)")
                loadMonHocData() // Tải lại dữ liệu khi ngành thay đổi
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Không cần làm gì
            }
        }
    }

    // --- Phương thức thiết lập SearchView ---
    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                currentSearchQuery = query
                loadMonHocData()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                currentSearchQuery = newText
                loadMonHocData() // Tải lại dữ liệu mỗi khi văn bản thay đổi (Live search)
                return true
            }
        })
    }

    // --- Phương thức tải và hiển thị dữ liệu Môn Học ---
    private fun loadMonHocData() {
        // Lấy danh sách môn học đã được lọc và tìm kiếm
        val monHocList = monHocDB.getAllMonHocDetails(selectedMaNganh, currentSearchQuery)
        monHocMaList = monHocList.map { info ->
            info.split("\n")[0].replace("Mã: ", "").trim()
        }
        // Hiển thị dữ liệu lên ListView
        val adapter = ArrayAdapter(this, R.layout.quanlymonhoc_list_item_monhoc_detail, R.id.tv_monhoc_info, monHocList)
        lvMonHoc.adapter = adapter

        // Cập nhật TextView tổng số môn học
        tvTongMonHoc.text = "Tổng số môn học: ${monHocList.size}"
        Log.d("MonHocData", "Đã tải ${monHocList.size} môn học.")


    }
    // --- Phương thức xử lý sự kiện click ListView
    private fun setupListViewClick() {
        lvMonHoc.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
            if (position >= 0 && position < monHocMaList.size) {
                val maMonHoc = monHocMaList[position]
                val intent = Intent(this, SuaMonHoc::class.java).apply {
                    putExtra("MA_MON_HOC", maMonHoc)
                }
                startActivity(intent)
            }
        }
    }
    public fun AddMonHoc(){
        themMonHoc.setOnClickListener {
            val chuyenintent = Intent(this, ThemMonHoc::class.java)
            startActivity(chuyenintent)
            finish()
        }
    }
}
package com.example.baitaplon_ptuddd.QuanLySinhVien

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.widget.ArrayAdapter
import android.widget.SearchView
import android.widget.ListView
import com.example.baitaplon_ptuddd.R
import Database.QuanLySinhVien.SinhVien
import android.content.Intent
import android.widget.AdapterView
import android.widget.ImageView
import androidx.core.view.size
import com.example.baitaplon_ptuddd.MainActivity

class QuanLySinhVien123 : AppCompatActivity() {

    private lateinit var sinhVienManager: SinhVien
    private lateinit var tvMaLop: TextView
    private lateinit var tvTenLop: TextView
    private lateinit var tvSoLuong: TextView
    private lateinit var listViewSinhVien: ListView
    private lateinit var searchView: SearchView
    private lateinit var imgThoat : ImageView

    private var tenLopHienTai: String? = null
    private var danhSachGoc: List<SinhVien.SinhVienInfo> = emptyList()
    private lateinit var adapter: ArrayAdapter<SinhVien.SinhVienInfo>

    companion object {
        const val EXTRA_TEN_LOP = "extra_ten_lop_chon"
        const val MA_SINH_VIEN_CHON_KEY = "ma_sinh_vien_duoc_chon"
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dùng layout đã định nghĩa cho danh sách sinh viên
        setContentView(R.layout.quanlysinhvien_sinhvien)

        // Khởi tạo Manager
        sinhVienManager = SinhVien(this)

        mapView()

        // Nhận dữ liệu từ tên lớp
        tenLopHienTai = intent.getStringExtra(EXTRA_TEN_LOP)

        if(tenLopHienTai != null){
            tvTenLop.text = tenLopHienTai
            LoadDanhSachSinhVien(tenLopHienTai!!)
        } else {
            Toast.makeText(this, "Lỗi: Không nhận được thông tin Lớp học.", Toast.LENGTH_LONG).show()
            finish()
        }
        setupSearchView()
        setupListViewClickListener()
        // 4. Xử lý nút Home
        val buttonHome = findViewById<ImageView>(R.id.Home)
        buttonHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
       imgThoat.setOnClickListener {
           finish()
       }
    }

    private fun mapView(){
        tvMaLop = findViewById(R.id.MaLop)
        tvTenLop = findViewById(R.id.TenLop)
        tvSoLuong = findViewById(R.id.SoLuong)
        listViewSinhVien = findViewById(R.id.list_sinh_vien)
        searchView = findViewById(R.id.my_search_view)
        imgThoat = findViewById(R.id.ThoatSinhVien)
    }

    private fun LoadDanhSachSinhVien(tenLop: String){ // Đổi tên tham số thành tenLop

        // Lấy thông tin Mã Lớp và Số lượng
        val lopInfo = sinhVienManager.getLopInfo(tenLop)
        val maLop = lopInfo[0] as String
        val soLuong = lopInfo[1] as Int

        tvMaLop.text = maLop
        tvSoLuong.text = soLuong.toString()

        // Lấy danh sách sinh viên
        danhSachGoc = try{

            sinhVienManager.getSinhVienByTenLop(tenLop)
        } catch (e: Exception) {
            Log.e("DanhSachSV", "Lỗi tải SV: ${e.message}")
            Toast.makeText(this, "Lỗi tải dữ liệu sinh viên.", Toast.LENGTH_LONG).show()
            emptyList()
        }

        // Thiết lập adapter
        adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            danhSachGoc
        )
        listViewSinhVien.adapter = adapter
    }
    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                adapter.filter.filter(query)
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                adapter.filter.filter(newText)
                return false
            }
        })
    }

    private fun setupListViewClickListener() {
        listViewSinhVien.setOnItemClickListener { parent, view, position, id ->
            if(position >= 0 && position < danhSachGoc.size){
                val itemDuocChon = danhSachGoc[position]

                // SỬA LỖI TRÙNG TÊN: Dùng Alias ChiTietSVActivity::class.java
                // Trong setupListViewClickListener (Dòng 145)
                val chuyenIntent = Intent(this, com.example.baitaplon_ptuddd.QuanLySinhVien.ChiTietSinhVien::class.java)

                val maSinhVien = itemDuocChon.maSV

                // SỬA: Dùng hằng số mới (MA_SINH_VIEN_CHON_KEY)
                chuyenIntent.putExtra(MA_SINH_VIEN_CHON_KEY, maSinhVien)

                Toast.makeText(this, "Đã chọn sinh viên: ${itemDuocChon.maSV}", Toast.LENGTH_SHORT).show()
                startActivity(chuyenIntent)
            }
        }
    }
}
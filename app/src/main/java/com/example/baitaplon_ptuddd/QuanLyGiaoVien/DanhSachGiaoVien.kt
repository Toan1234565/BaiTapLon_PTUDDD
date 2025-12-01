package com.example.baitaplon_ptuddd.QuanLyGiaoVien

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.ListView
import com.example.baitaplon_ptuddd.MainActivity
import com.example.baitaplon_ptuddd.R
import Database.QuanLyGiaoVien.GiaoVien
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import java.util.ArrayList
import kotlin.math.log
import Database.QuanLySinhVien.CacKhoa
import android.content.Intent
import android.widget.AdapterView
import com.example.baitaplon_ptuddd.QuanLySinhVien.QuanLyCacKhoa.Companion.EXTRA_TEN_KHOA
import com.example.baitaplon_ptuddd.QuanLySinhVien.QuanLyLopHocChinhQuy
import Database.QuanLyGiaoVien.ChiTietGiaoVien
import android.app.AlertDialog
import android.widget.Button
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlin.collections.get

class DanhSachGiaoVien : AppCompatActivity() {

   private lateinit var TrangChu: ImageView
   private lateinit var giaovien: GiaoVien
   private  lateinit var  chiTietGV: ChiTietGiaoVien
   private lateinit var danhSachGV: ListView
   private lateinit var menu:ImageView

   private lateinit var loctheokhoa:Spinner
    private lateinit var addGiaoVien: FloatingActionButton

    private var tenKhoaHienTai: String? = "Tất cả khoa"

    private val TAG = "GV_ACTIVITY"
    companion object{
        const val  Ten_Giao_vien_Duoc_Chon = "ten_giao_vien"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            // Đây là bước thường gây lỗi nếu layout bị sai ID hoặc thiếu
            setContentView(R.layout.quanlygiaovien_danhsachgiaovien) // Tên layout mà bạn dùng
            giaovien = GiaoVien(this)
            viewmap()
            TrangChu.setOnClickListener {
                finish()
            }
            AddGiangVien()
            setupKhoaSpinner()

        } catch (e: Exception) {
            // Log lại lỗi nếu Activity crash ngay khi khởi tạo
            Log.e(TAG, "Lỗi nghiêm trọng trong DanhSachGiaoVien onCreate: ${e.message}", e)
            throw e // Hoặc xử lý lỗi an toàn hơn
        }
    }
    private fun viewmap(){
        TrangChu = findViewById(R.id.Trangchu)
        danhSachGV = findViewById(R.id.list_giang_vien)
        menu = findViewById(R.id.Menu)
        loctheokhoa = findViewById(R.id.LocTheoKhoa)
        addGiaoVien = findViewById(R.id.add_giao_vien)
    }
    // code thuc hien hiện thị danh sách ko có trạng thái lọc
//    private  fun HienThiDanhSach(){
//        val danhsachtenGV : List<String> = try{
//            giaovien.getAllGVNames()
//        }catch (e: Exception){
//            Log.e("QuanLyKhoa", "Lỗi đọc dữ liệu từ DB: ${e.message}")
//            Toast.makeText(this, "Lỗi: Không thể tải danh sách giao vien.", Toast.LENGTH_LONG).show()
//            ArrayList() // Trả về danh sách trống nếu có lỗi
//        }
//        if(danhsachtenGV.isNotEmpty()){
//            val adapter = ArrayAdapter(
//                this,
//                android.R.layout.simple_list_item_1,
//                danhsachtenGV
//            )
//            danhSachGV.adapter = adapter
//
//        }else{
//            Toast.makeText(this, "Không tìm thấy dữ liệu giao vien nào.", Toast.LENGTH_LONG).show()
//        }
//    }
    public fun AddGiangVien(){
        addGiaoVien.setOnClickListener {
            val chuyenintent = Intent(this, ThemGiangVien::class.java)
            startActivity(chuyenintent)
            finish()
        }
    }
    public fun LoadGiaoVienByFilters(){
        val danhsachtenGV:List<String> = try{
            if(tenKhoaHienTai == "Tất cả Khoa"){
                giaovien.getAllGVNames()
            }
            else{
                val makhoa = giaovien.getMaKhoaFromTenKhoa(tenKhoaHienTai)
                if(makhoa.isNotEmpty()){
                    giaovien.getGiaovienByMaKhoa(makhoa)
                }else{
                    ArrayList()
                }
            }
        }catch (e: Exception){
            Log.e(TAG, "Lỗi đọc dữ liệu từ DB (Filter): ${e.message}", e)
            Toast.makeText(this, "Lỗi: Không thể tải danh sách giao viên.", Toast.LENGTH_LONG).show()
            ArrayList()
        }
        if(danhsachtenGV.isNotEmpty()){
            val adapter = GiaoVienAdapter(
                this,
                danhsachtenGV
            ){
                giaoVienInfo->
                handleDeleteGiaoVien(giaoVienInfo)
            }
            danhSachGV.adapter = adapter
        }
        else {
            danhSachGV.adapter = null
            Toast.makeText(this, "Không tìm thấy dữ liệu giáo viên nào.", Toast.LENGTH_LONG).show()
        }
        // 3. Xử lý sự kiện xem chi tiết (chỉ thiết lập khi dữ liệu được tải)
        danhSachGV.setOnItemClickListener { parent, view, position, id ->
            // Đảm bảo danhsachtenGV đã được cập nhật trước đó
            if (position >= 0 && position < danhsachtenGV.size) {
                val itemDuocChon = danhsachtenGV[position] // VD: "GV001 - Nguyễn Văn A - CNTT"
                // Điều hướng sang trang ChiTietGiaoVien
                val chuyenIntent = Intent(this, Class.forName("com.example.baitaplon_ptuddd.QuanLyGiaoVien.ChiTietGiaoVien"))
                chuyenIntent.putExtra(Ten_Giao_vien_Duoc_Chon, itemDuocChon)
                startActivity(chuyenIntent)
                Toast.makeText(this, "Đã chọn giáo viên: $itemDuocChon", Toast.LENGTH_SHORT).show()
            } else {
                Log.w(TAG, "Item click out of bounds: $position")
            }
        }
    }
    private  fun setupKhoaSpinner(){
        val danhsachKhoa :List<String> = try{
            giaovien.getAllKhoaNames();
        }catch (e: Exception){
            Log.e(TAG, "Lỗi tải danh sách Ngành học: ${e.message}")
            ArrayList(listOf("Tất cả Khoa"))
        }
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            danhsachKhoa
        )
        loctheokhoa.adapter = adapter
        tenKhoaHienTai = danhsachKhoa.firstOrNull()?: "Tất cả Khoa"
        loctheokhoa.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                val newTenKhoa = parent.getItemAtPosition(position).toString()
                if (tenKhoaHienTai != newTenKhoa) {
                    tenKhoaHienTai = newTenKhoa
                    Log.d(TAG, "Spinner chọn Khoa: $tenKhoaHienTai")
                    LoadGiaoVienByFilters() // Tải lại danh sách sau khi lọc
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
        LoadGiaoVienByFilters()
    }
    private fun handleDeleteGiaoVien(giaoVienInfo: String) {
        // Trích xuất Mã GV từ chuỗi. Giả định Mã GV là phần tử đầu tiên, cách nhau bởi " - "
        val maGV = giaoVienInfo.split(" - ").getOrNull(0)

        if (maGV.isNullOrEmpty()) {
            Toast.makeText(this, "Không tìm thấy Mã GV để xóa.", Toast.LENGTH_SHORT).show()
            return
        }

        // Hiển thị dialog xác nhận xóa
        AlertDialog.Builder(this)
            .setTitle("Xác nhận xóa Giáo viên")
            .setMessage("Bạn có chắc chắn muốn xóa giáo viên có Mã GV: $maGV không?")
            // Nút Xác nhận
            .setPositiveButton("Có") { dialog, which ->
                // Logic XÓA chỉ chạy khi người dùng nhấn "Có"
                val success = try {
                    chiTietGV.deleteGiaoVien(maGV) // Sửa: Sử dụng đối tượng 'giaovien'
                } catch (e: Exception) {
                    Log.e(TAG, "Lỗi xóa giáo viên $maGV: ${e.message}", e)
                    false
                }

                if (success) {
                    Toast.makeText(this, "Đã xóa giáo viên $maGV thành công.", Toast.LENGTH_SHORT).show()
                    // Cập nhật lại danh sách sau khi xóa thành công
                    LoadGiaoVienByFilters()
                } else {
                    Toast.makeText(this, "Xóa giáo viên $maGV thất bại.", Toast.LENGTH_LONG).show()
                }
            }
            // Nút Hủy bỏ
            .setNegativeButton("Không", null) // Dùng setNegativeButton cho Hủy
            .show()


    }
}

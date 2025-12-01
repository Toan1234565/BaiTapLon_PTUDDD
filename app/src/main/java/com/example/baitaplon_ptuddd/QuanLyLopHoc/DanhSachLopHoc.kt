package com.example.baitaplon_ptuddd.QuanLyLopHoc

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.ImageView
import android.widget.SearchView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.baitaplon_ptuddd.MainActivity
import com.example.baitaplon_ptuddd.R
import com.google.android.material.navigation.NavigationView
import com.google.android.material.bottomnavigation.BottomNavigationView
import Database.DatabaseHelp
import adapters.LopHocAdapter
import android.widget.ArrayAdapter
import android.widget.Spinner
import com.example.baitaplon_ptuddd.models.LopHocModel
import android.widget.AdapterView
import android.view.View
import java.util.Calendar
import com.example.baitaplon_ptuddd.QuanLyLopHoc.ChiTietLopHoc

import Database.QuanLyLopHoc.DanhSachLopHoc as DBLopHoc
import Database.QuanLyGiaoVien.GiaoVien as DBGiaoVien


class DanhSachLopHoc : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener, LopHocAdapter.OnItemClickListener {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var menuButton: ImageView
    private lateinit var textViewTitle: TextView

    private lateinit var bottomNavBar: BottomNavigationView

    private lateinit var searchView: SearchView
    private lateinit var tenKhoa: TextView

    private lateinit var list_danhSach: RecyclerView

    // Khai báo đối tượng Database và Lớp xử lý nghiệp vụ
    private lateinit var dbHelper: DatabaseHelp
    private lateinit var dbLopHoc: DBLopHoc
    private lateinit var dbKhoa: DBGiaoVien

    // Biến lọc cho Học kỳ và Năm học
    private var currentFilterKhoa: String? = "Tất cả"
    private var currentFilterHocKy: String? = "Tất cả"
    private var currentFilterNamHoc: String? = null
    private var currentSearchText: String? = null

    private lateinit var lopHocAdapter: LopHocAdapter

    private val MENU_KHOA_GROUP_ID = R.id.menu_danh_sach_khoa
    private val DYNAMIC_ITEM_START_ID = 1000

    private lateinit var spinner: Spinner

    companion object{
        // Sử dụng hằng số chuẩn để truyền Mã lớp
        const val MA_LOP_DUOC_CHON = "ma_lop_giang_day"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.quanlylophoc_danhsachlophoc)

        // Khởi tạo Database
        dbHelper = DatabaseHelp(this)
        dbLopHoc = DBLopHoc(this)
        dbKhoa = DBGiaoVien(this)

        mapview()

        // Tải năm học gần nhất và thiết lập Spinner trước (đảm bảo lọc ban đầu)
        setupSemesterSpinner()

        // 2. Cấu hình RecyclerView
        list_danhSach.layoutManager = LinearLayoutManager(this)
        lopHocAdapter = LopHocAdapter(emptyList())
        // THÊM: Thiết lập listener cho Adapter
        lopHocAdapter.setOnItemClickListener(this)
        list_danhSach.adapter = lopHocAdapter

        // 3. Thiết lập các thành phần giao diện khác
        setupDrawerLayout()
        setupSearchView()
        setupBottomNavigation()
        loadKhoaMenu()
    }

    private fun mapview(){
        drawerLayout = findViewById(R.id.drawer_layout)
        navigationView = findViewById(R.id.nav_view)
        menuButton = findViewById(R.id.Menu_QuanLyLopHoc)
        textViewTitle = findViewById(R.id.textView_QuanLy)
        spinner = findViewById(R.id.LocHocKy)
        searchView = findViewById(R.id.search_view_lophoc)
        tenKhoa = findViewById(R.id.TenKhoa_lophoc)
        bottomNavBar = findViewById(R.id.bottom_nav_bar)
        list_danhSach = findViewById(R.id.list_lophoc_giangday)
    }

    // tai danh sach khoa
    private fun loadKhoaMenu() {
        val menu = navigationView.menu
        val khoaGroup = menu.findItem(R.id.menu_danh_sach_khoa)?.subMenu

        if (khoaGroup == null) {
            Log.e("Menu", "Không tìm thấy SubMenu với ID: R.id.menu_danh_sach_khoa")
            return
        }

        khoaGroup.removeGroup(MENU_KHOA_GROUP_ID)
        khoaGroup.add(MENU_KHOA_GROUP_ID, R.id.nav_khoa_tat_ca, Menu.FIRST, "Tất cả các Khoa")

        val danhsachKhoa: List<String> = try {
            (dbKhoa as? DBGiaoVien)?.getAllKhoaNames() ?: emptyList()
        } catch (e: Exception) {
            Log.e("DB", "Lỗi khi tải danh sách khoa: ${e.message}")
            Toast.makeText(this, "Lỗi tải dữ liệu khoa", Toast.LENGTH_SHORT).show()
            emptyList()
        }

        var itemId = DYNAMIC_ITEM_START_ID
        for (tenKhoa in danhsachKhoa) {
            khoaGroup.add(MENU_KHOA_GROUP_ID, itemId++, Menu.NONE, tenKhoa)
        }
    }

    private fun setupDrawerLayout() {
        navigationView.setNavigationItemSelectedListener(this)
        menuButton.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }
    }

    private fun setupBottomNavigation() {
        bottomNavBar.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    comebackToMain()
                    true
                }
                else -> false
            }
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        if(item.groupId == MENU_KHOA_GROUP_ID || item.itemId == R.id.nav_khoa_tat_ca){
            val tenkhoaduocchon = item.title.toString()

            currentFilterKhoa = if(item.itemId == R.id.nav_khoa_tat_ca){
                "Tất cả"
            }else{
                tenkhoaduocchon
            }

            // GỌI HÀM MỚI (có 3 tham số lọc)
            loadDanhSachLopHoc(currentFilterKhoa, currentFilterHocKy, currentFilterNamHoc, currentSearchText)

            val filterText = if (currentFilterKhoa.equals("Tất cả", ignoreCase = true))
                "Lọc theo: Khoa [Tất cả]"
            else
                "Lọc theo: Khoa [${currentFilterKhoa}]"

            tenKhoa.text = filterText
        }
        drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    // THÊM: Triển khai phương thức onItemClick từ LopHocAdapter.OnItemClickListener
    override fun onItemClick(lopHoc: LopHocModel) {
        val intent = Intent(this, ChiTietLopHoc::class.java)
        // Truyền Mã Lớp Giảng Dạy sang màn hình chi tiết
        // Giả định LopHocModel có thuộc tính maLopGiangDay (dù mã gốc dùng lopHoc.maLop)
        // Tôi sửa về MA_LOP_DUOC_CHON và giả định tên thuộc tính là maLopGiangDay (tên chuẩn)
        intent.putExtra(MA_LOP_DUOC_CHON, lopHoc.maLop) // Dùng lopHoc.maLop theo mã gốc để tránh lỗi compile nếu maLopGiangDay không tồn tại.
        startActivity(intent)
    }

    // Sửa hàm tải danh sách lớp học để nhận thêm Học kỳ và Năm học đầy đủ
    private fun loadDanhSachLopHoc(tenKhoa: String?, hocKy: String?, namHocDayDu: String?, searchText: String?) {
        val danhSach: List<LopHocModel> = try {
            // GỌI PHƯƠNG THỨC MỚI TỪ DB
            (dbLopHoc as? DBLopHoc)?.getLopHocFiltered(tenKhoa, hocKy, namHocDayDu, searchText) ?: emptyList()
        } catch (e: Exception) {
            Log.e("DB", "Lỗi khi tải danh sách lớp học: ${e.message}")
            Toast.makeText(this, "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show()
            emptyList()
        }

        lopHocAdapter.updateData(danhSach)

        val filterDisplay = if (tenKhoa == null || tenKhoa.equals("Tất cả", ignoreCase = true))
            "[Tất cả]" else "[$tenKhoa]"

        this.tenKhoa.text = "Lọc theo: Khoa $filterDisplay"
    }

    // Sửa hàm tìm kiếm để sử dụng các tham số lọc hiện tại
    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                currentSearchText = query
                loadDanhSachLopHoc(currentFilterKhoa, currentFilterHocKy, currentFilterNamHoc, currentSearchText)
                return true
            }
            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty() && currentSearchText != null) {
                    currentSearchText = null
                    loadDanhSachLopHoc(currentFilterKhoa, currentFilterHocKy, currentFilterNamHoc, currentSearchText)
                }
                return true
            }
        })
        searchView.setOnCloseListener {
            currentSearchText = null
            loadDanhSachLopHoc(currentFilterKhoa, currentFilterHocKy, currentFilterNamHoc, null)
            false
        }
    }

    // quay ve trang chu
    private fun comebackToMain(){
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    // Sửa hàm danhSachHocKy để trả về chuỗi HỌC KỲ/NĂM HỌC đầy đủ
    private fun danhSachHocKy() : List<String> {
        val semesterList = mutableListOf("Tất cả Học kỳ")

        // Lấy chuỗi năm học gần nhất (VD: "2024-2025")
        val latestNamHocDayDu = dbLopHoc.getLatestNamHoc()

        // Trích xuất năm bắt đầu để làm mốc (VD: 2024), mặc định là năm hiện tại
        val latestNamHocStart = latestNamHocDayDu?.split("-")?.get(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)

        // Tạo danh sách cho 3 năm trước và 3 năm sau mốc
        val startYear = latestNamHocStart - 3
        val endYear = latestNamHocStart + 3

        for (year in startYear..endYear) {
            val nextYear = year + 1
            val namHocHienThi = "$year-$nextYear" // Dùng để hiển thị và lọc
            semesterList.add("Học kỳ 1 - $namHocHienThi")
            semesterList.add("Học kỳ 2 - $namHocHienThi")
        }
        return semesterList.distinct()
    }

    // Hoàn thiện hàm setupSemesterSpinner
    private fun setupSemesterSpinner() {
        val semesterList = danhSachHocKy()
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            semesterList
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        // 1. TÌM VÀ THIẾT LẬP NĂM HỌC GẦN NHẤT
        val latestNamHocDayDuDB = dbLopHoc.getLatestNamHoc() // VD: "2024-2025"
        var selectedPosition = 0

        if (latestNamHocDayDuDB != null) {
            // Ưu tiên chọn Học kỳ 2 của năm gần nhất nếu có
            var index = semesterList.indexOfFirst {
                it.contains(latestNamHocDayDuDB) && it.contains("Học kỳ 2")
            }
            if (index == -1) {
                // Nếu không có HK2, thử tìm HK1
                index = semesterList.indexOfFirst {
                    it.contains(latestNamHocDayDuDB) && it.contains("Học kỳ 1")
                }
            }
            if (index != -1) {
                selectedPosition = index
            }
        }

        // Thiết lập giá trị mặc định và lọc ban đầu
        spinner.setSelection(selectedPosition)

        // Gọi hàm xử lý chọn để tải dữ liệu ban đầu
        updateFiltersFromSpinner(semesterList[selectedPosition])

        // 2. XỬ LÝ SỰ KIỆN KHI CHỌN MỤC KHÁC
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedItem = semesterList[position]
                updateFiltersFromSpinner(selectedItem)

                // GỌI HÀM TẢI DỮ LIỆU SAU KHI CẬP NHẬT FILTER
                loadDanhSachLopHoc(currentFilterKhoa, currentFilterHocKy, currentFilterNamHoc, currentSearchText)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) { }
        }
    }

    // lọc từ chuỗi Spinner
    private fun updateFiltersFromSpinner(selectedItem: String) {
        if (selectedItem.startsWith("Tất cả")) {
            currentFilterHocKy = "Tất cả"
            currentFilterNamHoc = "Tất cả"
        } else {
            // Ví dụ: "Học kỳ 1 - 2024-2025"
            val parts = selectedItem.split(" - ")
            if (parts.size == 2) {
                // Lấy "Học kỳ 1" -> "1"
                val hocKyPart = parts[0].trim()
                currentFilterHocKy = hocKyPart.replace("Học kỳ ", "").trim()

                // Lấy "2024-2025"
                currentFilterNamHoc = parts[1].trim()
            }
        }
    }
}
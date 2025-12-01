package com.example.baitaplon_ptuddd.models

data class LopHocModel(
    val maLop: String,
    val tenLop: String,
    val hocKy: Int,
    val namHoc: String,
    val tenGV: String
) {
    // Hàm tiện ích để hiển thị tên giảng viên
    fun getGiangVienDisplay(): String {
        return if (tenGV.isNullOrEmpty() || tenGV.equals("Chưa phân công", ignoreCase = true)) {
            "GV: Chưa phân công"
        } else {
            "GV: $tenGV"
        }
    }

    // Hàm tiện ích để hiển thị học kỳ (Sử dụng hocKy là Int)
    fun getHocKyDisplay(): String {
        return "HK $hocKy/$namHoc"
    }
}
package com.example.baitaplon_ptuddd.models

import java.io.Serializable

// Thêm Serializable để có thể truyền object này qua Intent
data class MonHoc(
    val maMonHoc: String,
    val tenMonHoc: String,
    val soTinChi: String,
    val tenNganh: String,
    val maNganh: String, // Cần thêm MaNganh để phục vụ cho việc SỬA
    val moTaTomTat: String?, // Từ bảng MON_HOC (Giả sử có cột MoTa)
    val thongTinChiTiet: String? // Từ bảng CHI_TIET_MON_HOC
) : Serializable
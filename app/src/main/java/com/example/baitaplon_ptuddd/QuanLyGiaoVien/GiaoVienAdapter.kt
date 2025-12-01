package com.example.baitaplon_ptuddd.QuanLyGiaoVien

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.example.baitaplon_ptuddd.R // Đảm bảo đã import R package

class GiaoVienAdapter(
    context: Context,
    private val items: List<String>,
    private val onDeleteClick: (String) -> Unit
) : ArrayAdapter<String>(context, R.layout.item_giao_vien_xoa, items) {


    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {

        // 1. Tái sử dụng View (convertView) hoặc tạo mới (inflate) layout item_giao_vien
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_giao_vien_xoa, parent, false)

        // 2. Lấy dữ liệu của hàng hiện tại
        val currentGiaoVienInfo = items[position]

        // 3. Ánh xạ các View con trong item_giao_vien.xml
        val tvTenGiaoVien = view.findViewById<TextView>(R.id.tv_ten_giao_vien_item)
        val imgXoa = view.findViewById<ImageView>(R.id.img_xoa_giao_vien)

        // 4. Gán dữ liệu
        tvTenGiaoVien.text = currentGiaoVienInfo

        // 5. Gán sự kiện click cho Biểu tượng Xóa
        imgXoa.setOnClickListener {
            onDeleteClick(currentGiaoVienInfo)
        }


        return view
    }
}

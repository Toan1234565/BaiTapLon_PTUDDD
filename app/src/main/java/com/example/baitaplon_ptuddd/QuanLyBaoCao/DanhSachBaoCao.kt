package com.example.baitaplon_ptuddd.QuanLyBaoCao

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import Database.DatabaseHelp
import com.example.baitaplon_ptuddd.MainActivity
import com.example.baitaplon_ptuddd.QuanLyGiaoVien.DanhSachGiaoVien
import com.example.baitaplon_ptuddd.QuanLyLopHoc.DanhSachLopHoc
import com.example.baitaplon_ptuddd.QuanLySinhVien.QuanLyCacKhoa
import com.example.baitaplon_ptuddd.R


class DanhSachBaoCao : AppCompatActivity() {
    private lateinit var quayLai: ImageView
    private  lateinit var homes: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.quan_ly_bao_cao_ds)
        mapview()
        comback()

    }
    private fun mapview(){
        quayLai = findViewById(R.id.QuayLai)
        homes = findViewById(R.id.Home)
    }
    private  fun comback(){
        quayLai.setOnClickListener {
            finish()
        }
        homes.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}
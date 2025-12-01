package Demo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log; // Thêm thư viện Log để sử dụng cho Debug
import java.util.ArrayList;
import java.util.List;

public class Demo extends SQLiteOpenHelper {
    private static final String DB_NAME = "DuLieu11.db";
    private static final int DB_VERSION = 50; // Phiên bản cơ sở dữ liệu

    public Demo(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // Lớp nội bộ (Helper) để lưu thông tin Ngành học, bao gồm cả Tên viết tắt
    private static class NganhHocInfo {
        String maNganh;
        String tenNganh;
        String maKhoa;
        String tenVietTat; // Dùng để tạo tên Lớp (VD: QTKD, CNTT, KT)

        public NganhHocInfo(String maNganh, String tenNganh, String maKhoa, String tenVietTat) {
            this.maNganh = maNganh;
            this.tenNganh = tenNganh;
            this.maKhoa = maKhoa;
            this.tenVietTat = tenVietTat;
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // 1. Bảng KHOA
        String createTableKhoa = "CREATE TABLE KHOA (" +
                "MaKhoa TEXT PRIMARY KEY, " +
                "TenKhoa TEXT NOT NULL)";
        db.execSQL(createTableKhoa);


        // 2. Bảng NGANH_HOC
        String createTableNganhHoc = "CREATE TABLE NGANH_HOC (" +
                "MaNganh TEXT PRIMARY KEY, " +
                "TenNganh TEXT NOT NULL, " +
                "MaKhoa TEXT NOT NULL, " +
                "FOREIGN KEY (MaKhoa) REFERENCES KHOA(MaKhoa))";
        db.execSQL(createTableNganhHoc);

        // 3. Bảng LOP_HANH_CHINH
        String createTableLopHanhChinh = "CREATE TABLE LOP_HANH_CHINH (" +
                "MaLopHanhChinh TEXT PRIMARY KEY, " +
                "TenLop TEXT NOT NULL, " +
                "KhoaHoc TEXT NOT NULL, " +
                "MaNganh TEXT NOT NULL, " +
                "FOREIGN KEY (MaNganh) REFERENCES NGANH_HOC(MaNganh))";
        db.execSQL(createTableLopHanhChinh);

        // 4. Bảng MON_HOC
        String createTableMonHoc = "CREATE TABLE MON_HOC (" +
                "MaMonHoc TEXT PRIMARY KEY, " +
                "TenMonHoc TEXT NOT NULL, " +
                "SoTinChi INTEGER NOT NULL, " +
                "MoTa TEXT, " +
                "MaNganh TEXT NOT NULL, " +
                "FOREIGN KEY (MaNganh) REFERENCES NGANH_HOC(MaNganh))";
        db.execSQL(createTableMonHoc);

        // 5. Bảng CHI_TIET_MON_HOC
        String createTableChiTietMonHoc = "CREATE TABLE CHI_TIET_MON_HOC (" +
                "MaChiTiet TEXT PRIMARY KEY, " +
                "MaMonHoc TEXT NOT NULL, " +
                "ThongTinChiTiet TEXT, " +
                "FOREIGN KEY (MaMonHoc) REFERENCES MON_HOC(MaMonHoc))";
        db.execSQL(createTableChiTietMonHoc);

        // 6. Bảng SODO_TRUONG
        String createTableSoDoTruong = "CREATE TABLE SODO_TRUONG (" +
                "MaPhong TEXT PRIMARY KEY, " +
                "TenPhong TEXT NOT NULL, " +
                "ViTriToaNha TEXT, " +
                "SucChua INTEGER, " +
                "LoaiPhong TEXT)";
        db.execSQL(createTableSoDoTruong);

        // 7. Bảng GIANG_VIEN
        String createTableGiangVien = "CREATE TABLE GIANG_VIEN (" +
                "MaGV TEXT PRIMARY KEY, " +
                "HoTen TEXT NOT NULL, " +
                "NgaySinh TEXT, " +
                "GioiTinh TEXT, " +
                "SDT TEXT, " +
                "Email TEXT, " +
                "TrinhDoHocVan TEXT, " +
                "ChuyenNganh TEXT, " +
                "NgayVaoLam TEXT, " +
                "MaKhoa TEXT NOT NULL, " +
                "FOREIGN KEY (MaKhoa) REFERENCES KHOA(MaKhoa))";
        db.execSQL(createTableGiangVien);

        // 8. Bảng SINH_VIEN
        String createTableSinhVien = "CREATE TABLE SINH_VIEN (" +
                "MaSV TEXT PRIMARY KEY, " +
                "HoTen TEXT NOT NULL, " +
                "NgaySinh TEXT, " +
                "GioiTinh TEXT, " +
                "SDT TEXT, " +
                "Email TEXT, " +
                "DiaChi TEXT, " +
                "MaLopHanhChinh TEXT NOT NULL, " +
                "FOREIGN KEY (MaLopHanhChinh) REFERENCES LOP_HANH_CHINH(MaLopHanhChinh))";
        db.execSQL(createTableSinhVien);

        // 9. Bảng LOP_GIANG_DAY
        String createTableLopGiangDay = "CREATE TABLE LOP_GIANG_DAY (" +
                "MaLopGiangDay TEXT PRIMARY KEY, " +
                "TenLop TEXT NOT NULL, " +
                "MaMonHoc TEXT NOT NULL, " +
                "MaGV TEXT, " +
                "HocKy TEXT, " +
                "NamHoc TEXT, " +
                "SiSoToiDa INTEGER NOT NULL, " +
                "NgayBatDau TEXT, " +
                "NgayKetThuc TEXT, " +
                "FOREIGN KEY (MaMonHoc) REFERENCES MON_HOC(MaMonHoc), " +
                "FOREIGN KEY (MaGV) REFERENCES GIANG_VIEN(MaGV))";
        db.execSQL(createTableLopGiangDay);

        // 9. Bảng LICH_HOC
        String createTableLichHoc = "CREATE TABLE LICH_HOC (" +
                "MaLichHoc INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "MaLopGiangDay TEXT NOT NULL, " +
                "MaPhong TEXT NOT NULL, " +
                "ThuTrongTuan INTEGER NOT NULL, " +
                "ThoiGianBatDau TEXT NOT NULL, " +
                "ThoiGianKetThuc TEXT NOT NULL, " +
                "NgayBatDauApDung TEXT NOT NULL, " +
                "NgayKetThucApDung TEXT, " +
                "FOREIGN KEY (MaLopGiangDay) REFERENCES LOP_GIANG_DAY(MaLopGiangDay), " +
                "FOREIGN KEY (MaPhong) REFERENCES SODO_TRUONG(MaPhong))";
        db.execSQL(createTableLichHoc);
        // 10. Bảng DANG_KY
        String createTableDangKy = "CREATE TABLE DANG_KY (" +
                "MaSV TEXT NOT NULL, " +
                "MaLopGiangDay TEXT NOT NULL, " +
                "NgayDangKy TEXT DEFAULT CURRENT_DATE, " +
                "PRIMARY KEY (MaSV, MaLopGiangDay), " +
                "FOREIGN KEY (MaSV) REFERENCES SINH_VIEN(MaSV), " +
                "FOREIGN KEY (MaLopGiangDay) REFERENCES LOP_GIANG_DAY(MaLopGiangDay))";
        db.execSQL(createTableDangKy);

        // 11. Bảng DANH_GIA
        String createTableDanhGia = "CREATE TABLE DANH_GIA (" +
                "MaDanhGia INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "MaSV TEXT NOT NULL, " +
                "MaLopGiangDay TEXT NOT NULL, " +
                "DiemDanhGia REAL NOT NULL, " +
                "NoiDung TEXT, " +
                "NgayDanhGia TEXT DEFAULT CURRENT_DATE, " +
                "UNIQUE (MaSV, MaLopGiangDay), " +
                "FOREIGN KEY (MaSV) REFERENCES SINH_VIEN(MaSV), " +
                "FOREIGN KEY (MaLopGiangDay) REFERENCES LOP_GIANG_DAY(MaLopGiangDay))";
        db.execSQL(createTableDanhGia);


        db.beginTransaction();
        // chèn demo dữ liệu lớp học giảng dạy
        try {
            ContentValues values = new ContentValues();

            // --- 1. Chèn Dữ liệu Demo cho Bảng LOP_GIANG_DAY (10 Lớp học) ---

            // 1. IT101 - HK1
            values.put("MaLopGiangDay", "IT101_HK1_24");
            values.put("TenLop", "Nhập môn Lập trình A");
            values.put("MaMonHoc", "IT101");
            values.put("MaGV", "GV156FAA"); // Giảng viên FIT 001
            values.put("HocKy", "1");
            values.put("NamHoc", "2024-2025");
            values.put("SiSoToiDa", 80);
            values.put("NgayBatDau", "2024-09-02");
            values.put("NgayKetThuc", "2024-12-28");
            db.insert("LOP_GIANG_DAY", null, values);
            values.clear();

            // 2. IT201 - HK1
            values.put("MaLopGiangDay", "IT201_HK1_24");
            values.put("TenLop", "Cấu trúc DL & GT B");
            values.put("MaMonHoc", "IT201");
            values.put("MaGV", "GV002FIT");
            values.put("HocKy", "1");
            values.put("NamHoc", "2024-2025");
            values.put("SiSoToiDa", 80);
            values.put("NgayBatDau", "2024-09-02");
            values.put("NgayKetThuc", "2024-12-28");
            db.insert("LOP_GIANG_DAY", null, values);
            values.clear();

            // 3. IT202 - HK1
            values.put("MaLopGiangDay", "IT202_HK1_24");
            values.put("TenLop", "Lập trình OOP C");
            values.put("MaMonHoc", "IT202");
            values.put("MaGV", "GV003FIT");
            values.put("HocKy", "1");
            values.put("NamHoc", "2024-2025");
            values.put("SiSoToiDa", 80);
            values.put("NgayBatDau", "2024-09-02");
            values.put("NgayKetThuc", "2024-12-28");
            db.insert("LOP_GIANG_DAY", null, values);
            values.clear();

            // 4. IT301 - HK1
            values.put("MaLopGiangDay", "IT301_HK1_24");
            values.put("TenLop", "Cơ sở Dữ liệu D");
            values.put("MaMonHoc", "IT301");
            values.put("MaGV", "GV004FIT");
            values.put("HocKy", "1");
            values.put("NamHoc", "2024-2025");
            values.put("SiSoToiDa", 80);
            values.put("NgayBatDau", "2024-09-02");
            values.put("NgayKetThuc", "2024-12-28");
            db.insert("LOP_GIANG_DAY", null, values);
            values.clear();

            // 5. IT401 - HK1
            values.put("MaLopGiangDay", "IT401_HK1_24");
            values.put("TenLop", "Mạng Máy tính E");
            values.put("MaMonHoc", "IT401");
            values.put("MaGV", "GV005FIT");
            values.put("HocKy", "1");
            values.put("NamHoc", "2024-2025");
            values.put("SiSoToiDa", 80);
            values.put("NgayBatDau", "2024-09-02");
            values.put("NgayKetThuc", "2024-12-28");
            db.insert("LOP_GIANG_DAY", null, values);
            values.clear();

            // 6. IT202 - HK2
            values.put("MaLopGiangDay", "IT202_HK2_24");
            values.put("TenLop", "Lập trình OOP D");
            values.put("MaMonHoc", "IT202");
            values.put("MaGV", "GV006FIT");
            values.put("HocKy", "2");
            values.put("NamHoc", "2024-2025");
            values.put("SiSoToiDa", 80);
            values.put("NgayBatDau", "2025-01-20");
            values.put("NgayKetThuc", "2025-05-17");
            db.insert("LOP_GIANG_DAY", null, values);
            values.clear();

            // 7. IT302 - HK2
            values.put("MaLopGiangDay", "IT302_HK2_24");
            values.put("TenLop", "Hệ điều hành A");
            values.put("MaMonHoc", "IT302");
            values.put("MaGV", "GV007FIT");
            values.put("HocKy", "2");
            values.put("NamHoc", "2024-2025");
            values.put("SiSoToiDa", 80);
            values.put("NgayBatDau", "2025-01-20");
            values.put("NgayKetThuc", "2025-05-17");
            db.insert("LOP_GIANG_DAY", null, values);
            values.clear();

            // 8. IT402 - HK2
            values.put("MaLopGiangDay", "IT402_HK2_24");
            values.put("TenLop", "Phát triển Web B");
            values.put("MaMonHoc", "IT402");
            values.put("MaGV", "GV008FIT");
            values.put("HocKy", "2");
            values.put("NamHoc", "2024-2025");
            values.put("SiSoToiDa", 80);
            values.put("NgayBatDau", "2025-01-20");
            values.put("NgayKetThuc", "2025-05-17");
            db.insert("LOP_GIANG_DAY", null, values);
            values.clear();

            // 9. IT501 - HK2
            values.put("MaLopGiangDay", "IT501_HK2_24");
            values.put("TenLop", "Phân tích TK HT C");
            values.put("MaMonHoc", "IT501");
            values.put("MaGV", "GV009FIT");
            values.put("HocKy", "2");
            values.put("NamHoc", "2024-2025");
            values.put("SiSoToiDa", 80);
            values.put("NgayBatDau", "2025-01-20");
            values.put("NgayKetThuc", "2025-05-17");
            db.insert("LOP_GIANG_DAY", null, values);
            values.clear();

            // 10. IT502 - HK2
            values.put("MaLopGiangDay", "IT502_HK2_24");
            values.put("TenLop", "Trí tuệ Nhân tạo D");
            values.put("MaMonHoc", "IT502");
            values.put("MaGV", "GV010FIT");
            values.put("HocKy", "2");
            values.put("NamHoc", "2024-2025");
            values.put("SiSoToiDa", 80);
            values.put("NgayBatDau", "2025-01-20");
            values.put("NgayKetThuc", "2025-05-17");
            db.insert("LOP_GIANG_DAY", null, values);
            values.clear();

            // --- 2. Chèn Dữ liệu Demo cho Bảng LICH_HOC (12 bản ghi) ---
            // Sử dụng MaPhong: A01 (Lý thuyết), B09 (Thực hành), C05 (Lý thuyết)

            // 1. IT101_HK1_24 - Buổi 1 (Thứ 2, A01)
            values.put("MaLopGiangDay", "IT101_HK1_24");
            values.put("MaPhong", "A01");
            values.put("ThuTrongTuan", 2); // Thứ 2
            values.put("ThoiGianBatDau", "07:00");
            values.put("ThoiGianKetThuc", "09:30");
            values.put("NgayBatDauApDung", "2024-09-02");
            values.put("NgayKetThucApDung", "2024-12-28");
            db.insert("LICH_HOC", null, values);
            values.clear();

            // 2. IT101_HK1_24 - Buổi 2 (Thứ 4, B09)
            values.put("MaLopGiangDay", "IT101_HK1_24");
            values.put("MaPhong", "B09"); // Phòng Lab
            values.put("ThuTrongTuan", 4); // Thứ 4
            values.put("ThoiGianBatDau", "09:45");
            values.put("ThoiGianKetThuc", "12:15");
            values.put("NgayBatDauApDung", "2024-09-02");
            values.put("NgayKetThucApDung", "2024-12-28");
            db.insert("LICH_HOC", null, values);
            values.clear();

            // 3. IT201_HK1_24 (Thứ 3, A02)
            values.put("MaLopGiangDay", "IT201_HK1_24");
            values.put("MaPhong", "A02");
            values.put("ThuTrongTuan", 3); // Thứ 3
            values.put("ThoiGianBatDau", "13:00");
            values.put("ThoiGianKetThuc", "15:30");
            values.put("NgayBatDauApDung", "2024-09-02");
            values.put("NgayKetThucApDung", "2024-12-28");
            db.insert("LICH_HOC", null, values);
            values.clear();

            // 4. IT202_HK1_24 (Thứ 5, C05)
            values.put("MaLopGiangDay", "IT202_HK1_24");
            values.put("MaPhong", "C05");
            values.put("ThuTrongTuan", 5); // Thứ 5
            values.put("ThoiGianBatDau", "07:00");
            values.put("ThoiGianKetThuc", "09:30");
            values.put("NgayBatDauApDung", "2024-09-02");
            values.put("NgayKetThucApDung", "2024-12-28");
            db.insert("LICH_HOC", null, values);
            values.clear();

            // 5. IT301_HK1_24 (Thứ 6, B09)
            values.put("MaLopGiangDay", "IT301_HK1_24");
            values.put("MaPhong", "B09");
            values.put("ThuTrongTuan", 6); // Thứ 6
            values.put("ThoiGianBatDau", "09:45");
            values.put("ThoiGianKetThuc", "12:15");
            values.put("NgayBatDauApDung", "2024-09-02");
            values.put("NgayKetThucApDung", "2024-12-28");
            db.insert("LICH_HOC", null, values);
            values.clear();

            // 6. IT401_HK1_24 (Thứ 7, A03)
            values.put("MaLopGiangDay", "IT401_HK1_24");
            values.put("MaPhong", "A03");
            values.put("ThuTrongTuan", 7); // Thứ 7
            values.put("ThoiGianBatDau", "13:00");
            values.put("ThoiGianKetThuc", "15:30");
            values.put("NgayBatDauApDung", "2024-09-02");
            values.put("NgayKetThucApDung", "2024-12-28");
            db.insert("LICH_HOC", null, values);
            values.clear();

            // 7. IT202_HK2_24 (Thứ 2, B10)
            values.put("MaLopGiangDay", "IT202_HK2_24");
            values.put("MaPhong", "B10"); // Phòng Lab
            values.put("ThuTrongTuan", 2);
            values.put("ThoiGianBatDau", "13:00");
            values.put("ThoiGianKetThuc", "15:30");
            values.put("NgayBatDauApDung", "2025-01-20");
            values.put("NgayKetThucApDung", "2025-05-17");
            db.insert("LICH_HOC", null, values);
            values.clear();

            // 8. IT302_HK2_24 (Thứ 3, C01)
            values.put("MaLopGiangDay", "IT302_HK2_24");
            values.put("MaPhong", "C01");
            values.put("ThuTrongTuan", 3);
            values.put("ThoiGianBatDau", "07:00");
            values.put("ThoiGianKetThuc", "09:30");
            values.put("NgayBatDauApDung", "2025-01-20");
            values.put("NgayKetThucApDung", "2025-05-17");
            db.insert("LICH_HOC", null, values);
            values.clear();


            values.clear();

            // Log.d("DatabaseHelper", "Đã chèn thành công 10 Lớp Giảng Dạy và 12 Lịch Học.");
            db.setTransactionSuccessful();

        } catch (Exception e) {
            // Log.e("DatabaseHelper", "Lỗi khi chèn dữ liệu LOP_GIANG_DAY và LICH_HOC: " + e.getMessage());
        } finally {
            db.endTransaction();
        }

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // ⚠️ Xóa tất cả các bảng cũ và gọi lại onCreate() để tạo DB mới với cấu trúc mới
        if (oldVersion != newVersion) {
            Log.w("DatabaseHelp", "Đang nâng cấp DB từ phiên bản " + oldVersion + " lên " + newVersion + ". Mọi dữ liệu cũ sẽ bị xóa.");

            // Xóa các bảng theo thứ tự để tránh lỗi khóa ngoại
            db.execSQL("DROP TABLE IF EXISTS DIEM_THI");
            db.execSQL("DROP TABLE IF EXISTS LICH_HOC_PHAN");
            db.execSQL("DROP TABLE IF EXISTS SINH_VIEN");
            db.execSQL("DROP TABLE IF EXISTS GIANG_VIEN");
            db.execSQL("DROP TABLE IF EXISTS SODO_TRUONG");
            db.execSQL("DROP TABLE IF EXISTS CHI_TIET_MON_HOC");
            db.execSQL("DROP TABLE IF EXISTS MON_HOC");
            db.execSQL("DROP TABLE IF EXISTS LOP_HANH_CHINH");
            db.execSQL("DROP TABLE IF EXISTS NGANH_HOC");
            db.execSQL("DROP TABLE IF EXISTS KHOA");

            onCreate(db); // Gọi lại onCreate để tạo các bảng mới và chèn dữ liệu demo
        }
    }
}
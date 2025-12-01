package Database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log; // Thêm thư viện Log để sử dụng cho Debug
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelp extends SQLiteOpenHelper {
    private static final String DB_NAME = "DuLieu11.db";
    private static final int DB_VERSION = 51; // Phiên bản cơ sở dữ liệu

    public DatabaseHelp(Context context) {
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

        // chèn thông tin ngành
        // --- Bắt đầu Chèn dữ liệu demo cho Bảng KHOA ---
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();

            values.put("MaKhoa", "SLT");
            values.put("TenKhoa", "Trường Ngoại ngữ - Du lịch");
            db.insert("KHOA", null, values);
            values.clear();
            values.put("MaKhoa", "SMAE");
            values.put("TenKhoa", "Trường Cơ khí - Ô tô");
            db.insert("KHOA", null, values);
            values.clear();
            values.put("MaKhoa", "KDIEN");
            values.put("TenKhoa", "Khoa Điện");
            db.insert("KHOA", null, values);
            values.clear();
            values.put("MaKhoa", "FEE");
            values.put("TenKhoa", "Khoa Điện tử");
            db.insert("KHOA", null, values);
            values.clear();
            values.put("MaKhoa", "FIT");
            values.put("TenKhoa", "Khoa Công nghệ thông tin");
            db.insert("KHOA", null, values);
            values.clear();
            values.put("MaKhoa", "FAA");
            values.put("TenKhoa", "Khoa Kế toán - Kiểm toán");
            db.insert("KHOA", null, values);
            values.clear();
            values.put("MaKhoa", "FBM");
            values.put("TenKhoa", "Khoa Quản lý kinh doanh");
            db.insert("KHOA", null, values);
            values.clear();
            values.put("MaKhoa", "FCT");
            values.put("TenKhoa", "Khoa Công nghệ hóa");
            db.insert("KHOA", null, values);
            values.clear();
            values.put("MaKhoa", "FGD");
            values.put("TenKhoa", "Khoa Công may và thiết kế thời trang");
            db.insert("KHOA", null, values);
            values.clear();
            values.put("MaKhoa", "LPS");
            values.put("TenKhoa", "Khoa Lý luận chính trị - Pháp luật");
            db.insert("KHOA", null, values);
            values.clear();
            values.put("MaKhoa", "KHCB");
            values.put("TenKhoa", "Khoa Khoa học cơ bản");
            db.insert("KHOA", null, values);

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        // chèn ngành học
        // Danh sách lưu trữ thông tin Ngành học, bao gồm Tên viết tắt để tạo tên lớp
        List<NganhHocInfo> nganhHocList = new ArrayList<>();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();

            // Ngành thuộc Khoa Công may và Thiết kế Thời trang (FGD)
            nganhHocList.add(new NganhHocInfo("7210404", "Thiết kế thời trang", "FGD", "TKTT"));
            nganhHocList.add(new NganhHocInfo("7540204", "Công nghệ dệt, may", "FGD", "CNDM"));
            nganhHocList.add(new NganhHocInfo("7540203", "Công nghệ vật liệu dệt, may", "FGD", "CNVLDM"));

            // Ngành thuộc Trường Ngoại ngữ - Du lịch (SLT)
            nganhHocList.add(new NganhHocInfo("7220201", "Ngôn ngữ Anh", "SLT", "NNA"));
            nganhHocList.add(new NganhHocInfo("7220204", "Ngôn ngữ Trung Quốc", "SLT", "NNTQ"));
            nganhHocList.add(new NganhHocInfo("7220209", "Ngôn ngữ Nhật", "SLT", "NNN"));
            nganhHocList.add(new NganhHocInfo("7220210", "Ngôn ngữ Hàn Quốc", "SLT", "NNHQ"));
            nganhHocList.add(new NganhHocInfo("7229020", "Ngôn ngữ học", "SLT", "NNH"));
            nganhHocList.add(new NganhHocInfo("7810101", "Du lịch", "SLT", "DL"));
            nganhHocList.add(new NganhHocInfo("7810103", "Quản trị dịch vụ du lịch và lữ hành", "SLT", "QTDU"));
            nganhHocList.add(new NganhHocInfo("7810201", "Quản trị khách sạn", "SLT", "QTKS"));
            nganhHocList.add(new NganhHocInfo("7810202", "Quản trị nhà hàng và dịch vụ ăn uống", "SLT", "QTNH"));
            nganhHocList.add(new NganhHocInfo("7220204LK", "Ngôn ngữ Trung Quốc (LK 2+2)", "SLT", "NNTQLK"));
            nganhHocList.add(new NganhHocInfo("7810101TA", "Du lịch (CTĐT bằng tiếng Anh)", "SLT", "DLTA"));
            nganhHocList.add(new NganhHocInfo("7810103TA", "Quản trị DV du lịch và lữ hành (CTĐT TA)", "SLT", "QTDU-TA"));
            nganhHocList.add(new NganhHocInfo("7810201TA", "Quản trị khách sạn (CTĐT bằng tiếng Anh)", "SLT", "QTKS-TA"));
            nganhHocList.add(new NganhHocInfo("7810202TA", "Quản trị nhà hàng và dịch vụ ăn uống (CTĐT TA)", "SLT", "QTNH-TA"));

            // Ngành thuộc Khoa Quản lý Kinh doanh (FBM)
            nganhHocList.add(new NganhHocInfo("7310104", "Kinh tế đầu tư", "FBM", "KTDT"));
            nganhHocList.add(new NganhHocInfo("7310612", "Trung Quốc học", "FBM", "TQH"));
            nganhHocList.add(new NganhHocInfo("7340101", "Quản trị kinh doanh", "FBM", "QTKD"));
            nganhHocList.add(new NganhHocInfo("73401012", "Phân tích dữ liệu kinh doanh", "FBM", "PTDLKD"));
            nganhHocList.add(new NganhHocInfo("7340115", "Marketing", "FBM", "MKT"));
            nganhHocList.add(new NganhHocInfo("7340201", "Tài chính - Ngân hàng", "FBM", "TCNH"));
            nganhHocList.add(new NganhHocInfo("7340404", "Quản trị nhân lực", "FBM", "QTNL"));
            nganhHocList.add(new NganhHocInfo("7340406", "Quản trị văn phòng", "FBM", "QTVP"));
            nganhHocList.add(new NganhHocInfo("7510605", "Logistics và quản lý chuỗi cung ứng", "FBM", "LOG"));

            // Ngành thuộc Khoa Kế toán - Kiểm toán (FAA)
            nganhHocList.add(new NganhHocInfo("7340301", "Kế toán", "FAA", "KT"));
            nganhHocList.add(new NganhHocInfo("7340302", "Kiểm toán", "FAA", "KTOAN"));
            nganhHocList.add(new NganhHocInfo("7340301TA", "Kế toán (CTĐT bằng tiếng Anh)", "FAA", "KT-TA"));

            // Ngành thuộc Khoa Công nghệ thông tin (FIT)
            nganhHocList.add(new NganhHocInfo("7480101", "Khoa học máy tính", "FIT", "KHMT"));
            nganhHocList.add(new NganhHocInfo("7480102", "Mạng máy tính và truyền thông dữ liệu", "FIT", "MMT"));
            nganhHocList.add(new NganhHocInfo("7480103", "Kỹ thuật phần mềm", "FIT", "KTPM"));
            nganhHocList.add(new NganhHocInfo("7480104", "Hệ thống thông tin", "FIT", "HTTT"));
            nganhHocList.add(new NganhHocInfo("7480108", "Công nghệ kỹ thuật máy tính", "FIT", "CNKTMT"));
            nganhHocList.add(new NganhHocInfo("7480201", "Công nghệ thông tin", "FIT", "CNTT"));
            nganhHocList.add(new NganhHocInfo("74802012", "Công nghệ đa phương tiện", "FIT", "CNDPT"));
            nganhHocList.add(new NganhHocInfo("74802021", "An toàn thông tin", "FIT", "ATTT"));
            nganhHocList.add(new NganhHocInfo("7480101TA", "Khoa học máy tính (CTĐT bằng tiếng Anh)", "FIT", "KHMT-TA"));

            // Ngành thuộc Trường Cơ khí - Ô tô (SMAE)
            nganhHocList.add(new NganhHocInfo("7510201", "Công nghệ kỹ thuật cơ khí", "SMAE", "CNCK"));
            nganhHocList.add(new NganhHocInfo("75102012", "Công nghệ kỹ thuật khuôn mẫu", "SMAE", "CNKM"));
            nganhHocList.add(new NganhHocInfo("7510203", "Công nghệ kỹ thuật cơ điện tử", "SMAE", "CNCDT"));
            nganhHocList.add(new NganhHocInfo("75102032", "Robot và trí tuệ nhân tạo", "SMAE", "ROBOT"));
            nganhHocList.add(new NganhHocInfo("7510205", "Công nghệ kỹ thuật ô tô", "SMAE", "CNOTO"));
            nganhHocList.add(new NganhHocInfo("7520116", "Kỹ thuật cơ khí động lực", "SMAE", "KCKDL"));
            nganhHocList.add(new NganhHocInfo("7510205TA", "Công nghệ kỹ thuật ô tô (CTĐT bằng tiếng Anh)", "SMAE", "CNOTO-TA"));

            // Ngành thuộc Khoa Điện / Điện tử (KDIEN / FEE)
            nganhHocList.add(new NganhHocInfo("7510206", "Công nghệ kỹ thuật nhiệt", "KDIEN", "CNN"));
            nganhHocList.add(new NganhHocInfo("7510301", "Công nghệ kỹ thuật điện, điện tử", "KDIEN", "CNKDD"));
            nganhHocList.add(new NganhHocInfo("7510303", "Công nghệ kỹ thuật điều khiển và tự động hóa", "KDIEN", "TĐH"));
            nganhHocList.add(new NganhHocInfo("75190071", "Năng lượng tái tạo", "KDIEN", "NLTT"));
            nganhHocList.add(new NganhHocInfo("7510302", "Công nghệ kỹ thuật điện tử - viễn thông", "FEE", "CNKDVY"));
            nganhHocList.add(new NganhHocInfo("75103021", "Công nghệ kỹ thuật điện tử y sinh", "FEE", "CNKDYS"));
            nganhHocList.add(new NganhHocInfo("7510302TA", "Công nghệ kỹ thuật điện tử - viễn thông (CTĐT TA)", "FEE", "CNKD-TA"));

            // Ngành thuộc Khoa Công nghệ Hóa (FCT)
            nganhHocList.add(new NganhHocInfo("7510401", "Công nghệ kỹ thuật hóa học", "FCT", "CNKH"));
            nganhHocList.add(new NganhHocInfo("7510406", "Công nghệ kỹ thuật môi trường", "FCT", "CNMT"));
            nganhHocList.add(new NganhHocInfo("7720203", "Hóa dược", "FCT", "HD"));
            nganhHocList.add(new NganhHocInfo("7540101", "Công nghệ thực phẩm", "FCT", "CNTP"));

            // Chèn dữ liệu từ danh sách vào DB
            for (NganhHocInfo nganh : nganhHocList) {
                values.put("MaNganh", nganh.maNganh);
                values.put("TenNganh", nganh.tenNganh);
                values.put("MaKhoa", nganh.maKhoa);
                db.insert("NGANH_HOC", null, values);
                values.clear();
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        // --- Bắt đầu Chèn dữ liệu demo cho Bảng LOP_HANH_CHINH (Yêu cầu 5 Khóa x 4 Lớp) ---
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            final String[] CLASSES = {"01", "02", "03", "04"}; // 4 lớp mỗi khóa
            final int NUM_KHOA = 5; // 5 khóa liên tiếp (K1 đến K5)
            int totalClassesInserted = 0;

            for (NganhHocInfo nganh : nganhHocList) {
                for (int k = 1; k <= NUM_KHOA; k++) {
                    for (String classSuffix : CLASSES) {
                        String khoaHoc = "K" + k;
                        // Ví dụ: CNTT-K1A, MKT-K5D
                        String tenLop = nganh.tenVietTat + classSuffix;
                        // Ví dụ: LOP_7480201_K1A
                        String maLopHanhChinh = nganh.maNganh + "_" + khoaHoc + classSuffix;

                        values.put("MaLopHanhChinh", maLopHanhChinh);
                        values.put("TenLop", tenLop);
                        values.put("KhoaHoc", khoaHoc);
                        values.put("MaNganh", nganh.maNganh);
                        db.insert("LOP_HANH_CHINH", null, values);
                        values.clear();
                        totalClassesInserted++;
                    }
                }
            }
            Log.d("DatabaseHelp", "Đã chèn tổng cộng " + totalClassesInserted + " lớp demo vào LOP_HANH_CHINH");
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }

        // chen mon hoc
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();

            // Dữ liệu Môn học cho Ngành Công nghệ thông tin (MaNganh: 7480201)
            String maNganhCNTT = "7480201";
            values.put("MaMonHoc", "IT101"); values.put("TenMonHoc", "Nhập môn Lập trình"); values.put("SoTinChi", 3); values.put("MoTa", "Giới thiệu các khái niệm cơ bản về lập trình, ngôn ngữ Python."); values.put("MaNganh", maNganhCNTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "IT201"); values.put("TenMonHoc", "Cấu trúc Dữ liệu & Giải thuật"); values.put("SoTinChi", 3); values.put("MoTa", "Nghiên cứu các cấu trúc dữ liệu cơ bản (List, Tree, Graph) và các thuật toán."); values.put("MaNganh", maNganhCNTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "IT202"); values.put("TenMonHoc", "Lập trình Hướng đối tượng (Java)"); values.put("SoTinChi", 3); values.put("MoTa", "Nguyên lý OOP (Kế thừa, Đa hình, Trừu tượng) và áp dụng trong thực tế."); values.put("MaNganh", maNganhCNTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "IT301"); values.put("TenMonHoc", "Cơ sở Dữ liệu"); values.put("SoTinChi", 3); values.put("MoTa", "Thiết kế, truy vấn và quản trị cơ sở dữ liệu quan hệ (SQL)."); values.put("MaNganh", maNganhCNTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "IT302"); values.put("TenMonHoc", "Hệ điều hành"); values.put("SoTinChi", 3); values.put("MoTa", "Nghiên cứu về quản lý tài nguyên, tiến trình, bộ nhớ trong HĐH."); values.put("MaNganh", maNganhCNTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "IT401"); values.put("TenMonHoc", "Mạng Máy tính"); values.put("SoTinChi", 3); values.put("MoTa", "Kiến trúc mạng, giao thức TCP/IP, định tuyến, chuyển mạch."); values.put("MaNganh", maNganhCNTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "IT402"); values.put("TenMonHoc", "Phát triển Ứng dụng Web"); values.put("SoTinChi", 3); values.put("MoTa", "Lập trình Frontend (HTML, CSS, JS) và Backend (Node.js/Spring)."); values.put("MaNganh", maNganhCNTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "IT501"); values.put("TenMonHoc", "Phân tích và Thiết kế Hệ thống"); values.put("SoTinChi", 3); values.put("MoTa", "Các phương pháp phát triển phần mềm (Agile, Waterfall) và mô hình hóa (UML)."); values.put("MaNganh", maNganhCNTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "IT502"); values.put("TenMonHoc", "Trí tuệ Nhân tạo"); values.put("SoTinChi", 3); values.put("MoTa", "Giới thiệu AI, Machine Learning cơ bản và các ứng dụng."); values.put("MaNganh", maNganhCNTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "IT601"); values.put("TenMonHoc", "Đồ án Tốt nghiệp (CNTT)"); values.put("SoTinChi", 4); values.put("MoTa", "Dự án độc lập phát triển ứng dụng hoặc nghiên cứu chuyên sâu."); values.put("MaNganh", maNganhCNTT); db.insert("MON_HOC", null, values); values.clear();

            // Dữ liệu Môn học cho Ngành Quản trị Kinh doanh (MaNganh: 7340101)
            String maNganhQTKD = "7340101";
            values.put("MaMonHoc", "BM101"); values.put("TenMonHoc", "Nhập môn Quản trị Kinh doanh"); values.put("SoTinChi", 3); values.put("MoTa", "Tổng quan về môi trường kinh doanh, chức năng quản trị."); values.put("MaNganh", maNganhQTKD); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "BM201"); values.put("TenMonHoc", "Kinh tế vi mô"); values.put("SoTinChi", 3); values.put("MoTa", "Phân tích hành vi người tiêu dùng, cung, cầu, cấu trúc thị trường."); values.put("MaNganh", maNganhQTKD); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "BM202"); values.put("TenMonHoc", "Nguyên lý Kế toán"); values.put("SoTinChi", 3); values.put("MoTa", "Các nguyên tắc ghi nhận, tổng hợp và lập báo cáo tài chính."); values.put("MaNganh", maNganhQTKD); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "BM301"); values.put("TenMonHoc", "Quản trị Marketing"); values.put("SoTinChi", 3); values.put("MoTa", "Chiến lược 4P (Product, Price, Place, Promotion) và hành vi khách hàng."); values.put("MaNganh", maNganhQTKD); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "BM302"); values.put("TenMonHoc", "Quản trị Tài chính"); values.put("SoTinChi", 3); values.put("MoTa", "Phân tích tài chính, định giá, quản lý vốn lưu động."); values.put("MaNganh", maNganhQTKD); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "BM401"); values.put("TenMonHoc", "Quản trị Nhân lực"); values.put("SoTinChi", 3); values.put("MoTa", "Tuyển dụng, đào tạo, đánh giá và đãi ngộ nhân viên."); values.put("MaNganh", maNganhQTKD); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "BM402"); values.put("TenMonHoc", "Quản trị Sản xuất và Tác nghiệp"); values.put("SoTinChi", 3); values.put("MoTa", "Hoạch định và kiểm soát quá trình sản xuất, quản lý chất lượng."); values.put("MaNganh", maNganhQTKD); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "BM501"); values.put("TenMonHoc", "Luật Kinh tế"); values.put("SoTinChi", 3); values.put("MoTa", "Các quy định pháp luật liên quan đến doanh nghiệp và giao dịch thương mại."); values.put("MaNganh", maNganhQTKD); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "BM502"); values.put("TenMonHoc", "Quản trị Chiến lược"); values.put("SoTinChi", 3); values.put("MoTa", "Xây dựng, triển khai và đánh giá chiến lược cạnh tranh của doanh nghiệp."); values.put("MaNganh", maNganhQTKD); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "BM601"); values.put("TenMonHoc", "Thẩm định Dự án Đầu tư"); values.put("SoTinChi", 4); values.put("MoTa", "Phân tích tính khả thi tài chính và kinh tế của các dự án đầu tư."); values.put("MaNganh", maNganhQTKD); db.insert("MON_HOC", null, values); values.clear();

            // Dữ liệu Môn học cho Ngành Ngôn ngữ Anh (MaNganh: 7220201)
            String maNganhNNA = "7220201";
            values.put("MaMonHoc", "EN101"); values.put("TenMonHoc", "Nghe - Nói (Cấp độ 1)"); values.put("SoTinChi", 3); values.put("MoTa", "Phát triển kỹ năng nghe hiểu và giao tiếp cơ bản."); values.put("MaNganh", maNganhNNA); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "EN102"); values.put("TenMonHoc", "Đọc - Viết (Cấp độ 1)"); values.put("SoTinChi", 3); values.put("MoTa", "Luyện tập các chiến lược đọc hiểu và viết câu, đoạn văn cơ bản."); values.put("MaNganh", maNganhNNA); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "EN201"); values.put("TenMonHoc", "Ngữ pháp và Cấu trúc Tiếng Anh"); values.put("SoTinChi", 3); values.put("MoTa", "Nghiên cứu chuyên sâu về ngữ pháp học thuật."); values.put("MaNganh", maNganhNNA); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "EN202"); values.put("TenMonHoc", "Từ vựng Học thuật"); values.put("SoTinChi", 3); values.put("MoTa", "Xây dựng vốn từ vựng chuyên ngành, học thuật."); values.put("MaNganh", maNganhNNA); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "EN301"); values.put("TenMonHoc", "Dịch thuật Cơ bản (Anh - Việt)"); values.put("SoTinChi", 3); values.put("MoTa", "Nguyên tắc dịch văn bản thông thường, báo chí."); values.put("MaNganh", maNganhNNA); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "EN302"); values.put("TenMonHoc", "Ngôn ngữ học Đại cương"); values.put("SoTinChi", 3); values.put("MoTa", "Các lĩnh vực Ngữ âm, Hình thái, Cú pháp, Ngữ nghĩa."); values.put("MaNganh", maNganhNNA); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "EN401"); values.put("TenMonHoc", "Văn học Anh - Mỹ"); values.put("SoTinChi", 3); values.put("MoTa", "Khảo sát các tác phẩm và trào lưu văn học tiêu biểu."); values.put("MaNganh", maNganhNNA); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "EN402"); values.put("TenMonHoc", "Phương pháp Giảng dạy Tiếng Anh (TEFL)"); values.put("SoTinChi", 3); values.put("MoTa", "Các kỹ thuật và phương pháp giảng dạy ngôn ngữ."); values.put("MaNganh", maNganhNNA); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "EN501"); values.put("TenMonHoc", "Tiếng Anh Chuyên ngành (Kinh tế)"); values.put("SoTinChi", 3); values.put("MoTa", "Tập trung vào từ vựng và tài liệu của một lĩnh vực chuyên môn."); values.put("MaNganh", maNganhNNA); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "EN601"); values.put("TenMonHoc", "Dự án nghiên cứu Ngôn ngữ"); values.put("SoTinChi", 4); values.put("MoTa", "Thực hiện một nghiên cứu nhỏ trong lĩnh vực ngôn ngữ hoặc văn hóa."); values.put("MaNganh", maNganhNNA); db.insert("MON_HOC", null, values); values.clear();

            // Dữ liệu Môn học cho Ngành Thiết kế Thời trang (MaNganh: 7210404)
            String maNganhTKTT = "7210404";
            values.put("MaMonHoc", "GD101"); values.put("TenMonHoc", "Cơ sở Mỹ thuật và Màu sắc"); values.put("SoTinChi", 3); values.put("MoTa", "Nguyên lý thị giác, phối màu, vẽ ký họa cơ bản."); values.put("MaNganh", maNganhTKTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "GD201"); values.put("TenMonHoc", "Vẽ Kỹ thuật Trang phục"); values.put("SoTinChi", 3); values.put("MoTa", "Vẽ minh họa flat sketch, chi tiết kỹ thuật cho sản xuất."); values.put("MaNganh", maNganhTKTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "GD202"); values.put("TenMonHoc", "Trang trí Chất liệu và Phụ liệu"); values.put("SoTinChi", 3); values.put("MoTa", "Khai thác các loại vải, da, phụ kiện và kỹ thuật xử lý bề mặt."); values.put("MaNganh", maNganhTKTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "GD301"); values.put("TenMonHoc", "Cắt may và Dựng mẫu Cơ bản"); values.put("SoTinChi", 3); values.put("MoTa", "Kỹ thuật rập, cắt và may các mẫu trang phục cơ bản (váy, áo sơ mi)."); values.put("MaNganh", maNganhTKTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "GD302"); values.put("TenMonHoc", "Lịch sử Trang phục Thế giới"); values.put("SoTinChi", 3); values.put("MoTa", "Nghiên cứu trang phục qua các thời kỳ và ảnh hưởng văn hóa."); values.put("MaNganh", maNganhTKTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "GD401"); values.put("TenMonHoc", "Thiết kế Thời trang (Bộ sưu tập 1)"); values.put("SoTinChi", 3); values.put("MoTa", "Quy trình nghiên cứu, lên ý tưởng và thiết kế bộ sưu tập nhỏ."); values.put("MaNganh", maNganhTKTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "GD402"); values.put("TenMonHoc", "Tin học Ứng dụng trong Thiết kế"); values.put("SoTinChi", 3); values.put("MoTa", "Sử dụng phần mềm thiết kế đồ họa (Adobe Illustrator, Photoshop) cho thời trang."); values.put("MaNganh", maNganhTKTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "GD501"); values.put("TenMonHoc", "Dựng mẫu Nâng cao (Draping)"); values.put("SoTinChi", 3); values.put("MoTa", "Kỹ thuật tạo mẫu trực tiếp trên ma-nơ-canh (draping)."); values.put("MaNganh", maNganhTKTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "GD502"); values.put("TenMonHoc", "Quản lý và Marketing Thời trang"); values.put("SoTinChi", 3); values.put("MoTa", "Xây dựng thương hiệu, chiến lược kinh doanh và chuỗi cung ứng ngành thời trang."); values.put("MaNganh", maNganhTKTT); db.insert("MON_HOC", null, values); values.clear();
            values.put("MaMonHoc", "GD601"); values.put("TenMonHoc", "Đồ án Tốt nghiệp (BST Hoàn chỉnh)"); values.put("SoTinChi", 4); values.put("MoTa", "Thiết kế, sản xuất và trình diễn bộ sưu tập cuối khóa."); values.put("MaNganh", maNganhTKTT); db.insert("MON_HOC", null, values); values.clear();


            Log.d("DatabaseHelp", "Đã chèn tổng cộng 40 môn học demo vào MON_HOC.");
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }

        // chi tiết môn hoc

        // --- Bắt đầu Chèn dữ liệu demo cho Bảng SODO_TRUONG (5 Tòa x 12 Phòng = 60 Phòng) ---
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            String[] toaNhaNames = {"A", "B", "C", "D", "E"}; // 5 Tòa nhà
            int totalRoomsInserted = 0;

            for (String toa : toaNhaNames) {
                // Tòa A, B, C: Chủ yếu là phòng học Lý thuyết và Lab
                if (toa.equals("A") || toa.equals("B") || toa.equals("C")) {
                    for (int i = 1; i <= 12; i++) {
                        String maPhong = toa + String.format("%02d", i); // Ví dụ: A01, B12
                        String tenPhong = "Phòng " + toa + "-" + String.valueOf(i);
                        String loaiPhong = "";
                        int sucChua = 0;

                        if (i >= 1 && i <= 8) { // 8 phòng học Lý thuyết
                            loaiPhong = "Lý Thuyết";
                            sucChua = 80 + (i % 3) * 10; // Sức chứa ngẫu nhiên: 80-100
                        } else if (i >= 9 && i <= 11) { // 3 phòng Lab máy tính/Thực hành
                            loaiPhong = "Thực Hành";
                            sucChua = 40 + (i % 2) * 5; // Sức chứa ngẫu nhiên: 40-45
                        } else { // Phòng chức năng nhỏ (VD: Phòng họp, tự học)
                            loaiPhong = "Chức Năng";
                            sucChua = 30;
                        }

                        values.put("MaPhong", maPhong);
                        values.put("TenPhong", tenPhong);
                        values.put("ViTriToaNha", "Tòa nhà " + toa);
                        values.put("SucChua", sucChua);
                        values.put("LoaiPhong", loaiPhong);
                        db.insert("SODO_TRUONG", null, values);
                        values.clear();
                        totalRoomsInserted++;
                    }
                }
                // Tòa D, E: Có thêm Hội trường, Phòng Ngoại ngữ, Thư viện
                else if (toa.equals("D") || toa.equals("E")) {
                    for (int i = 1; i <= 12; i++) {
                        String maPhong = toa + String.format("%02d", i); // Ví dụ: D01, E12
                        String tenPhong = "Phòng " + toa + "-" + String.valueOf(i);
                        String loaiPhong = "";
                        int sucChua = 0;

                        if (i == 1) {
                            loaiPhong = "Hội Trường";
                            tenPhong = "Hội Trường Lớn";
                            sucChua = 300;
                        } else if (i >= 2 && i <= 5) { // 4 phòng học Lý thuyết
                            loaiPhong = "Lý Thuyết";
                            sucChua = 90;
                        } else if (i >= 6 && i <= 8) { // 3 phòng Lab chuyên ngành
                            loaiPhong = "Lab Chuyên Ngành";
                            sucChua = 50;
                        } else if (i == 9) {
                            loaiPhong = "Thư Viện";
                            tenPhong = "Thư Viện Trung Tâm";
                            sucChua = 150;
                        } else if (i == 10) {
                            loaiPhong = "Phòng Ngoại Ngữ";
                            sucChua = 45;
                        } else if (i == 11) {
                            loaiPhong = "Phòng Y Tế";
                            sucChua = 15;
                        } else { // i == 12
                            loaiPhong = "Văn Phòng";
                            tenPhong = "Văn Phòng Ban Giám Hiệu";
                            sucChua = 10;
                        }

                        values.put("MaPhong", maPhong);
                        values.put("TenPhong", tenPhong);
                        values.put("ViTriToaNha", "Tòa nhà " + toa);
                        values.put("SucChua", sucChua);
                        values.put("LoaiPhong", loaiPhong);
                        db.insert("SODO_TRUONG", null, values);
                        values.clear();
                        totalRoomsInserted++;
                    }
                }
            }

            Log.d("DatabaseHelp", "Đã chèn tổng cộng " + totalRoomsInserted + " phòng demo vào SODO_TRUONG.");
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }

        // ---dữ liệu demo cho Bảng GIANG_VIEN
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            String[] maKhoaList = {"SLT", "SMAE", "KDIEN", "FEE", "FIT", "FAA", "FBM", "FCT", "FGD", "LPS", "KHCB"};

            // Dữ liệu ngẫu nhiên
            String[] hoDemNam = {"Nguyễn Văn", "Trần Văn", "Lê Văn", "Phạm Văn", "Hoàng Văn", "Vũ Minh"};
            String[] tenNam = {"An", "Bình", "Cường", "Dũng", "Hải", "Khánh", "Long", "Tài", "Việt", "Thịnh"};
            String[] hoDemNu = {"Nguyễn Thị", "Trần Thị", "Lê Thị", "Phạm Thị", "Hoàng Thu", "Vũ Mai"};
            String[] tenNu = {"Hà", "Hương", "Lan", "Linh", "Ngọc", "Thảo", "Uyên", "Yến", "Phương", "Diệu"};
            String[] trinhDo = {"Tiến sĩ", "Thạc sĩ", "Cử nhân"};
            int lecturerCounter = 1;

            for (String maKhoa : maKhoaList) {
                // Định nghĩa chuyên ngành chính cho mỗi khoa (cho dữ liệu ngẫu nhiên sát thực tế)
                String chuyenNganhChinh;
                switch (maKhoa) {
                    case "SLT": chuyenNganhChinh = "Ngôn ngữ Anh"; break;
                    case "SMAE": chuyenNganhChinh = "Cơ khí chế tạo"; break;
                    case "KDIEN": chuyenNganhChinh = "Kỹ thuật điện"; break;
                    case "FEE": chuyenNganhChinh = "Điện tử viễn thông"; break;
                    case "FIT": chuyenNganhChinh = "Phát triển phần mềm"; break;
                    case "FAA": chuyenNganhChinh = "Kế toán tài chính"; break;
                    case "FBM": chuyenNganhChinh = "Quản trị kinh doanh"; break;
                    case "FCT": chuyenNganhChinh = "Công nghệ hóa học"; break;
                    case "FGD": chuyenNganhChinh = "Thiết kế thời trang"; break;
                    case "LPS": chuyenNganhChinh = "Pháp luật"; break;
                    case "KHCB": chuyenNganhChinh = "Toán học"; break;
                    default: chuyenNganhChinh = "Khoa học tổng hợp"; break;
                }

                // Chèn 30 giảng viên cho mỗi khoa
                for (int j = 1; j <= 30; j++) {
                    // Randomly determine gender
                    boolean isMale = Math.random() < 0.55;

                    String hoTen;
                    String gioiTinh = isMale ? "Nam" : "Nữ";

                    if (isMale) {
                        String hoDem = hoDemNam[(int) (Math.random() * hoDemNam.length)];
                        String ten = tenNam[(int) (Math.random() * tenNam.length)];
                        hoTen = hoDem + " " + ten;
                    } else {
                        String hoDem = hoDemNu[(int) (Math.random() * hoDemNu.length)];
                        String ten = tenNu[(int) (Math.random() * tenNu.length)];
                        hoTen = hoDem + " " + ten;
                    }

                    // Random birth year (1970 - 1995)
                    int namSinh = 1970 + (int) (Math.random() * (1995 - 1970 + 1));
                    String ngaySinh = namSinh + "-" + String.format("%02d", 1 + (int) (Math.random() * 12)) + "-" + String.format("%02d", 1 + (int) (Math.random() * 28));

                    // Random start year (2000 - 2023)
                    int namVaoLam = 2000 + (int) (Math.random() * (2023 - 2000 + 1));
                    String ngayVaoLam = namVaoLam + "-" + String.format("%02d", 1 + (int) (Math.random() * 12)) + "-" + String.format("%02d", 1 + (int) (Math.random() * 28));

                    // Random phone number (09xxxxxxxx)
                    String sdt = "09" + String.format("%08d", (int) (Math.random() * 100000000));

                    // Email (remove spaces, convert to lowercase, limit to 2 parts)
                    String hoTenKhongDau = hoTen.replaceAll("[^\\p{L} ]", "").toLowerCase();
                    String[] nameParts = hoTenKhongDau.split(" ");
                    String emailName = nameParts[nameParts.length - 1];
                    if (nameParts.length > 1) {
                        emailName += nameParts[0].substring(0, 1);
                    }
                    String email = emailName + (j < 10 ? "" : j) + "@" + maKhoa.toLowerCase() + ".edu.vn";
                    email = email.replaceAll(" ", ""); // Loại bỏ khoảng trắng còn sót

                    String trinhDoHocVan = trinhDo[(int) (Math.random() * trinhDo.length)];
                    String maGV = "GV" + String.format("%03d", lecturerCounter) + maKhoa;

                    values.put("MaGV", maGV);
                    values.put("HoTen", hoTen);
                    values.put("NgaySinh", ngaySinh);
                    values.put("GioiTinh", gioiTinh);
                    values.put("SDT", sdt);
                    values.put("Email", email);
                    values.put("TrinhDoHocVan", trinhDoHocVan);
                    values.put("ChuyenNganh", chuyenNganhChinh + " (" + trinhDoHocVan + ")");
                    values.put("NgayVaoLam", ngayVaoLam);
                    values.put("MaKhoa", maKhoa);
                    db.insert("GIANG_VIEN", null, values);
                    values.clear();
                    lecturerCounter++;
                }
            }

            Log.d("DatabaseHelp", "Đã chèn tổng cộng " + (lecturerCounter - 1) + " giảng viên demo vào GIANG_VIEN.");
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }

        // --- Bắt đầu Chèn dữ liệu demo cho Bảng SINH_VIEN (Sử dụng dữ liệu từ LOP_HANH_CHINH) ---
        final int studentsPerClass = 25;
        int totalStudentsInserted = 0;

        // Truy vấn tất cả MaLopHanhChinh đã tạo ở bước trên
        String selectAllLopHanhChinh = "SELECT MaLopHanhChinh, TenLop FROM LOP_HANH_CHINH";
        Cursor cursor = db.rawQuery(selectAllLopHanhChinh, null);

        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            int studentIndex = 1;

            if (cursor.moveToFirst()) {
                do {
                    String maLopHanhChinh = cursor.getString(0);
                    String tenLop = cursor.getString(1);
                    // Chỉ chèn sinh viên vào các lớp đã tồn tại trong LOP_HANH_CHINH
                    for (int i = 1; i <= studentsPerClass; i++) {
                        // Tạo MaSV duy nhất cho mỗi sinh viên (SV_[MaLopHC]_[STT])
                        String maSV = "SV" + maLopHanhChinh + String.format("%03d", i);
                        String hoTen = "Nguyen Van "+ String.format("%02d", i);
                        String gioiTinh = (i % 2 == 0) ? "Nam" : "Nữ";
                        String ngaySinh = "2002-" + String.format("%02d", (i % 12) + 1) + "-" + String.format("%02d", (i % 28) + 1);
                        String sdt = "090" + String.format("%07d", studentIndex);
                        String email = maSV.toLowerCase() + "@hvtc.edu.vn";
                        String diaChi = "Địa chỉ tại " + maLopHanhChinh;

                        values.put("MaSV", maSV);
                        values.put("HoTen", hoTen);
                        values.put("NgaySinh", ngaySinh);
                        values.put("GioiTinh", gioiTinh);
                        values.put("SDT", sdt);
                        values.put("Email", email);
                        values.put("DiaChi", diaChi);
                        values.put("MaLopHanhChinh", maLopHanhChinh); // MaLopHanhChinh chính xác từ bảng LOP_HANH_CHINH
                        db.insert("SINH_VIEN", null, values);
                        values.clear();
                        studentIndex++;
                    }
                    totalStudentsInserted += studentsPerClass;

                } while (cursor.moveToNext());
            }

            db.setTransactionSuccessful();
            Log.d("DatabaseHelp", "Đã chèn thành công " + totalStudentsInserted + " sinh viên vào tất cả các lớp.");

        } finally {
            cursor.close();
            db.endTransaction();
        }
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

            // 9. IT402_HK2_24 (Thứ 5, A04)
            values.put("MaLopGiangDay", "IT402_HK2_24");
            values.put("MaPhong", "A04");
            values.put("ThuTrongTuan", 5);
            values.put("ThoiGianBatDau", "13:00");
            values.put("ThoiGianKetThuc", "15:30");
            values.put("NgayBatDauApDung", "2025-01-20");
            values.put("NgayKetThucApDung", "2025-05-17");
            db.insert("LICH_HOC", null, values);
            values.clear();

            // 10. IT501_HK2_24 (Thứ 6, C02)
            values.put("MaLopGiangDay", "IT501_HK2_24");
            values.put("MaPhong", "C02");
            values.put("ThuTrongTuan", 6);
            values.put("ThoiGianBatDau", "07:00");
            values.put("ThoiGianKetThuc", "09:30");
            values.put("NgayBatDauApDung", "2025-01-20");
            values.put("NgayKetThucApDung", "2025-05-17");
            db.insert("LICH_HOC", null, values);
            values.clear();

            // 11. IT502_HK2_24 (Thứ 7, B11)
            values.put("MaLopGiangDay", "IT502_HK2_24");
            values.put("MaPhong", "B11"); // Phòng Lab
            values.put("ThuTrongTuan", 7);
            values.put("ThoiGianBatDau", "09:45");
            values.put("ThoiGianKetThuc", "12:15");
            values.put("NgayBatDauApDung", "2025-01-20");
            values.put("NgayKetThucApDung", "2025-05-17");
            db.insert("LICH_HOC", null, values);
            values.clear();

            // Thêm một buổi nữa cho lớp Cơ sở Dữ liệu HK1
            // 12. IT301_HK1_24 - Buổi 2 (Thứ 2, B09)
            values.put("MaLopGiangDay", "IT301_HK1_24");
            values.put("MaPhong", "B09");
            values.put("ThuTrongTuan", 2);
            values.put("ThoiGianBatDau", "16:00");
            values.put("ThoiGianKetThuc", "18:30");
            values.put("NgayBatDauApDung", "2024-09-02");
            values.put("NgayKetThucApDung", "2024-12-28");
            db.insert("LICH_HOC", null, values);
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
        if (oldVersion != newVersion) {
            Log.w("DatabaseHelp", "Đang nâng cấp DB...");
            db.execSQL("DROP TABLE IF EXISTS DANH_GIA");
            db.execSQL("DROP TABLE IF EXISTS DANG_KY");
            db.execSQL("DROP TABLE IF EXISTS LICH_HOC");
            db.execSQL("DROP TABLE IF EXISTS LOP_GIANG_DAY");
            db.execSQL("DROP TABLE IF EXISTS SINH_VIEN");
            db.execSQL("DROP TABLE IF EXISTS GIANG_VIEN");
            db.execSQL("DROP TABLE IF EXISTS SODO_TRUONG");
            db.execSQL("DROP TABLE IF EXISTS CHI_TIET_MON_HOC");
            db.execSQL("DROP TABLE IF EXISTS MON_HOC");
            db.execSQL("DROP TABLE IF EXISTS LOP_HANH_CHINH");
            db.execSQL("DROP TABLE IF EXISTS NGANH_HOC");
            db.execSQL("DROP TABLE IF EXISTS KHOA");

            onCreate(db); // Gọi lại onCreate để tạo các bảng mới
        }
    }

}
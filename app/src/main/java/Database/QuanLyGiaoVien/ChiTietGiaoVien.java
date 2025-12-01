package Database.QuanLyGiaoVien;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import Database.DatabaseHelp;

// Lớp này nên quản lý các thao tác lấy, sửa, xóa chi tiết giáo viên
public class ChiTietGiaoVien {
    private DatabaseHelp dbhelp;
    private static final String TAG = "Database/QuanLyGiaoVien";

    // Khai báo một lớp model đơn giản để chứa dữ liệu chi tiết
    public static class GiaoVienDetail {
        public String MaGV;
        public String HoTen;
        public String TenKhoa; // Lấy từ bảng KHOA
        public String SoLopDay; // Giả sử cột này tồn tại hoặc được tính toán
        public String NgaySinh;
        public String GioiTinh;
        public String SDT;
        public String Email;
        public String TrinhDoHocVan;
        public String ChuyenNganh;
        public String NgayVaoLam;
    }

    public ChiTietGiaoVien(Context context){
        this.dbhelp = new DatabaseHelp(context);
    }


    private String getStringOrEmpty(Cursor cursor, String columnName) {
        try {
            int columnIndex = cursor.getColumnIndex(columnName);
            if (columnIndex >= 0) {
                return cursor.getString(columnIndex);
            }
        } catch (Exception e) {
            // Log nếu có lỗi nghiêm trọng (ví dụ: lỗi đọc dữ liệu)
            Log.e(TAG, "Lỗi khi đọc cột '" + columnName + "': " + e.getMessage());
        }
        // Trả về rỗng nếu cột không tồn tại hoặc có lỗi
        return "";
    }

    // Phương thức đã sửa lỗi an toàn index
    public GiaoVienDetail getChiTietGiaoVien(String maGV){
        GiaoVienDetail detail = null;
        SQLiteDatabase db = dbhelp.getReadableDatabase();
        Cursor cursor = null;

        String selectQuery = "SELECT " +
                "GV.*, " + // Lấy tất cả cột từ GIANG_VIEN
                "K.TenKhoa " +
                "FROM GIANG_VIEN AS GV " +
                "INNER JOIN KHOA AS K ON GV.MaKhoa = K.MaKhoa " +
                "WHERE GV.MaGV = ?";

        try {
            cursor = db.rawQuery(selectQuery, new String[]{maGV});
            if (cursor.moveToFirst()) {
                detail = new GiaoVienDetail();

                // 🌟 Đã kiểm tra và thấy HoTen thiếu, đã bổ sung để hiển thị đúng
                detail.MaGV = getStringOrEmpty(cursor, "MaGV");
                detail.HoTen = getStringOrEmpty(cursor, "HoTen"); // Bổ sung
                detail.NgaySinh = getStringOrEmpty(cursor, "NgaySinh");
                detail.GioiTinh = getStringOrEmpty(cursor, "GioiTinh");
                detail.SDT = getStringOrEmpty(cursor, "SDT");
                detail.Email = getStringOrEmpty(cursor, "Email");
                detail.TrinhDoHocVan = getStringOrEmpty(cursor, "TrinhDoHocVan");
                detail.ChuyenNganh = getStringOrEmpty(cursor, "ChuyenNganh");
                detail.NgayVaoLam = getStringOrEmpty(cursor, "NgayVaoLam");
                detail.TenKhoa = getStringOrEmpty(cursor, "TenKhoa"); // Cột từ bảng JOIN

                // Cột giả định/tĩnh - **Cần tính toán số lớp thực tế**
                detail.SoLopDay = "10 lớp";

                // Kiểm tra tính hợp lệ cơ bản (ví dụ: MaGV không được rỗng)
                if (detail.MaGV.isEmpty()) {
                    Log.e(TAG, "LỖI: MaGV bị rỗng sau khi truy vấn.");
                    detail = null;
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi lấy chi tiết giáo viên: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return detail;
    }
    // sua thong tin giao vien
    public boolean updateGiaoVien(GiaoVienDetail gv) {
        SQLiteDatabase db = dbhelp.getWritableDatabase();
        ContentValues values = new ContentValues();

        // 🌟 Chỉ cập nhật các trường có thể sửa
        values.put("HoTen", gv.HoTen);
        values.put("NgaySinh", gv.NgaySinh);
        values.put("GioiTinh", gv.GioiTinh);
        values.put("SDT", gv.SDT);
        values.put("Email", gv.Email);
        values.put("TrinhDoHocVan", gv.TrinhDoHocVan);
        values.put("ChuyenNganh", gv.ChuyenNganh);
        // values.put("MaKhoa", gv.MaKhoa); // Cần Mã Khoa nếu muốn sửa khoa

        int rowsAffected = db.update("GIANG_VIEN", values, "MaGV = ?", new String[]{gv.MaGV});

        return rowsAffected > 0;
    }


    // 3. XÓA GIÁO VIÊN
    public boolean deleteGiaoVien(String maGV) {
        SQLiteDatabase db = dbhelp.getWritableDatabase();

        int rowsAffected = db.delete("GIANG_VIEN", "MaGV = ?", new String[]{maGV});

        return rowsAffected > 0;
    }
    public List<String> getAllKhoaNames(){
        List<String> khoanames = new ArrayList<>();
        SQLiteDatabase db = dbhelp.getReadableDatabase();
        String selectQuery = "SELECT MaKhoa, TenKhoa FROM KHOA ORDER BY TenKhoa";
        Cursor cursor = null;
        try{
            cursor = db.rawQuery(selectQuery, null);
            int tenkhoaIndex = cursor.getColumnIndex("TenKhoa");
            if(tenkhoaIndex < 0){
                Log.e(TAG, "Lỗi: Không tìm thấy cột TenKhoa.");
                return khoanames;
            }
            if(cursor.moveToFirst()){
                do{
                    String tenkhoa = cursor.getString(tenkhoaIndex);
                    khoanames.add(tenkhoa);
                }while (cursor.moveToNext());
            }
        }catch (Exception e){
            Log.e(TAG, "Lỗi truy vấn thông tin Khoa: " + e.getMessage());
        }
        finally {
            if (cursor != null) {
                cursor.close();
            }
        }


        if (khoanames.isEmpty()) {
            khoanames.add("Không tìm thấy Khoa");
        }

        return khoanames;
    }

    // Hàm trợ giúp để lấy MaKhoa từ TenKhoa
    private String getMaKhoaFromTenKhoa(String tenKhoa) {
        SQLiteDatabase db = dbhelp.getReadableDatabase();
        Cursor cursor = null;
        String maKhoa = null;
        String selectQuery = "SELECT MaKhoa FROM KHOA WHERE TenKhoa = ?";

        try {
            cursor = db.rawQuery(selectQuery, new String[]{tenKhoa});
            if (cursor.moveToFirst()) {
                // Đảm bảo cột MaKhoa tồn tại
                maKhoa = getStringOrEmpty(cursor, "MaKhoa");
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi lấy Mã Khoa: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return maKhoa; // Trả về null nếu không tìm thấy
    }
    public long addGiaoVien(GiaoVienDetail giaoVien) {
        SQLiteDatabase db = dbhelp.getWritableDatabase();
        ContentValues values = new ContentValues();

        // 1. Lấy MaKhoa từ TenKhoa được chọn
        String maKhoa = getMaKhoaFromTenKhoa(giaoVien.TenKhoa); // Sử dụng TenKhoa từ GiaoVienDetail

        if (maKhoa == null) {
            Log.e(TAG, "LỖI: Không tìm thấy Mã Khoa cho Tên Khoa: " + giaoVien.TenKhoa);
            return -1; // Báo lỗi nếu không tìm được MaKhoa
        }

        // 2. Điền dữ liệu vào ContentValues
        values.put("MaGV", giaoVien.MaGV);
        values.put("HoTen", giaoVien.HoTen);
        values.put("NgaySinh", giaoVien.NgaySinh);
        values.put("GioiTinh", giaoVien.GioiTinh);
        values.put("SDT", giaoVien.SDT);
        values.put("Email", giaoVien.Email);
        values.put("TrinhDoHocVan", giaoVien.TrinhDoHocVan);
        values.put("ChuyenNganh", giaoVien.ChuyenNganh);
        values.put("NgayVaoLam", giaoVien.NgayVaoLam);
        values.put("MaKhoa", maKhoa); // Cần Mã Khoa để liên kết

        long newRowId = -1;
        try {
            // 3. Thực hiện INSERT
            newRowId = db.insert("GIANG_VIEN", null, values);
            if (newRowId == -1) {
                Log.e(TAG, "Lỗi khi chèn dữ liệu vào bảng GIANG_VIEN.");
            }
        } catch (Exception e) {
            Log.e(TAG, "EXCEPTION khi thêm Giáo Viên: " + e.getMessage());
        }
        return newRowId; // Trả về ID của hàng mới (hoặc -1 nếu thất bại)
    }
}
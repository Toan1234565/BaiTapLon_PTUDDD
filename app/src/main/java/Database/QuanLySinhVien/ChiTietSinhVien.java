package Database.QuanLySinhVien;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import Database.DatabaseHelp;

public class ChiTietSinhVien {
    private DatabaseHelp dbHelp;
    private static final String TAG = "Database/QuanLySinhVien";

    public ChiTietSinhVien(Context context){
        this.dbHelp = new DatabaseHelp(context);
    }

    public static class SinhVienDetail{
        public String MaSV;
        public String TenSV; // HoTen
        public String TenKhoa; // TenKhoa từ JOIN
        public String NgaySinh;
        public String GioiTinh;
        public String SDT;
        public String LopHoc; // TenLop từ JOIN
        public String Email;
        public String DiaChi;
    }

    private  String getStringOrEmpty(Cursor cursor, String columnName){
        try{
            int colimnIndex = cursor.getColumnIndex(columnName);
            if(colimnIndex >= 0){
                return cursor.getString(colimnIndex);
            }
        }catch (Exception e){
            // Bỏ log để tránh spam console khi cột không tồn tại
        }
        return "";
    }

    public SinhVienDetail getChiTietSinhVien(String maSV){
        SinhVienDetail detail = null;
        SQLiteDatabase db = dbHelp.getReadableDatabase();
        Cursor cursor = null;

        String selectQuery = "SELECT " +
                "SV.MaSV, SV.HoTen, SV.NgaySinh, SV.GioiTinh, SV.SDT, SV.Email, SV.DiaChi, " +
                "L.TenLop, " +
                "K.TenKhoa " +
                "FROM SINH_VIEN AS SV " +
                "INNER JOIN LOP_HANH_CHINH AS L ON SV.MaLopHanhChinh = L.MaLopHanhChinh " +
                "INNER JOIN NGANH_HOC AS N ON L.MaNganh = N.MaNganh " +
                "INNER JOIN KHOA AS K ON N.MaKhoa = K.MaKhoa " +
                "WHERE SV.MaSV = ?";

        try{
            cursor = db.rawQuery(selectQuery, new String[]{maSV});
            if(cursor.moveToFirst()){
                detail = new SinhVienDetail();

                // Ánh xạ dữ liệu
                detail.MaSV = getStringOrEmpty(cursor,"MaSV");
                detail.TenSV = getStringOrEmpty(cursor,"HoTen"); // Tên SV được lưu là HoTen trong DB
                detail.NgaySinh = getStringOrEmpty(cursor,"NgaySinh");
                detail.GioiTinh = getStringOrEmpty(cursor,"GioiTinh");
                detail.SDT = getStringOrEmpty(cursor,"SDT");
                detail.Email = getStringOrEmpty(cursor,"Email");
                detail.DiaChi = getStringOrEmpty(cursor,"DiaChi");

                // Cột JOIN
                detail.LopHoc = getStringOrEmpty(cursor,"TenLop"); // Lấy TenLop
                detail.TenKhoa = getStringOrEmpty(cursor,"TenKhoa"); // Lấy TenKhoa

                if(detail.MaSV.isEmpty()){
                    Log.e(TAG, "LỖI: MaSV bị rỗng sau khi truy vấn.");
                    detail = null;
                }
            }
        }catch (Exception e) {
            Log.e(TAG, "Lỗi khi lấy chi tiết sinh viên: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return detail;
    }
}

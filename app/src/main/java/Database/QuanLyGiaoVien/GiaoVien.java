package Database.QuanLyGiaoVien;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.health.connect.datatypes.OvulationTestRecord;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import Database.DatabaseHelp;

public class GiaoVien {
    private  DatabaseHelp dbHelper;
    private static final String TAG = "Database/QuanLyGiaoVien";
    public GiaoVien(Context context){
        this.dbHelper = new DatabaseHelp(context);
    }
    // lấy danh sách giáo viên
    public List<String> getAllGVNames(){
        List<String> danhSachGV =new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String selectQuery = "SELECT " +
                "GV.MaGV, " +
                "GV.HoTen, " +
                "K.TenKhoa " +
                "FROM GIANG_VIEN AS GV " +
                "INNER JOIN KHOA AS K ON GV.MaKhoa = K.MaKhoa " +
                "ORDER BY GV.HoTen";

        Cursor cursor = null;
        try{
            cursor = db.rawQuery(selectQuery, null);
            if(cursor.moveToFirst()){
                int maGVIndex = cursor.getColumnIndex("MaGV");
                int hoTenIndex = cursor.getColumnIndex("HoTen");
                int tenKhoaIndex = cursor.getColumnIndex("TenKhoa");
                if(maGVIndex <0 ||hoTenIndex < 0||tenKhoaIndex < 0 ){
                    Log.d(TAG, "Loi khong tim thay cot magv hoac ho ten nao trong cursor");
                    return danhSachGV;
                }
                do{
                    String maGV = cursor.getString(maGVIndex);
                    String tenGV = cursor.getString(hoTenIndex);
                    String tenKhoa = cursor.getString(tenKhoaIndex);
                    String thongtin = maGV + " - " + tenGV + " - " + tenKhoa;

                    danhSachGV.add(thongtin);
                }while (cursor.moveToNext());
            }
        }catch (Exception e){
            Log.e(TAG, "Lỗi truy vấn tên giao vien: " + e.getMessage());
        }finally {
            // Đảm bảo đóng Cursor và Database để giải phóng tài nguyên
            if(cursor != null){
                cursor.close();
            }
            if(db != null){
                //db.close(); // Thường không đóng db ở đây nếu bạn đang sử dụng Singleton cho DatabaseHelp,
                // nhưng nếu DatabaseHelp không phải Singleton, nên đóng.
                // Tôi sẽ giữ nguyên logic đóng/mở của bạn trừ khi có thêm thông tin về DatabaseHelp.
            }
        }
        return  danhSachGV;
    }
    // thực hiện lọc giáo viên theo khoa
    public List<String> getGiaovienByMaKhoa(String maKhoa){
        List<String> danhSachGV = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try{
            db = dbHelper.getReadableDatabase();

            String selectQuery = "SELECT " +
                    "GV.MaGV, " +
                    "GV.HoTen, " +
                    "K.TenKhoa " +
                    "FROM GIANG_VIEN AS GV " +
                    "INNER JOIN KHOA AS K ON GV.MaKhoa = K.MaKhoa " +
                    "WHERE GV.MaKhoa = ? " + // Lọc theo MaKhoa
                    "ORDER BY GV.HoTen";
            // su dung tham so thay the cho ma khoa de tranh loi SQL
            String[]  selectionArgs = {maKhoa};
            cursor = db.rawQuery(selectQuery, selectionArgs);
            if(cursor.moveToFirst()){
                int maGVIndex = cursor.getColumnIndex("MaGV");
                int hoTenIndex = cursor.getColumnIndex("HoTen");
                if(maGVIndex < 0 || hoTenIndex < 0){
                    return danhSachGV;
                }
                do{
                    String maGV = cursor.getString(maGVIndex);
                    String tenGV = cursor.getString(hoTenIndex);
                    String thongtin = maGV + "-" + tenGV;
                    danhSachGV.add(thongtin);
                }while (cursor.moveToNext());
            }
        }catch (Exception e){
            Log.e(TAG, "Lỗi truy vấn giáo viên theo khoa: " + e.getMessage());
        }
        finally {
            if(cursor != null){
                cursor.close();
            }
        }
        return danhSachGV;
    }
    //hiện thị danh sách tên khoa
    public List<String> getAllKhoaNames(){
        List<String> khoanames = new ArrayList<>();
        khoanames.add("Tất cả Khoa"); // Đã sửa lỗi chính tả Tat ca khoa -> Tất cả Khoa

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // 🌟 SỬA LỖI CÚ PHÁP: FORM -> FROM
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
        return khoanames;
    }
    // 🌟 THÊM PHƯƠNG THỨC HỖ TRỢ ĐỂ LẤY MÃ KHOA TỪ TÊN KHOA
    public String getMaKhoaFromTenKhoa(String tenKhoa) {
        if (tenKhoa.equals("Tất cả Khoa")) {
            return "";
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String maKhoa = "";
        Cursor cursor = null;

        try {
            String selectQuery = "SELECT MaKhoa FROM KHOA WHERE TenKhoa = ?";
            cursor = db.rawQuery(selectQuery, new String[]{tenKhoa});

            if (cursor.moveToFirst()) {
                maKhoa = cursor.getString(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi lấy Mã Khoa từ Tên Khoa: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return maKhoa;
    }
}

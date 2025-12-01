package Database.QuanLySinhVien;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import android.content.Context;

import java.util.ArrayList;
import java.util.List;

import Database.DatabaseHelp;

public class SinhVien {
    private final DatabaseHelp dbHelper;
    private final String TAG = "QuanLySinhVien";

    public SinhVien(Context context){
        this. dbHelper = new DatabaseHelp(context);
    }


    private String getMaLop(SQLiteDatabase db, String tenLop){
        String maLop = "";
        Cursor cursor = null;
        try{
            // Dùng MaLopHanhChinh và LOP_HANH_CHINH
            cursor = db.rawQuery("SELECT MaLopHanhChinh FROM LOP_HANH_CHINH WHERE TenLop = ?", new String[]{tenLop});
            if(cursor.moveToFirst()){
                maLop = cursor.getString(0);
            }

        }catch (Exception e){
            Log.d(TAG, "Lỗi lấy Mã Lớp Hành Chính: "+  e.getMessage());
        }
        finally {
            if(cursor != null){
                cursor.close();
            }
        }
        return maLop;
    }

    // Lớp DTO để lưu thông tin sinh viên (Sử dụng static để truy cập từ ngoài)
    public static class SinhVienInfo{
        public String maSV;
        public String hoTen;
        public SinhVienInfo(String maSV, String hoTen){
            this.maSV = maSV;
            this.hoTen = hoTen;
        }
        @Override
        public String toString(){
            return hoTen+"-"+maSV;
        }
    }


    public List<SinhVienInfo> getSinhVienByTenLop(String tenLop){
        List<SinhVienInfo> danhSachSV = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;

        String maLop = getMaLop(db, tenLop);
        if(maLop.isEmpty()){
            Log.w(TAG, "Không tìm thấy Mã Lớp cho tên: " + tenLop);
            return danhSachSV;
        }

        String selectQuery = "SELECT MaSV, HoTen FROM SINH_VIEN WHERE MaLopHanhChinh = ? ORDER BY HoTen";
        try{
            cursor = db.rawQuery(selectQuery, new String[]{maLop});
            if(cursor.moveToFirst()){
                do{
                    String maSV = cursor.getString(0);
                    String hoTen = cursor.getString(1);
                    danhSachSV.add(new SinhVienInfo(maSV, hoTen));
                }while (cursor.moveToNext());
            }
        }catch (Exception e){
            Log.e(TAG, "Lỗi truy vấn sinh viên theo lớp: " + e.getMessage());

        }finally {
            if(cursor != null){
                cursor.close();
            }

        }
        return danhSachSV;
    }


    public Object[] getLopInfo(String tenLop){
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        String maLop = "";
        int soLuong = 0;

        // Truy vấn MaLopHanhChinh và đếm số lượng SV
        String query = "SELECT T1.MaLopHanhChinh, COUNT(T2.MaSV) " +
                "FROM LOP_HANH_CHINH AS T1 " +
                "LEFT JOIN SINH_VIEN AS T2 ON T1.MaLopHanhChinh = T2.MaLopHanhChinh " +
                "WHERE T1.TenLop = ?";
        try{
            cursor = db.rawQuery(query, new String[]{tenLop});
            if(cursor.moveToFirst()){
                maLop = cursor.getString(0);
                soLuong = cursor.getInt(1);
            }
        }catch (Exception e){
            Log.e(TAG, "Lỗi lấy thông tin lớp: " + e.getMessage());
        } finally {
            if(cursor != null){
                cursor.close();
            }
        }
        // Trả về một mảng chứa Mã Lớp và Số lượng SV
        return new Object[]{maLop, soLuong};
    }
}
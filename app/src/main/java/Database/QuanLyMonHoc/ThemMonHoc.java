package Database.QuanLyMonHoc;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import androidx.graphics.shapes.Shapes_androidKt;

import java.util.ArrayList;
import java.util.List;

import Database.DatabaseHelp;

public class ThemMonHoc {
    private DatabaseHelp dbHeplper;
    private static final String TAG = "Database/QuanLyMonHoc";

    public ThemMonHoc(Context context) {
        this.dbHeplper = new DatabaseHelp(context);
    }
    public SQLiteDatabase getWritableDatabase() {
        return dbHeplper.getWritableDatabase();
    }
    // phương thức chèn dữu liệu môn học vào bảng MON_HOC
    public boolean insertMonHoc(String maMonHoc, String tenMonHoc, int soTinChi, String moTa, String maNganh){
        SQLiteDatabase db = dbHeplper.getWritableDatabase();
        android.content.ContentValues values = new android.content.ContentValues();
        long result = -1;
        try{
            values.put("MaMonHoc", maMonHoc);
            values.put("TenMonHoc",tenMonHoc);
            values.put("SoTinChi",soTinChi);
            values.put("MoTa",moTa);
            values.put("MaNganh",maNganh);

            result = db.insert("MON_HOC",null, values);
            Log.d(TAG, "ket qua chen mon hoc cho " + maMonHoc + ": " + result);

        }catch (Exception e){
            Log.d(TAG, "Loi khi chen mon hoc: " + e.getMessage());
        }
        return result !=-1;
    }
    public boolean insertChiTietMonHoc(String maChiTiet, String maMonHoc, String thongTin){
        if(maChiTiet == null || maChiTiet.trim().isEmpty() || thongTin == null || thongTin.trim().isEmpty()){
            Log.d(TAG, "Bỏ qua chèn CHI_TIET_MON_HOC do thiếu dữ liệu.");
            return true; // Coi như thành công vì đây là tùy chọn
        }
        SQLiteDatabase db = dbHeplper.getWritableDatabase();
        android.content.ContentValues values = new android.content.ContentValues();
        long result = -1;
        try{
            values.put("MaChiTiet", maChiTiet);
            values.put("MaMonHoc", maMonHoc);
            values.put("ThongTinChiTiet", thongTin);

            result = db.insert("CHI_TIET_MON_HOC", null, values);
            Log.d(TAG, "Kết quả chèn CHI_TIET_MON_HOC cho " + maMonHoc + ": " + result);
        }catch (Exception e){
            Log.e(TAG, "Lỗi khi chèn CHI_TIET_MON_HOC: " + e.getMessage());
        }
        return result !=-1;
    }

    // Phương thức mới: Lấy danh sách Tên Ngành để hiển thị trên Spinner
    public List<String> getAllTenNganh() {
        List<String> tenNganhList = new ArrayList<>();
        SQLiteDatabase db = dbHeplper.getReadableDatabase();
        Cursor cursor = null;
        try {
            // Lấy TenNganh từ bảng NGANH_HOC
            String selectQuery = "SELECT TenNganh FROM NGANH_HOC ORDER BY TenNganh";
            cursor = db.rawQuery(selectQuery, null);
            if (cursor.moveToFirst()) {
                int tenNganhIndex = cursor.getColumnIndex("TenNganh");
                do {
                    tenNganhList.add(cursor.getString(tenNganhIndex));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi truy vấn Tên Ngành: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return tenNganhList;
    }

    // Phương thức mới: Lấy Mã Ngành từ Tên Ngành đã chọn
    public String getMaNganhFromTenNganh(String tenNganh) {
        SQLiteDatabase db = dbHeplper.getReadableDatabase();
        String maNganh = "";
        Cursor cursor = null;

        try {
            String selectQuery = "SELECT MaNganh FROM NGANH_HOC WHERE TenNganh = ?";
            // Thực hiện truy vấn với Tên Ngành đã chọn
            cursor = db.rawQuery(selectQuery, new String[]{tenNganh});

            if (cursor.moveToFirst()) {
                maNganh = cursor.getString(0); // Lấy cột đầu tiên (MaNganh)
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi lấy Mã Ngành từ Tên Ngành: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return maNganh;
    }

}

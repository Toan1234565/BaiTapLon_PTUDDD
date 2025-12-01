package Database.QuanLySinhVien;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import Database.DatabaseHelp;

public class CacKhoa {
    private final DatabaseHelp dbHelper;
    private static final String TAG = "QuanLyCacKhoa";

    // Constructor nhận Context để khởi tạo DatabaseHelp
    public CacKhoa(Context context) {
        // Tạo một instance của DatabaseHelp
        this.dbHelper = new DatabaseHelp(context);
    }
    public List<String> getAllKhoaNames(){
        List<String> khoaNames = new ArrayList<>();
        // Lấy cơ sở dữ liệu có thể đọc được thông qua dbHelper
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String selectQuery = "SELECT TenKhoa FROM KHOA ORDER BY TenKhoa";
        Cursor cursor = null;
        try{
            cursor = db.rawQuery(selectQuery, null);
            if(cursor.moveToFirst()){
                do{
                    khoaNames.add(cursor.getString(0));
                }while (cursor.moveToNext());
            }
        }catch (Exception e){
            // Sử dụng TAG của lớp hiện tại để log
            Log.e(TAG, "Lỗi truy vấn tên Khoa: " + e.getMessage());
        }
        finally {
            if (cursor != null) {
                cursor.close();
            }

        }
        return khoaNames;
    }
    public List<String> getAllKhoaHocForKhoa(String tenKhoa) {
        List<String> khoaHocList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;

        // B1: Lấy Mã Khoa
        String maKhoa = getMaKhoa(db, tenKhoa);
        if (maKhoa.isEmpty()) {
            return khoaHocList;
        }

        // B2: Truy vấn distinct KhoaHoc trong LOP_HANH_CHINH thuộc MaKhoa đó
        String selectQuery = "SELECT DISTINCT T1.KhoaHoc " +
                "FROM LOP_HANH_CHINH AS T1 " +
                "INNER JOIN NGANH_HOC AS T2 ON T1.MaNganh = T2.MaNganh " +
                "WHERE T2.MaKhoa = ?";

        try {
            cursor = db.rawQuery(selectQuery, new String[]{maKhoa});
            if (cursor.moveToFirst()) {
                do {
                    khoaHocList.add(cursor.getString(0));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DatabaseHelp", "Lỗi truy vấn Khóa học theo Khoa: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        // Sắp xếp giảm dần (K5, K4,...) để Khóa mới nhất luôn ở đầu
        Collections.sort(khoaHocList, new Comparator<String>() {
            @Override
            public int compare(String k1, String k2) {
                try {
                    // Tách số từ chuỗi (ví dụ: "K5" -> 5)
                    int num1 = Integer.parseInt(k1.substring(1));
                    int num2 = Integer.parseInt(k2.substring(1));
                    return Integer.compare(num2, num1); // So sánh giảm dần
                } catch (NumberFormatException e) {
                    // Xử lý trường hợp không phải là format "K[số]" (nếu có)
                    return k1.compareTo(k2);
                }
            }
        });

        return khoaHocList;
    }
    private String getMaKhoa(SQLiteDatabase db, String tenKhoa) {
        String maKhoa = "";
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT MaKhoa FROM KHOA WHERE TenKhoa = ?", new String[]{tenKhoa});
            if (cursor.moveToFirst()) {
                maKhoa = cursor.getString(0);
            }
        } catch (Exception e) {
            Log.e("DatabaseHelp", "Lỗi lấy MaKhoa: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return maKhoa;
    }

    public List<String> getAllNganhNamesForKhoa(String tenKhoa) {
        List<String> nganhNames = new ArrayList<>();
        // Thêm tùy chọn để xem tất cả các ngành
        nganhNames.add("Tất cả ngành");
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;

        // B1: Lấy Mã Khoa
        String maKhoa = getMaKhoa(db, tenKhoa);
        if (maKhoa.isEmpty()) {
            return nganhNames;
        }

        // B2: Truy vấn TenNganh trong NGANH_HOC thuộc MaKhoa đó
        String selectQuery = "SELECT TenNganh FROM NGANH_HOC WHERE MaKhoa = ? ORDER BY TenNganh";

        try {
            cursor = db.rawQuery(selectQuery, new String[]{maKhoa});
            if (cursor.moveToFirst()) {
                do {
                    nganhNames.add(cursor.getString(0));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DatabaseHelp", "Lỗi truy vấn Tên Ngành theo Khoa: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return nganhNames;
    }



    public List<String> getLopHocByKhoaKhoaHocAndNganh(String tenKhoa, String khoaHoc, String tenNganh) {
        List<String> lophocCQ = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;

        // B1: Lấy Mã Khoa (MaKhoa) từ TenKhoa
        String maKhoa = getMaKhoa(db, tenKhoa);
        if (maKhoa.isEmpty()) {
            Log.w("DatabaseHelp", "Không tìm thấy Mã Khoa cho tên: " + tenKhoa);
            return lophocCQ;
        }

        // B2: Xây dựng truy vấn
        String selectQuery;
        String[] selectionArgs;

        if ("Tất cả ngành".equals(tenNganh)) {
            // Lọc theo Khoa và Khóa Học (bỏ qua Ngành)
            selectQuery = "SELECT T1.TenLop " +
                    "FROM LOP_HANH_CHINH AS T1 " +
                    "INNER JOIN NGANH_HOC AS T2 ON T1.MaNganh = T2.MaNganh " +
                    "WHERE T2.MaKhoa = ? AND T1.KhoaHoc = ? " +
                    "ORDER BY T1.TenLop";
            selectionArgs = new String[]{maKhoa, khoaHoc};
            Log.d("DatabaseHelp", "Truy vấn TẤT CẢ ngành. Query: " + selectQuery);
        } else {
            // Lọc theo Khoa, Khóa Học và Ngành
            selectQuery = "SELECT T1.TenLop " +
                    "FROM LOP_HANH_CHINH AS T1 " +
                    "INNER JOIN NGANH_HOC AS T2 ON T1.MaNganh = T2.MaNganh " +
                    "WHERE T2.MaKhoa = ? AND T1.KhoaHoc = ? AND T2.TenNganh = ? " +
                    "ORDER BY T1.TenLop";
            selectionArgs = new String[]{maKhoa, khoaHoc, tenNganh};
            Log.d("DatabaseHelp", "Truy vấn ngành cụ thể: " + tenNganh + ". Query: " + selectQuery);
        }


        try {
            cursor = db.rawQuery(selectQuery, selectionArgs);

            if (cursor.moveToFirst()) {
                do {
                    String tenlop = cursor.getString(0);
                    lophocCQ.add(tenlop);
                } while (cursor.moveToNext());
            }
            Log.d("DatabaseHelp", "Truy vấn lớp học thành công. Số lớp tìm thấy: " + lophocCQ.size() + " (Khoa: " + tenKhoa + ", Khóa: " + khoaHoc + ", Ngành: " + tenNganh + ")");
        } catch (Exception e) {
            Log.e("DatabaseHelp", "Lỗi truy vấn lớp theo MaKhoa/KhoaHoc/TenNganh: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return lophocCQ;
    }




    // Hàm cũ (tên không rõ ràng) đã được thay thế bằng getLopHocByKhoaKhoaHocAndNganh
    @Deprecated
    public List<String> getLopHocByKhoa(String tenKhoa){
        // Hàm này sẽ không còn sử dụng trong logic mới, nhưng giữ lại để tương thích.
        return new ArrayList<>();
    }

    // Hàm cũ (chỉ lọc theo Khoa và Khóa Học) đã được thay thế bằng getLopHocByKhoaKhoaHocAndNganh
    @Deprecated
    public List<String> getLopHocByKhoaAndKhoaHoc(String tenKhoa, String khoaHoc) {
        // Gọi hàm mới với tham số Ngành là "Tất cả ngành"
        return getLopHocByKhoaKhoaHocAndNganh(tenKhoa, khoaHoc, "Tất cả ngành");
    }
}

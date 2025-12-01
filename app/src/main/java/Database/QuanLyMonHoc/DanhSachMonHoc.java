package Database.QuanLyMonHoc;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import Database.DatabaseHelp;

public class DanhSachMonHoc {
    private DatabaseHelp dbHeplper;
    private static final String TAG = "Database/QuanLyMonHoc";

    public DanhSachMonHoc(Context context) {
        this.dbHeplper = new DatabaseHelp(context);
    }

    public List<String> getAllMonHocDetails(String maNganh, String searchQuery) {
        List<String> danhSachMH = new ArrayList<>();
        SQLiteDatabase db = dbHeplper.getReadableDatabase();
        Cursor cursor = null;

        try {
            StringBuilder selectQuery = new StringBuilder();
            selectQuery.append("SELECT ");
            selectQuery.append("MH.MaMonHoc, MH.TenMonHoc, MH.SoTinChi, N.TenNganh, CTMH.ThongTinChiTiet ");
            selectQuery.append("FROM MON_HOC AS MH ");
            // Đã sửa tên bảng NGANH thành NGANH_HOC theo định nghĩa trong DatabaseHelp
            selectQuery.append("INNER JOIN NGANH_HOC AS N ON MH.MaNganh = N.MaNganh ");
            selectQuery.append("LEFT JOIN CHI_TIET_MON_HOC AS CTMH ON MH.MaMonHoc = CTMH.MaMonHoc ");

            List<String> selectionArgs = new ArrayList<>();
            StringBuilder whereClause = new StringBuilder();

            // 1. Lọc theo Mã Ngành
            if (maNganh != null && !maNganh.isEmpty()) {
                whereClause.append("WHERE MH.MaNganh = ? ");
                selectionArgs.add(maNganh);
            }

            // 2. Tìm kiếm theo Tên/Mã Môn Học
            if (searchQuery != null && !searchQuery.trim().isEmpty()) {
                String likePattern = "%" + searchQuery.trim() + "%";
                if (whereClause.length() == 0) {
                    whereClause.append("WHERE ");
                } else {
                    whereClause.append("AND ");
                }
                whereClause.append("(MH.TenMonHoc LIKE ? OR MH.MaMonHoc LIKE ?) ");
                selectionArgs.add(likePattern);
                selectionArgs.add(likePattern);
            }

            selectQuery.append(whereClause.toString());
            selectQuery.append("ORDER BY MH.TenMonHoc");

            String[] args = selectionArgs.toArray(new String[0]);
            cursor = db.rawQuery(selectQuery.toString(), args);

            if (cursor.moveToFirst()) {
                // Lấy index của các cột
                int maMonIndex = cursor.getColumnIndex("MaMonHoc");
                int tenMonIndex = cursor.getColumnIndex("TenMonHoc");
                int soTinChiIndex = cursor.getColumnIndex("SoTinChi");
                int tenNganhIndex = cursor.getColumnIndex("TenNganh");
                int chiTietIndex = cursor.getColumnIndex("ThongTinChiTiet");


                if (maMonIndex < 0 || tenMonIndex < 0 || soTinChiIndex < 0 || tenNganhIndex < 0) {
                    Log.d(TAG, "Lỗi: Không tìm thấy cột cần thiết trong Cursor.");
                    return danhSachMH;
                }

                do {
                    String maMonHoc = cursor.getString(maMonIndex);
                    String tenMonHoc = cursor.getString(tenMonIndex);
                    String soTinChi = cursor.getString(soTinChiIndex);
                    String tenNganh = cursor.getString(tenNganhIndex);
                    // Lấy thông tin chi tiết, có thể là null
                    String chiTiet = cursor.getString(chiTietIndex);
                    if (chiTiet == null || chiTiet.isEmpty()) {
                        chiTiet = "(Không có chi tiết)";
                    }
                    // Định dạng thông tin hiển thị chi tiết hơn
                    String thongtin = "Mã: " + maMonHoc + "\n" +
                            "Tên: " + tenMonHoc + "\n" +
                            "Tín Chỉ: " + soTinChi + "\n" +
                            "Ngành: " + tenNganh;

                    danhSachMH.add(thongtin);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi truy vấn môn học: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            // Không đóng db ở đây nếu bạn đang dùng Singleton
        }
        return danhSachMH;
    }

    public List<String> getAllNganhNames() {
        List<String> nganhNames = new ArrayList<>();
        nganhNames.add("Tất cả Ngành"); // Tùy chọn mặc định
        SQLiteDatabase db = dbHeplper.getReadableDatabase();
        Cursor cursor = null;

        try {
            String selectQuery = "SELECT TenNganh FROM NGANH_HOC ORDER BY TenNganh";
            cursor = db.rawQuery(selectQuery, null);
            int tenNganhIndex = cursor.getColumnIndex("TenNganh");

            if (tenNganhIndex < 0) {
                Log.e(TAG, "Lỗi: Không tìm thấy cột TenNganh.");
                return nganhNames;
            }

            if (cursor.moveToFirst()) {
                do {
                    String tenNganh = cursor.getString(tenNganhIndex);
                    nganhNames.add(tenNganh);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi truy vấn tên Ngành: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return nganhNames;
    }

    public String getMaNganhFromTenNganh(String tenNganh) {
        if (tenNganh.equals("Tất cả Ngành")) {
            return ""; // Trả về rỗng để getAllMonHocDetails() không lọc
        }

        SQLiteDatabase db = dbHeplper.getReadableDatabase();
        String maNganh = "";
        Cursor cursor = null;

        try {
            String selectQuery = "SELECT MaNganh FROM NGANH_HOC WHERE TenNganh = ?";
            cursor = db.rawQuery(selectQuery, new String[]{tenNganh});

            if (cursor.moveToFirst()) {
                maNganh = cursor.getString(0);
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

    public com.example.baitaplon_ptuddd.models.MonHoc getMonHocByMaMonHoc(String maMonHoc) {
        SQLiteDatabase db = dbHeplper.getReadableDatabase();
        Cursor cursor = null;
        com.example.baitaplon_ptuddd.models.MonHoc monHoc = null; // Dùng đầy đủ tên package để tránh xung đột

        try {
            String selectQuery = "SELECT " +
                    "MH.MaMonHoc, MH.TenMonHoc, MH.SoTinChi, MH.MaNganh, MH.MoTa, N.TenNganh, CTMH.ThongTinChiTiet " +
                    "FROM MON_HOC AS MH " +
                    "INNER JOIN NGANH_HOC AS N ON MH.MaNganh = N.MaNganh " +
                    "LEFT JOIN CHI_TIET_MON_HOC AS CTMH ON MH.MaMonHoc = CTMH.MaMonHoc " +
                    "WHERE MH.MaMonHoc = ?";

            cursor = db.rawQuery(selectQuery, new String[]{maMonHoc});

            if (cursor.moveToFirst()) {
                String maMH = cursor.getString(cursor.getColumnIndexOrThrow("MaMonHoc"));
                String tenMH = cursor.getString(cursor.getColumnIndexOrThrow("TenMonHoc"));
                String soTC = cursor.getString(cursor.getColumnIndexOrThrow("SoTinChi"));
                String maNganh = cursor.getString(cursor.getColumnIndexOrThrow("MaNganh"));
                String tenNganh = cursor.getString(cursor.getColumnIndexOrThrow("TenNganh"));

                // Giả sử có cột MoTa trong MON_HOC
                int moTaIndex = cursor.getColumnIndex("MoTa");
                String moTa = (moTaIndex >= 0) ? cursor.getString(moTaIndex) : null;

                int chiTietIndex = cursor.getColumnIndex("ThongTinChiTiet");
                String chiTiet = (chiTietIndex >= 0) ? cursor.getString(chiTietIndex) : null;

                // Khởi tạo đối tượng MonHoc (phải import/dùng package đầy đủ)
                monHoc = new com.example.baitaplon_ptuddd.models.MonHoc(
                        maMH, tenMH, soTC, tenNganh, maNganh, moTa, chiTiet
                );
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi truy vấn chi tiết môn học: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return monHoc;
    }

    public boolean updateMonHoc(String maMonHoc, String tenMonHoc, int soTinChi, String maNganhMoi, String moTaTomTat, String thongTinChiTiet) {
        SQLiteDatabase db = dbHeplper.getWritableDatabase();
        try {
            db.beginTransaction();

            // 1. Cập nhật bảng MON_HOC
            ContentValues  monHocValues = new ContentValues();
            monHocValues.put("TenMonHoc", tenMonHoc);
            monHocValues.put("SoTinChi", soTinChi);
            monHocValues.put("MaNganh", maNganhMoi); // <--- SỬA: CẬP NHẬT MaNganh MỚI
            monHocValues.put("MoTa", moTaTomTat);

            int rowsAffected = db.update("MON_HOC", monHocValues, "MaMonHoc = ?", new String[]{maMonHoc});

            // 2. Cập nhật bảng CHI_TIET_MON_HOC
            ContentValues chiTietValues = new ContentValues();
            chiTietValues.put("ThongTinChiTiet", thongTinChiTiet);

            // Cố gắng cập nhật. Nếu không có dòng nào được cập nhật, ta cần INSERT
            int chiTietRows = db.update("CHI_TIET_MON_HOC", chiTietValues, "MaMonHoc = ?", new String[]{maMonHoc});
            if (chiTietRows == 0) {
                // Nếu không có chi tiết, thêm mới
                ContentValues insertChiTiet = new ContentValues();
                insertChiTiet.put("MaMonHoc", maMonHoc);
                insertChiTiet.put("ThongTinChiTiet", thongTinChiTiet);
                db.insert("CHI_TIET_MON_HOC", null, insertChiTiet);
            }

            db.setTransactionSuccessful();
            return rowsAffected > 0;

        } catch (Exception e) {
            Log.e(TAG, "Lỗi cập nhật môn học: " + e.getMessage());
            return false;
        } finally {
            db.endTransaction();
        }
    }
}
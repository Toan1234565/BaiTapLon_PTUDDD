package Database.QuanLyLopHoc;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import Database.DatabaseHelp;
import com.example.baitaplon_ptuddd.models.LopHocModel;

public class DanhSachLopHoc {

    private DatabaseHelp databaseHelp;
    private static final String TAG = "DB_LopHoc";
    // Hằng số cho intent/bundle
    public static final String MA_LOP_DUOC_CHON = "ma_lop_duoc_chon";

    public DanhSachLopHoc(Context context){
        this.databaseHelp = new DatabaseHelp(context);
    }

    // PHƯƠNG THỨC 1: Lấy chuỗi năm học gần đây nhất (VD: "2024-2025")
    public String getLatestNamHoc() {
        SQLiteDatabase db = databaseHelp.getReadableDatabase();
        String latestNamHoc = null;

        String query = "SELECT NamHoc FROM LOP_GIANG_DAY " +
                "ORDER BY NamHoc DESC, HocKy DESC " +
                "LIMIT 1";

        Cursor cursor = null;
        try {
            cursor = db.rawQuery(query, null);
            int namHocIndex = cursor.getColumnIndex("NamHoc");

            if (namHocIndex >= 0 && cursor.moveToFirst()) {
                latestNamHoc = cursor.getString(namHocIndex);
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi lấy năm học gần đây nhất: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return latestNamHoc;
    }

    // PHƯƠNG THỨC 2: Lấy danh sách lớp học đã lọc
    public List<LopHocModel> getLopHocFiltered(String tenKhoa, String hocKy, String namHocDayDu, String searchText){
        List<LopHocModel> danhSach = new ArrayList<>();
        SQLiteDatabase db = databaseHelp.getReadableDatabase();

        // 1. Xây dựng truy vấn cơ bản
        String baseQuery = "SELECT " +
                "LH.MaLopGiangDay, LH.TenLop, LH.HocKy, LH.NamHoc, " +
                "MH.TenMonHoc, " +
                "GV.HoTen " +
                "FROM LOP_GIANG_DAY AS LH " +
                "INNER JOIN MON_HOC AS MH ON LH.MaMonHoc = MH.MaMonHoc " +
                "INNER JOIN NGANH_HOC AS NH ON MH.MaNganh = NH.MaNganh " +
                "INNER JOIN KHOA AS K ON NH.MaKhoa = K.MaKhoa " +
                "LEFT JOIN GIANG_VIEN AS GV ON LH.MaGV = GV.MaGV ";

        // 2. Xây dựng điều kiện WHERE và tham số
        StringBuilder whereClause = new StringBuilder();
        List<String> selectionArgs = new ArrayList<>();

        boolean filterByKhoa = tenKhoa != null && !tenKhoa.isEmpty() && !tenKhoa.equalsIgnoreCase("Tất cả");
        if (filterByKhoa) {
            whereClause.append("K.TenKhoa = ? ");
            selectionArgs.add(tenKhoa);
        }

        boolean filterByHocKy = hocKy != null && !hocKy.isEmpty() && !hocKy.equalsIgnoreCase("Tất cả");
        if (filterByHocKy) {
            if (whereClause.length() > 0) whereClause.append("AND ");
            whereClause.append("LH.HocKy = ? ");
            selectionArgs.add(hocKy);
        }

        boolean filterByNamHocDayDu = namHocDayDu != null && !namHocDayDu.isEmpty() && !namHocDayDu.equalsIgnoreCase("Tất cả");
        if (filterByNamHocDayDu) {
            if (whereClause.length() > 0) whereClause.append("AND ");
            whereClause.append("LH.NamHoc = ? ");
            selectionArgs.add(namHocDayDu);
        }

        boolean hasSearchText = searchText != null && !searchText.trim().isEmpty();
        if (hasSearchText) {
            if (whereClause.length() > 0) {
                whereClause.append("AND ( ");
            } else {
                whereClause.append(" ( ");
            }

            String searchPattern = "%" + searchText.trim() + "%";
            whereClause.append("GV.HoTen LIKE ? OR MH.TenMonHoc LIKE ? OR LH.MaLopGiangDay LIKE ? ");
            whereClause.append(") ");

            selectionArgs.add(searchPattern);
            selectionArgs.add(searchPattern);
            selectionArgs.add(searchPattern);
        }

        // 3. Ghép truy vấn cuối cùng
        String finalQuery = baseQuery;
        if (whereClause.length() > 0) {
            finalQuery += "WHERE " + whereClause.toString();
        }
        finalQuery += "ORDER BY LH.NamHoc DESC, LH.HocKy DESC, LH.TenLop ASC";
        String[] finalSelectionArgs = selectionArgs.toArray(new String[0]);

        Log.d(TAG, "Query: " + finalQuery);

        Cursor cursor = null;
        try{
            cursor = db.rawQuery(finalQuery, finalSelectionArgs);

            int maLopIndex = cursor.getColumnIndex("MaLopGiangDay");
            int tenMonIndex = cursor.getColumnIndex("TenMonHoc");
            int hoTenGVIndex = cursor.getColumnIndex("HoTen");
            int hocKyIndex = cursor.getColumnIndex("HocKy");
            int namHocIndex = cursor.getColumnIndex("NamHoc");

            if (maLopIndex < 0 || tenMonIndex < 0 || hocKyIndex < 0 || namHocIndex < 0 || hoTenGVIndex < 0) {
                Log.e(TAG, "Lỗi: Một hoặc nhiều cột không tìm thấy trong Cursor.");
                return danhSach;
            }

            if(cursor.moveToFirst()){
                do{
                    String maLop = cursor.getString(maLopIndex);
                    String tenLopHienThi = cursor.getString(tenMonIndex);

                    // Lấy HocKy dưới dạng INT
                    int currentHocKy = cursor.getInt(hocKyIndex);

                    String currentNamHoc = cursor.getString(namHocIndex);

                    String hoTenGV;
                    if (cursor.isNull(hoTenGVIndex)) {
                        hoTenGV = "Chưa phân công";
                    } else {
                        hoTenGV = cursor.getString(hoTenGVIndex);
                    }

                    LopHocModel model = new LopHocModel(
                            maLop,
                            tenLopHienThi,
                            currentHocKy, // Đã sửa thành Int
                            currentNamHoc,
                            hoTenGV
                    );

                    danhSach.add(model);
                } while (cursor.moveToNext());
            }
        }catch (Exception e){
            Log.e(TAG, "Lỗi truy vấn danh sách lớp học (Filtered): " + e.getMessage());
        }finally {
            if(cursor != null){
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return danhSach;
    }

    // PHƯƠNG THỨC 3: Lấy chi tiết một lớp học bằng mã (Hỗ trợ chức năng Edit)
    public LopHocModel getLopHocByMaLop(String maLopGiangDay) {
        SQLiteDatabase db = databaseHelp.getReadableDatabase();
        LopHocModel lopHoc = null;

        String query = "SELECT " +
                "LH.MaLopGiangDay, LH.TenLop, LH.HocKy, LH.NamHoc, " +
                "MH.TenMonHoc, " +
                "GV.HoTen " +
                "FROM LOP_GIANG_DAY AS LH " +
                "INNER JOIN MON_HOC AS MH ON LH.MaMonHoc = MH.MaMonHoc " +
                "LEFT JOIN GIANG_VIEN AS GV ON LH.MaGV = GV.MaGV " +
                "WHERE LH.MaLopGiangDay = ?";

        Cursor cursor = null;
        try {
            cursor = db.rawQuery(query, new String[]{maLopGiangDay});

            int maLopIndex = cursor.getColumnIndex("MaLopGiangDay");
            int tenMonIndex = cursor.getColumnIndex("TenMonHoc");
            int hoTenGVIndex = cursor.getColumnIndex("HoTen");
            int hocKyIndex = cursor.getColumnIndex("HocKy");
            int namHocIndex = cursor.getColumnIndex("NamHoc");

            if (cursor.moveToFirst()) {
                String maLop = cursor.getString(maLopIndex);
                String tenLopHienThi = cursor.getString(tenMonIndex);

                // Lấy HocKy dưới dạng INT
                int hocKy = cursor.getInt(hocKyIndex);

                String namHoc = cursor.getString(namHocIndex);

                String hoTenGV;
                if (cursor.isNull(hoTenGVIndex)) {
                    hoTenGV = "Chưa phân công";
                } else {
                    hoTenGV = cursor.getString(hoTenGVIndex);
                }

                lopHoc = new LopHocModel(
                        maLop,
                        tenLopHienThi,
                        hocKy,
                        namHoc,
                        hoTenGV
                );
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi lấy chi tiết lớp học: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return lopHoc;
    }
}
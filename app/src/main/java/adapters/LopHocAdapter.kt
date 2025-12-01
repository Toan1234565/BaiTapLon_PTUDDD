package adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.baitaplon_ptuddd.R
import com.example.baitaplon_ptuddd.models.LopHocModel

class LopHocAdapter(private var danhSach: List<LopHocModel>) :
    RecyclerView.Adapter<LopHocAdapter.LopHocViewHolder>() {

    // 1. ĐỊNH NGHĨA INTERFACE LISTENER
    private var itemClickListener: OnItemClickListener? = null

    interface OnItemClickListener {
        fun onItemClick(lopHoc: LopHocModel)
    }

    // 2. PHƯƠNG THỨC THIẾT LẬP LISTENER
    fun setOnItemClickListener(listener: OnItemClickListener) {
        this.itemClickListener = listener
    }

    // Lớp ViewHolder: Giữ các View cho mỗi item
    class LopHocViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tenLop: TextView = itemView.findViewById(R.id.item_ten_lop)
        val maLop: TextView = itemView.findViewById(R.id.item_ma_lop)
        val giangVien: TextView = itemView.findViewById(R.id.item_giang_vien)
        val hocKy: TextView = itemView.findViewById(R.id.item_hoc_ky)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LopHocViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_lophoc, parent, false)
        return LopHocViewHolder(view)
    }

    override fun onBindViewHolder(holder: LopHocViewHolder, position: Int) {
        val lopHoc = danhSach[position]

        // Gán dữ liệu vào các TextView (Giả định LopHocModel có các thuộc tính này)
        holder.tenLop.text = lopHoc.tenLop
        holder.maLop.text = lopHoc.maLop
        holder.giangVien.text = lopHoc.tenGV
        holder.hocKy.text = "HK ${lopHoc.hocKy} - ${lopHoc.namHoc}" // Giả định có hocKy và namHoc

        // 3. XỬ LÝ SỰ KIỆN CLICK VÀ GỌI LISTENER
        holder.itemView.setOnClickListener {
            itemClickListener?.onItemClick(lopHoc)
        }
    }

    override fun getItemCount(): Int = danhSach.size

    // Hàm cập nhật danh sách và thông báo cho RecyclerView
    fun updateData(newList: List<LopHocModel>) {
        danhSach = newList
        notifyDataSetChanged()
    }
}
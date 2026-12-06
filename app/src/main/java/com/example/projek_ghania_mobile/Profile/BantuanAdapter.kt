package com.example.projek_ghania_mobile.Profile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.projek_ghania_mobile.Data.model.UserComplaint
import com.example.projek_ghania_mobile.databinding.ItemKeluhanBinding
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class BantuanAdapter(
    private val daftarKeluhan: MutableList<UserComplaint>,
    private val onEdit: (UserComplaint) -> Unit,
    private val onDelete: (UserComplaint) -> Unit
) : RecyclerView.Adapter<BantuanAdapter.BantuanViewHolder>() {

    inner class BantuanViewHolder(
        val binding: ItemKeluhanBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BantuanViewHolder {

        val binding = ItemKeluhanBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return BantuanViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: BantuanViewHolder,
        position: Int
    ) {

        val keluhan = daftarKeluhan[position]
        val binding = holder.binding

        binding.tvKategoriKeluhan.text = keluhan.category
        binding.tvJudulKeluhan.text = keluhan.subject
        binding.tvDeskripsiKeluhan.text = keluhan.description

        binding.tvTanggalKeluhan.text =
            "Dibuat: ${formatTanggal(keluhan.createdAt)}"

        binding.btnEditKeluhan.setOnClickListener {
            onEdit(keluhan)
        }

        binding.btnHapusKeluhan.setOnClickListener {
            onDelete(keluhan)
        }
    }

    override fun getItemCount(): Int {
        return daftarKeluhan.size
    }

    fun updateData(dataBaru: List<UserComplaint>) {
        daftarKeluhan.clear()
        daftarKeluhan.addAll(dataBaru)
        notifyDataSetChanged()
    }

    private fun formatTanggal(tanggal: String?): String {

        if (tanggal.isNullOrEmpty()) {
            return "-"
        }

        return try {
            val inputFormat = SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss",
                Locale.getDefault()
            ).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }

            val outputFormat = SimpleDateFormat(
                "dd MMM yyyy, HH:mm",
                Locale("id", "ID")
            )

            val date = inputFormat.parse(tanggal)

            if (date != null) {
                outputFormat.format(date)
            } else {
                tanggal
            }

        } catch (e: Exception) {
            tanggal
        }
    }
}

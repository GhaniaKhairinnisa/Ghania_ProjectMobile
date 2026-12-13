package com.example.projek_ghania_mobile.Tiket

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.projek_ghania_mobile.Data.Entity.TiketEntity
import com.example.projek_ghania_mobile.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TiketDigitalAdapter(
    private val onItemClick: (Int) -> Unit
) : RecyclerView.Adapter<TiketDigitalAdapter.TiketViewHolder>() {

    private val daftarEvent = mutableListOf<List<TiketEntity>>()

    fun setData(data: List<List<TiketEntity>>) {
        daftarEvent.clear()
        daftarEvent.addAll(data)
        notifyDataSetChanged()
    }

    inner class TiketViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        private val tvNamaEvent =
            itemView.findViewById<TextView>(R.id.tvNamaEventTiket)

        private val tvTanggalEvent =
            itemView.findViewById<TextView>(R.id.tvTanggalEventTiket)

        private val tvLokasiEvent =
            itemView.findViewById<TextView>(R.id.tvLokasiEventTiket)

        private val tvJenisTiket =
            itemView.findViewById<TextView>(R.id.tvJenisTiket)

        private val tvKodeTiket =
            itemView.findViewById<TextView>(R.id.tvKodeTiket)

        private val tvStatusTiket =
            itemView.findViewById<TextView>(R.id.tvStatusTiket)

        fun bind(daftarTiket: List<TiketEntity>) {

            val tiketPertama = daftarTiket.first()

            tvNamaEvent.text = tiketPertama.eventName
            tvLokasiEvent.text = tiketPertama.location

            val formatTanggal = SimpleDateFormat(
                "dd MMMM yyyy, HH:mm",
                Locale("id", "ID")
            )

            tvTanggalEvent.text = formatTanggal.format(
                Date(tiketPertama.startDateTimeMillis)
            )

            tvJenisTiket.text =
                "${daftarTiket.size} tiket aktif"

            // Informasi individual ditampilkan di halaman detail.
            tvKodeTiket.visibility = View.GONE
            tvStatusTiket.visibility = View.GONE

            itemView.setOnClickListener {
                onItemClick(tiketPertama.eventId)
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TiketViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tiket_digital, parent, false)

        return TiketViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: TiketViewHolder,
        position: Int
    ) {
        holder.bind(daftarEvent[position])
    }

    override fun getItemCount(): Int = daftarEvent.size
}
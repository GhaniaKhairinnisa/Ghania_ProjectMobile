
package com.example.projek_ghania_mobile.Beranda.HomeEvent

import android.content.Context
import android.graphics.Color
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.projek_ghania_mobile.R
import com.example.projek_ghania_mobile.databinding.ItemHomeEventBinding
import com.google.android.material.card.MaterialCardView

class HomeEventAdapter(
    private val context: Context,
    private val onEventClick: (HomeEventModel) -> Unit,
    private val onFavoriteClick: (Int) -> Unit
) : RecyclerView.Adapter<HomeEventAdapter.EventViewHolder>() {

    private val semuaEvent = mutableListOf<HomeEventModel>()
    private val eventDitampilkan = mutableListOf<HomeEventModel>()

    private var favoriteEventIds = emptySet<Int>()
    private var kategoriTerpilih = emptyList<String>()
    private var kataKunciPencarian = ""

    companion object {
        private const val MAKSIMAL_REKOMENDASI = 3
    }

    inner class EventViewHolder(
        val binding: ItemHomeEventBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): EventViewHolder {

        val binding = ItemHomeEventBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return EventViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: EventViewHolder,
        position: Int
    ) {

        val event = eventDitampilkan[position]
        val binding = holder.binding

        // Menampilkan gambar event
        if (!event.posterUri.isNullOrBlank()) {
            binding.ivEventImage.setImageURI(
                Uri.parse(event.posterUri)
            )
        } else {
            binding.ivEventImage.setImageResource(
                event.gambarEvent
            )
        }

        // Menampilkan informasi event
        binding.tvLocationEvent.text = event.lokasi
        binding.tvEventTitle.text = event.namaEvent
        binding.tvEventDateTime.text = event.tanggalWaktu
        binding.tvEventCountdown.text = event.hitungMundur
        binding.tvEventTenants.text = event.jumlahTenant
        binding.tvEventPrice.text = event.hargaTiket

        // Menampilkan kategori event
        binding.layoutEventTags.removeAllViews()

        event.kategori.forEach { kategoriEvent ->

            val kartuTag = MaterialCardView(context).apply {
                radius = dpToPx(12).toFloat()
                cardElevation = 0f
                setCardBackgroundColor(Color.WHITE)
                strokeWidth = 0
            }

            val teksTag = TextView(context).apply {
                text = kategoriEvent.uppercase()
                setTextColor(Color.parseColor("#20263A"))
                textSize = 10f
                typeface = context.resources.getFont(
                    R.font.nunito_bold
                )

                setPadding(
                    dpToPx(10),
                    dpToPx(4),
                    dpToPx(10),
                    dpToPx(4)
                )
            }

            kartuTag.addView(teksTag)

            val parameterTag = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                marginEnd = dpToPx(6)
            }

            binding.layoutEventTags.addView(
                kartuTag,
                parameterTag
            )
        }

        // Memperbarui ikon favorit
        perbaruiIkonFavorit(event, holder)

        // Klik tombol favorit
        binding.cardFavorite.setOnClickListener {

            val posisiSekarang = holder.bindingAdapterPosition

            if (posisiSekarang != RecyclerView.NO_POSITION) {
                onFavoriteClick(event.id)
            }
        }

        // Klik tombol lihat event
        binding.btnLihatEvent.setOnClickListener {
            onEventClick(event)
        }
    }

    private fun perbaruiIkonFavorit(
        event: HomeEventModel,
        holder: EventViewHolder
    ) {

        val sudahFavorit = favoriteEventIds.contains(event.id)

        val warnaIkon = if (sudahFavorit) {
            R.color.coral
        } else {
            android.R.color.darker_gray
        }

        holder.binding.ivFavorite.imageTintList =
            android.content.res.ColorStateList.valueOf(
                context.getColor(warnaIkon)
            )
    }

    // Memperbarui daftar ID event favorit
    fun setFavoriteEventIds(eventIds: List<Int>) {
        favoriteEventIds = eventIds.toSet()
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return eventDitampilkan.size
    }

    // Memasukkan seluruh data event ke adapter
    fun setData(daftarEvent: List<HomeEventModel>) {

        semuaEvent.clear()
        semuaEvent.addAll(daftarEvent)

        terapkanFilter()
    }

    // Filter berdasarkan kategori
    fun filterKategori(kategori: List<String>) {
        kategoriTerpilih = kategori
        terapkanFilter()
    }

    // Filter berdasarkan kata kunci pencarian
    fun filterPencarian(kataKunci: String) {
        kataKunciPencarian = kataKunci.trim()
        terapkanFilter()
    }

    // Memperbarui seluruh ikon favorit
    fun perbaruiSemuaIkonFavorit() {
        notifyDataSetChanged()
    }

    // Menerapkan pencarian, filter kategori, dan rekomendasi
    private fun terapkanFilter() {

        val waktuSekarang = System.currentTimeMillis()

        val sedangMencari = kataKunciPencarian.isNotBlank()
        val sedangFilterKategori = kategoriTerpilih.isNotEmpty()

        // Mengambil data dari seluruh event
        val hasilFilter = semuaEvent.filter { event ->

            // Filter berdasarkan kategori dengan logika OR
            val sesuaiKategori = kategoriTerpilih.isEmpty() ||
                    event.kategori.any { kategoriEvent ->

                        kategoriTerpilih.any { kategoriDipilih ->

                            kategoriEvent.equals(
                                kategoriDipilih,
                                ignoreCase = true
                            )
                        }
                    }

            // Pencarian berdasarkan nama, lokasi, atau kategori
            val sesuaiPencarian = !sedangMencari ||
                    event.namaEvent.contains(
                        kataKunciPencarian,
                        ignoreCase = true
                    ) ||
                    event.lokasi.contains(
                        kataKunciPencarian,
                        ignoreCase = true
                    ) ||
                    event.kategori.any { kategoriEvent ->

                        kategoriEvent.contains(
                            kataKunciPencarian,
                            ignoreCase = true
                        )
                    }

            sesuaiKategori && sesuaiPencarian
        }

        val hasilTampilan = if (
            sedangMencari || sedangFilterKategori
        ) {

            // Search atau filter kategori:
            // tampilkan seluruh event yang sesuai
            hasilFilter.sortedBy {
                it.startDateTimeMillis
            }

        } else {

            // Beranda tanpa pencarian:
            // hanya tampilkan event yang belum selesai
            // dan batasi maksimal 3 rekomendasi
            hasilFilter
                .filter { event ->
                    event.endDateTimeMillis >= waktuSekarang
                }
                .sortedBy { event ->

                    if (
                        event.startDateTimeMillis <= waktuSekarang
                    ) {
                        Long.MIN_VALUE
                    } else {
                        event.startDateTimeMillis
                    }
                }
                .take(MAKSIMAL_REKOMENDASI)
        }

        // Memperbarui data yang ditampilkan
        eventDitampilkan.clear()
        eventDitampilkan.addAll(hasilTampilan)

        notifyDataSetChanged()
    }

    // Konversi DP ke PX
    private fun dpToPx(dp: Int): Int {
        return (
                dp * context.resources.displayMetrics.density
                ).toInt()
    }
}

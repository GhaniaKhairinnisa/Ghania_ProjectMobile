package com.example.projek_ghania_mobile.Kalender

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.projek_ghania_mobile.Beranda.DetailActivity
import com.example.projek_ghania_mobile.Data.AppDatabase
import com.example.projek_ghania_mobile.Data.Entity.EventEntity
import com.example.projek_ghania_mobile.R
import com.example.projek_ghania_mobile.databinding.FragmentKalenderBinding
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class KalenderFragment : Fragment() {

    private var _binding: FragmentKalenderBinding? = null
    private val binding get() = _binding!!

    private val zonaWaktu = ZoneId.of("Asia/Jakarta")
    private val localeIndonesia = Locale("id", "ID")

    private var bulanSaatIni: YearMonth = YearMonth.now(zonaWaktu)
    private var tanggalDipilih: LocalDate = LocalDate.now(zonaWaktu)

    private var daftarEvent: List<EventEntity> = emptyList()

    private val formatterBulan = DateTimeFormatter
        .ofPattern("MMMM yyyy", localeIndonesia)

    private val formatterTanggal = DateTimeFormatter
        .ofPattern("d MMM yyyy", localeIndonesia)

    private val formatterWaktu = DateTimeFormatter
        .ofPattern("HH:mm", localeIndonesia)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKalenderBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // Tombol bulan sebelumnya
        binding.btnPreviousMonth.setOnClickListener {
            bulanSaatIni = bulanSaatIni.minusMonths(1)

            tanggalDipilih = tanggalDipilih
                .withYear(bulanSaatIni.year)
                .withMonth(bulanSaatIni.monthValue)
                .coerceAtMost(bulanSaatIni.atEndOfMonth())

            tampilkanKalender()
        }

        // Tombol bulan berikutnya
        binding.btnNextMonth.setOnClickListener {
            bulanSaatIni = bulanSaatIni.plusMonths(1)

            tanggalDipilih = tanggalDipilih
                .withYear(bulanSaatIni.year)
                .withMonth(bulanSaatIni.monthValue)
                .coerceAtMost(bulanSaatIni.atEndOfMonth())

            tampilkanKalender()
        }

        tampilkanKalender()
        amatiDataEvent()
    }

    // Mengamati data event dari Room Database
    private fun amatiDataEvent() {

        val eventDao = AppDatabase
            .getDatabase(requireContext())
            .eventDao()

        viewLifecycleOwner.lifecycleScope.launch {

            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {

                eventDao.getAllEvents().collect { events ->

                    daftarEvent = events

                    tampilkanKalender()
                    tampilkanEventTanggalDipilih()
                }
            }
        }
    }

    // Menampilkan kalender bulanan
    private fun tampilkanKalender() {

        if (_binding == null) return

        binding.tvMonthYear.text = bulanSaatIni
            .format(formatterBulan)
            .replaceFirstChar {
                if (it.isLowerCase()) {
                    it.titlecase(localeIndonesia)
                } else {
                    it.toString()
                }
            }

        binding.calendarGrid.removeAllViews()

        val tanggalPertama = bulanSaatIni.atDay(1)

        // Kalender dimulai dari Senin
        val offsetHari = tanggalPertama.dayOfWeek.value - 1

        val tanggalMulai = tanggalPertama.minusDays(
            offsetHari.toLong()
        )

        // Menampilkan 6 baris x 7 kolom
        for (index in 0 until 42) {

            val tanggal = tanggalMulai.plusDays(
                index.toLong()
            )

            buatTanggalKalender(
                tanggal = tanggal,
                baris = index / 7,
                kolom = index % 7
            )
        }

        tampilkanEventTanggalDipilih()
    }

    // Membuat satu sel tanggal
    private fun buatTanggalKalender(
        tanggal: LocalDate,
        baris: Int,
        kolom: Int
    ) {

        val context = requireContext()

        val eventPadaTanggal = daftarEvent.filter { event ->
            tanggalDalamRentangEvent(tanggal, event)
        }

        val tanggalMemilikiEvent = eventPadaTanggal.isNotEmpty()

        val tanggalTerpilih = tanggal == tanggalDipilih

        val tanggalBulanIni =
            tanggal.month == bulanSaatIni.month &&
                    tanggal.year == bulanSaatIni.year

        val cell = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = buatBackgroundTanggal(tanggalTerpilih)
            isClickable = true
            isFocusable = true
        }

        // Angka tanggal
        val nomorTanggal = TextView(context).apply {

            text = tanggal.dayOfMonth.toString()
            gravity = Gravity.CENTER
            textSize = 11f

            typeface = fontNunito(
                if (tanggalTerpilih) {
                    R.font.nunito_extrabold
                } else {
                    R.font.nunito_medium
                }
            )

            setTextColor(
                when {
                    tanggalTerpilih -> Color.WHITE

                    !tanggalBulanIni ->
                        Color.parseColor("#C8C4CC")

                    tanggal.dayOfWeek.value == 7 ->
                        Color.parseColor("#FF6B6B")

                    else ->
                        Color.parseColor("#20263A")
                }
            )
        }

        cell.addView(
            nomorTanggal,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(24)
            )
        )

        // Titik indikator event
        val titik = View(context).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL

                setColor(
                    if (tanggalTerpilih) {
                        Color.WHITE
                    } else if (tanggalMemilikiEvent) {
                        warnaKategoriEvent(tanggal)
                    } else {
                        Color.TRANSPARENT
                    }
                )
            }
        }

        cell.addView(
            titik,
            LinearLayout.LayoutParams(
                dp(5),
                dp(5)
            ).apply {
                topMargin = dp(2)
            }
        )

        // Klik tanggal
        cell.setOnClickListener {

            tanggalDipilih = tanggal
            bulanSaatIni = YearMonth.from(tanggal)

            tampilkanKalender()
        }

        val params = GridLayout.LayoutParams().apply {

            width = 0
            height = dp(46)

            columnSpec = GridLayout.spec(kolom, 1f)
            rowSpec = GridLayout.spec(baris)

            setMargins(
                dp(1),
                dp(1),
                dp(1),
                dp(1)
            )
        }

        binding.calendarGrid.addView(cell, params)
    }

    // Background tanggal terpilih
    private fun buatBackgroundTanggal(
        terpilih: Boolean
    ): GradientDrawable {

        return GradientDrawable().apply {

            shape = GradientDrawable.OVAL

            setColor(
                if (terpilih) {
                    Color.parseColor("#FF6B6B")
                } else {
                    Color.TRANSPARENT
                }
            )
        }
    }

    // Memeriksa apakah tanggal berada dalam rentang event
    private fun tanggalDalamRentangEvent(
        tanggal: LocalDate,
        event: EventEntity
    ): Boolean {

        val tanggalMulai = Instant
            .ofEpochMilli(event.startDateTimeMillis)
            .atZone(zonaWaktu)
            .toLocalDate()

        val tanggalSelesai = Instant
            .ofEpochMilli(event.endDateTimeMillis)
            .atZone(zonaWaktu)
            .toLocalDate()

        return !tanggal.isBefore(tanggalMulai) &&
                !tanggal.isAfter(tanggalSelesai)
    }

    // Warna kategori untuk titik pada kalender
    private fun warnaKategoriEvent(
        tanggal: LocalDate
    ): Int {

        val eventPadaTanggal = daftarEvent.firstOrNull { event ->
            tanggalDalamRentangEvent(tanggal, event)
        }

        val kategori = eventPadaTanggal?.categories.orEmpty()

        return warnaKategori(kategori)
    }

    // Menentukan warna berdasarkan kategori event
    private fun warnaKategori(kategori: String): Int {

        return when {

            kategori.contains(
                "Musik",
                ignoreCase = true
            ) -> Color.parseColor("#3185F6")

            kategori.contains(
                "Pameran",
                ignoreCase = true
            ) -> Color.parseColor("#8C45D7")

            kategori.contains(
                "Bazar",
                ignoreCase = true
            ) || kategori.contains(
                "UMKM",
                ignoreCase = true
            ) -> Color.parseColor("#FFB52E")

            kategori.contains(
                "Workshop",
                ignoreCase = true
            ) || kategori.contains(
                "Kelas",
                ignoreCase = true
            ) -> Color.parseColor("#43B98A")

            else -> Color.parseColor("#FF6B6B")
        }
    }

    // Menampilkan event pada tanggal yang dipilih
    private fun tampilkanEventTanggalDipilih() {

        if (_binding == null) return

        binding.tvSelectedDate.text =
            "Jadwal pada ${tanggalDipilih.format(formatterTanggal)}"

        binding.layoutEventDate.removeAllViews()

        val eventPadaTanggal = daftarEvent.filter { event ->

            tanggalDalamRentangEvent(
                tanggalDipilih,
                event
            )
        }.sortedBy { it.startDateTimeMillis }

        if (eventPadaTanggal.isEmpty()) {

            binding.tvNoEvents.visibility = View.VISIBLE
            return
        }

        binding.tvNoEvents.visibility = View.GONE

        eventPadaTanggal.forEach { event ->

            binding.layoutEventDate.addView(
                buatCardEvent(event)
            )
        }
    }

    // Membuat kartu event sesuai grand design
    private fun buatCardEvent(
        event: EventEntity
    ): View {

        val context = requireContext()

        val card = CardView(context).apply {

            radius = dp(13).toFloat()
            cardElevation = dp(2).toFloat()

            setCardBackgroundColor(Color.WHITE)

            useCompatPadding = false
            preventCornerOverlap = true

            isClickable = true
            isFocusable = true
        }

        val container = LinearLayout(context).apply {

            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL

            setPadding(
                dp(9),
                dp(9),
                dp(9),
                dp(9)
            )
        }

        // Gambar event
        val gambar = ImageView(context).apply {

            setImageResource(event.imageResId)

            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "Gambar ${event.eventName}"
        }

        container.addView(
            gambar,
            LinearLayout.LayoutParams(
                dp(64),
                dp(70)
            )
        )

        // Informasi event
        val informasi = LinearLayout(context).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(10),
                0,
                dp(5),
                0
            )
        }

        val waktuMulai = Instant
            .ofEpochMilli(event.startDateTimeMillis)
            .atZone(zonaWaktu)
            .toLocalDateTime()

        // Badge waktu event
        val badgeWaktu = TextView(context).apply {

            text = "${waktuMulai.format(formatterWaktu)} WIB"

            textSize = 8f

            typeface = fontNunito(
                R.font.nunito_bold
            )

            setTextColor(
                Color.parseColor("#755400")
            )

            setPadding(
                dp(7),
                dp(3),
                dp(7),
                dp(3)
            )

            background = buatBackground(
                warna = "#FFF1C7",
                radius = 8
            )
        }

        informasi.addView(
            badgeWaktu,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        // Nama event
        val teksNama = TextView(context).apply {

            text = event.eventName

            textSize = 12f

            typeface = fontNunito(
                R.font.nunito_extrabold
            )

            setTextColor(
                Color.parseColor("#20263A")
            )

            maxLines = 2

            setPadding(
                0,
                dp(3),
                0,
                dp(1)
            )
        }

        informasi.addView(teksNama)

        // Lokasi event
        val teksLokasi = TextView(context).apply {

            text = "⌖  ${event.location}"

            textSize = 9f

            typeface = fontNunito(
                R.font.nunito_regular
            )

            setTextColor(
                Color.parseColor("#705D59")
            )

            maxLines = 1
        }

        informasi.addView(teksLokasi)

        // Daftar kategori event
        val containerKategori = LinearLayout(context).apply {

            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL

            setPadding(
                0,
                dp(4),
                0,
                0
            )
        }

        val daftarKategori = event.categories
            .split("|")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(2)

        daftarKategori.forEach { kategori ->

            val chip = TextView(context).apply {

                text = kategori

                textSize = 7f

                typeface = fontNunito(
                    R.font.nunito_bold
                )

                setTextColor(
                    Color.parseColor("#20263A")
                )

                setPadding(
                    dp(6),
                    dp(3),
                    dp(6),
                    dp(3)
                )

                background = buatBackground(
                    warna = warnaLembutKategori(kategori),
                    radius = 10
                )
            }

            val chipParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                marginEnd = dp(4)
            }

            containerKategori.addView(
                chip,
                chipParams
            )
        }

        informasi.addView(containerKategori)

        // Informasi mengambil ruang yang tersedia
        container.addView(
            informasi,
            LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        // Ikon panah detail
        val panah = TextView(context).apply {

            text = "›"

            textSize = 23f

            typeface = fontNunito(
                R.font.nunito_bold
            )

            setTextColor(
                Color.parseColor("#20263A")
            )

            gravity = Gravity.CENTER
        }

        container.addView(
            panah,
            LinearLayout.LayoutParams(
                dp(18),
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        card.addView(container)

        // Jarak antar kartu
        val cardParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(9)
        }

        card.layoutParams = cardParams

        // Aksi ketika kartu ditekan
        card.setOnClickListener {

            val intent = Intent(
                context,
                DetailActivity::class.java
            )

            intent.putExtra(
                "eventId",
                event.eventId
            )

            startActivity(intent)
        }

        return card
    }

    // Warna latar chip kategori
    private fun warnaLembutKategori(
        kategori: String
    ): String {

        return when {

            kategori.contains(
                "Musik",
                ignoreCase = true
            ) -> "#E5F0FF"

            kategori.contains(
                "Pameran",
                ignoreCase = true
            ) -> "#F0E7FF"

            kategori.contains(
                "Bazar",
                ignoreCase = true
            ) || kategori.contains(
                "UMKM",
                ignoreCase = true
            ) -> "#FFF1C7"

            kategori.contains(
                "Workshop",
                ignoreCase = true
            ) || kategori.contains(
                "Kelas",
                ignoreCase = true
            ) -> "#E2F7ED"

            else -> "#FCE4EC"
        }
    }

    // Membuat background rounded
    private fun buatBackground(
        warna: String,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {

            shape = GradientDrawable.RECTANGLE

            cornerRadius = dp(radius).toFloat()

            setColor(
                Color.parseColor(warna)
            )
        }
    }

    // Mengambil font Nunito
    private fun fontNunito(
        resourceId: Int
    ): Typeface? {

        return ResourcesCompat.getFont(
            requireContext(),
            resourceId
        )
    }

    // Konversi dp
    private fun dp(value: Int): Int {

        return (
                value * resources.displayMetrics.density
                ).toInt()
    }

    override fun onDestroyView() {

        super.onDestroyView()

        _binding = null
    }
}

package com.example.projek_ghania_mobile.Tiket

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.projek_ghania_mobile.Data.AppDatabase
import com.example.projek_ghania_mobile.Data.Entity.TiketEntity
import com.example.projek_ghania_mobile.R
import com.google.android.material.button.MaterialButton
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.EnumMap
import java.util.Locale

class TiketDetailFragment : Fragment() {

    private lateinit var containerTiket: LinearLayout

    private var eventId: Int = -1
    private var tampilkanRiwayat: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        eventId = arguments?.getInt(ARG_EVENT_ID, -1) ?: -1
        tampilkanRiwayat =
            arguments?.getBoolean(ARG_RIWAYAT, false) ?: false
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_tiket_detail,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        containerTiket = view.findViewById(R.id.containerTiketDetail)

        val toolbar = view.findViewById<Toolbar>(
            R.id.toolbarDetailTiket
        )

        toolbar.title = "Detail Tiket"
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back)

        toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        muatDetailTiket()
    }


    private fun muatDetailTiket() {
        viewLifecycleOwner.lifecycleScope.launch {

            val usernameAktif = requireContext()
                .getSharedPreferences(
                    "user_pref",
                    android.content.Context.MODE_PRIVATE
                )
                .getString("username", null)

            if (usernameAktif.isNullOrBlank()) {
                tampilkanDaftarTiket(emptyList())
                return@launch
            }

            val daftarTiket = withContext(Dispatchers.IO) {

                val dao = AppDatabase.getDatabase(
                    requireContext()
                ).tiketDao()

                dao.tandaiTiketKedaluwarsa(
                    System.currentTimeMillis()
                )

                val semuaTiket = if (tampilkanRiwayat) {
                    dao.getRiwayatTiket(usernameAktif)
                } else {
                    dao.getTiketAktif(usernameAktif)
                }

                semuaTiket.filter {
                    it.eventId == eventId
                }
            }

            tampilkanDaftarTiket(daftarTiket)
        }
    }

    private fun tampilkanDaftarTiket(
        daftarTiket: List<TiketEntity>
    ) {
        containerTiket.removeAllViews()

        if (daftarTiket.isEmpty()) {

            val tvKosong = TextView(requireContext()).apply {
                text = "Tidak ada tiket yang tersedia."
                textSize = 14f
                setTextColor(Color.GRAY)
                gravity = android.view.Gravity.CENTER
                setPadding(24, 32, 24, 32)
                setTypeface(
                    resources.getFont(R.font.nunito_regular)
                )
            }

            containerTiket.addView(tvKosong)
            return
        }

        daftarTiket.forEach { tiket ->

            val itemView = LayoutInflater.from(requireContext())
                .inflate(
                    R.layout.item_tiket_detail,
                    containerTiket,
                    false
                )

            val tvNamaEvent = itemView.findViewById<TextView>(
                R.id.tvNamaEventDetail
            )

            val tvTanggal = itemView.findViewById<TextView>(
                R.id.tvTanggalDetail
            )

            val tvLokasi = itemView.findViewById<TextView>(
                R.id.tvLokasiDetail
            )

            val tvJenis = itemView.findViewById<TextView>(
                R.id.tvJenisDetail
            )

            val tvKode = itemView.findViewById<TextView>(
                R.id.tvKodeDetail
            )

            val tvStatus = itemView.findViewById<TextView>(
                R.id.tvStatusDetail
            )

            val ivQr = itemView.findViewById<ImageView>(
                R.id.ivQrDetail
            )

            val btnKonfirmasi = itemView.findViewById<MaterialButton>(
                R.id.btnKonfirmasiPenggunaan
            )

            tvNamaEvent.text = tiket.eventName
            tvLokasi.text = tiket.location
            tvJenis.text = tiket.ticketType
            tvKode.text = "Kode Tiket: ${tiket.ticketId}"

            val formatTanggal = SimpleDateFormat(
                "dd MMMM yyyy, HH:mm",
                Locale("id", "ID")
            )

            tvTanggal.text = formatTanggal.format(
                Date(tiket.startDateTimeMillis)
            )

            tvStatus.text = when (tiket.status) {
                "USED" -> "TELAH DIGUNAKAN"
                "EXPIRED" -> "KEDALUWARSA"
                else -> "AKTIF"
            }

            ivQr.setImageBitmap(
                generateQrCode(tiket.ticketId)
            )

            if (tiket.status == "ACTIVE" && !tampilkanRiwayat) {

                btnKonfirmasi.visibility = View.VISIBLE

                btnKonfirmasi.setOnClickListener {
                    konfirmasiPenggunaan(tiket)
                }

            } else {
                btnKonfirmasi.visibility = View.GONE
            }

            containerTiket.addView(itemView)
        }
    }

    private fun konfirmasiPenggunaan(tiket: TiketEntity) {

        AlertDialog.Builder(requireContext())
            .setTitle("Konfirmasi Penggunaan Tiket")
            .setMessage(
                "Pastikan tiket telah diperiksa oleh petugas acara " +
                        "sebelum melakukan konfirmasi penggunaan. " +
                        "Dengan melanjutkan, tiket akan ditandai sebagai " +
                        "telah digunakan dan tidak dapat digunakan kembali."
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Konfirmasi") { _, _ ->

                viewLifecycleOwner.lifecycleScope.launch {

                    val berhasil = withContext(Dispatchers.IO) {

                        AppDatabase.getDatabase(
                            requireContext()
                        ).tiketDao()
                            .tandaiTiketDigunakan(tiket.ticketId)
                    }

                    if (berhasil > 0) {
                        muatDetailTiket()
                    }
                }
            }
            .show()
    }

    private fun generateQrCode(content: String): Bitmap {

        val width = 512
        val height = 512

        val hints = EnumMap<EncodeHintType, Any>(
            EncodeHintType::class.java
        )

        hints[EncodeHintType.MARGIN] = 1

        val bitMatrix = QRCodeWriter().encode(
            content,
            BarcodeFormat.QR_CODE,
            width,
            height,
            hints
        )

        val bitmap = Bitmap.createBitmap(
            width,
            height,
            Bitmap.Config.ARGB_8888
        )

        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(
                    x,
                    y,
                    if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
                )
            }
        }

        return bitmap
    }

    companion object {

        private const val ARG_EVENT_ID = "event_id"
        private const val ARG_RIWAYAT = "tampilkan_riwayat"

        fun newInstance(
            eventId: Int,
            tampilkanRiwayat: Boolean
        ): TiketDetailFragment {

            return TiketDetailFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_EVENT_ID, eventId)
                    putBoolean(ARG_RIWAYAT, tampilkanRiwayat)
                }
            }
        }
    }
}

package com.example.projek_ghania_mobile.Profile

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projek_ghania_mobile.Data.api.RetrofitClient
import com.example.projek_ghania_mobile.Data.model.UserComplaint
import com.example.projek_ghania_mobile.R
import com.example.projek_ghania_mobile.databinding.DialogFormKeluhanBinding
import com.example.projek_ghania_mobile.databinding.FragmentPusatBantuanBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class PusatBantuanFragment : Fragment() {

    private var _binding: FragmentPusatBantuanBinding? = null
    private val binding get() = _binding!!

    private var username: String = ""

    private lateinit var bantuanAdapter: BantuanAdapter

    // Daftar kategori keluhan
    private val kategoriKeluhan = listOf(
        "Akun dan Profil",
        "Event",
        "Tiket dan Transaksi",
        "Pembayaran",
        "Kendala Aplikasi",
        "Saran dan Masukan",
        "Lainnya"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPusatBantuanBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Mengatur Toolbar
        val activity = requireActivity() as AppCompatActivity
        activity.setSupportActionBar(binding.toolbarPusatBantuan)

        activity.supportActionBar?.apply {
            title = "Pusat Bantuan"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        binding.toolbarPusatBantuan.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Mengatur RecyclerView dan Adapter
        bantuanAdapter = BantuanAdapter(
            daftarKeluhan = mutableListOf(),

            // Callback Edit
            onEdit = { keluhan ->
                tampilkanDialogEditKeluhan(keluhan)
            },

            // Callback Delete
            onDelete = { keluhan ->
                tampilkanDialogHapusKeluhan(keluhan)
            }
        )

        binding.rvKeluhan.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = bantuanAdapter
        }

        // Tombol Tambah Keluhan
        binding.btnTambahKeluhan.setOnClickListener {
            tampilkanDialogTambahKeluhan()
        }

        // Mengambil username akun yang sedang login
        val sharedPreferences = requireActivity()
            .getSharedPreferences("user_pref", Context.MODE_PRIVATE)

        username = sharedPreferences.getString("username", "") ?: ""

        // Mengambil daftar keluhan
        if (username.isNotEmpty()) {
            tampilkanDaftarKeluhan()
        } else {
            binding.tvKeluhanKosong.visibility = View.VISIBLE

            Toast.makeText(
                requireContext(),
                "Username tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ==========================================
    // DROPDOWN KATEGORI
    // ==========================================

    private fun aturDropdownKategori(
        dialogBinding: DialogFormKeluhanBinding
    ) {
        val adapterKategori = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            kategoriKeluhan
        )

        dialogBinding.actvKategori.setAdapter(adapterKategori)

        // Membuka dropdown ketika kolom ditekan
        dialogBinding.actvKategori.setOnClickListener {
            dialogBinding.actvKategori.showDropDown()
        }
    }

    // ==========================================
    // CREATE: MENAMPILKAN DIALOG TAMBAH KELUHAN
    // ==========================================

    private fun tampilkanDialogTambahKeluhan() {

        if (username.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Username tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val dialogBinding = DialogFormKeluhanBinding.inflate(layoutInflater)

        // Mengatur dropdown kategori
        aturDropdownKategori(dialogBinding)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Buat Keluhan")
            .setView(dialogBinding.root)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Kirim", null)
            .create()

        dialog.setOnShowListener {

            val btnKirim = dialog.getButton(AlertDialog.BUTTON_POSITIVE)

            btnKirim.setOnClickListener {

                val kategori = dialogBinding.actvKategori.text
                    .toString().trim()

                val judul = dialogBinding.etJudulKeluhan.text
                    .toString().trim()

                val deskripsi = dialogBinding.etDeskripsiKeluhan.text
                    .toString().trim()

                // Validasi input
                when {
                    kategori.isEmpty() -> {
                        dialogBinding.tilKategori.error =
                            "Pilih kategori keluhan"
                    }

                    judul.isEmpty() -> {
                        dialogBinding.tilKategori.error = null
                        dialogBinding.tilJudulKeluhan.error =
                            "Judul keluhan harus diisi"
                    }

                    deskripsi.isEmpty() -> {
                        dialogBinding.tilJudulKeluhan.error = null
                        dialogBinding.tilDeskripsiKeluhan.error =
                            "Deskripsi keluhan harus diisi"
                    }

                    else -> {
                        dialogBinding.tilKategori.error = null
                        dialogBinding.tilJudulKeluhan.error = null
                        dialogBinding.tilDeskripsiKeluhan.error = null

                        btnKirim.isEnabled = false

                        simpanKeluhan(
                            kategori,
                            judul,
                            deskripsi,
                            dialog
                        )
                    }
                }
            }
        }

        dialog.show()
    }

    // ==========================================
    // CREATE: POST KE SUPABASE
    // ==========================================

    private fun simpanKeluhan(
        kategori: String,
        judul: String,
        deskripsi: String,
        dialog: AlertDialog
    ) {
        viewLifecycleOwner.lifecycleScope.launch {

            try {
                val keluhanBaru = UserComplaint(
                    username = username,
                    category = kategori,
                    subject = judul,
                    description = deskripsi
                )

                val response = RetrofitClient.service.insertUserComplaint(
                    apiKey = RetrofitClient.API_KEY,
                    complaint = keluhanBaru
                )

                if (response.isSuccessful &&
                    !response.body().isNullOrEmpty()
                ) {
                    Toast.makeText(
                        requireContext(),
                        "Keluhan berhasil dikirim",
                        Toast.LENGTH_SHORT
                    ).show()

                    dialog.dismiss()

                    // Memperbarui daftar keluhan
                    tampilkanDaftarKeluhan()

                } else {
                    Toast.makeText(
                        requireContext(),
                        "Gagal menyimpan keluhan: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()

                    btnAktifkanKirim(dialog)
                }

            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Terjadi kesalahan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

                btnAktifkanKirim(dialog)
            }
        }
    }

    // ==========================================
    // UPDATE: MENAMPILKAN DIALOG EDIT KELUHAN
    // ==========================================

    private fun tampilkanDialogEditKeluhan(keluhan: UserComplaint) {

        val dialogBinding = DialogFormKeluhanBinding.inflate(layoutInflater)

        // Mengatur dropdown kategori
        aturDropdownKategori(dialogBinding)

        // Mengisi form dengan data sebelumnya
        dialogBinding.actvKategori.setText(keluhan.category, false)
        dialogBinding.etJudulKeluhan.setText(keluhan.subject)
        dialogBinding.etDeskripsiKeluhan.setText(keluhan.description)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Keluhan")
            .setView(dialogBinding.root)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan Perubahan", null)
            .create()

        dialog.setOnShowListener {

            val btnSimpan = dialog.getButton(AlertDialog.BUTTON_POSITIVE)

            btnSimpan.setOnClickListener {

                val kategori = dialogBinding.actvKategori.text
                    .toString().trim()

                val judul = dialogBinding.etJudulKeluhan.text
                    .toString().trim()

                val deskripsi = dialogBinding.etDeskripsiKeluhan.text
                    .toString().trim()

                when {
                    kategori.isEmpty() -> {
                        dialogBinding.tilKategori.error =
                            "Pilih kategori keluhan"
                    }

                    judul.isEmpty() -> {
                        dialogBinding.tilKategori.error = null
                        dialogBinding.tilJudulKeluhan.error =
                            "Judul keluhan harus diisi"
                    }

                    deskripsi.isEmpty() -> {
                        dialogBinding.tilJudulKeluhan.error = null
                        dialogBinding.tilDeskripsiKeluhan.error =
                            "Deskripsi keluhan harus diisi"
                    }

                    keluhan.id == null -> {
                        Toast.makeText(
                            requireContext(),
                            "ID keluhan tidak ditemukan",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    else -> {
                        dialogBinding.tilKategori.error = null
                        dialogBinding.tilJudulKeluhan.error = null
                        dialogBinding.tilDeskripsiKeluhan.error = null

                        btnSimpan.isEnabled = false

                        updateKeluhan(
                            keluhan.id,
                            kategori,
                            judul,
                            deskripsi,
                            dialog
                        )
                    }
                }
            }
        }

        dialog.show()
    }

    // ==========================================
    // UPDATE: PATCH KE SUPABASE
    // ==========================================

    private fun updateKeluhan(
        id: Long,
        kategori: String,
        judul: String,
        deskripsi: String,
        dialog: AlertDialog
    ) {
        viewLifecycleOwner.lifecycleScope.launch {

            try {
                val keluhanDiperbarui = UserComplaint(
                    username = username,
                    category = kategori,
                    subject = judul,
                    description = deskripsi
                )

                val response = RetrofitClient.service.updateUserComplaint(
                    apiKey = RetrofitClient.API_KEY,
                    id = "eq.$id",
                    username = "eq.$username",
                    complaint = keluhanDiperbarui
                )

                if (response.isSuccessful &&
                    !response.body().isNullOrEmpty()
                ) {
                    Toast.makeText(
                        requireContext(),
                        "Keluhan berhasil diperbarui",
                        Toast.LENGTH_SHORT
                    ).show()

                    dialog.dismiss()

                    // Memperbarui daftar keluhan
                    tampilkanDaftarKeluhan()

                } else {
                    Toast.makeText(
                        requireContext(),
                        "Gagal memperbarui keluhan: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()

                    btnAktifkanKirim(dialog)
                }

            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Terjadi kesalahan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

                btnAktifkanKirim(dialog)
            }
        }
    }

    // ==========================================
    // DELETE: DIALOG KONFIRMASI
    // ==========================================

    private fun tampilkanDialogHapusKeluhan(keluhan: UserComplaint) {

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Keluhan")
            .setMessage(
                "Apakah Anda yakin ingin menghapus keluhan \"${keluhan.subject}\"?"
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->

                if (keluhan.id != null) {
                    hapusKeluhan(keluhan.id)
                } else {
                    Toast.makeText(
                        requireContext(),
                        "ID keluhan tidak ditemukan",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .show()
    }

    // ==========================================
    // DELETE: KE SUPABASE
    // ==========================================

    private fun hapusKeluhan(id: Long) {
        viewLifecycleOwner.lifecycleScope.launch {

            try {
                android.util.Log.d(
                    "DELETE_KELUHAN",
                    "ID: $id | Username: $username"
                )

                val response = RetrofitClient.service.deleteUserComplaint(
                    apiKey = RetrofitClient.API_KEY,
                    id = "eq.$id",
                    username = "eq.$username"
                )

                android.util.Log.d(
                    "DELETE_KELUHAN",
                    "Response Code: ${response.code()}"
                )

                android.util.Log.d(
                    "DELETE_KELUHAN",
                    "Response Body: ${response.body()}"
                )

                android.util.Log.d(
                    "DELETE_KELUHAN",
                    "Error Body: ${response.errorBody()?.string()}"
                )

                if (response.isSuccessful &&
                    !response.body().isNullOrEmpty()
                ) {
                    Toast.makeText(
                        requireContext(),
                        "Keluhan berhasil dihapus",
                        Toast.LENGTH_SHORT
                    ).show()

                    tampilkanDaftarKeluhan()

                } else if (response.isSuccessful) {

                    Toast.makeText(
                        requireContext(),
                        "Tidak ada data yang cocok untuk dihapus. Periksa ID dan username.",
                        Toast.LENGTH_LONG
                    ).show()

                } else {
                    Toast.makeText(
                        requireContext(),
                        "Gagal menghapus: HTTP ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                android.util.Log.e(
                    "DELETE_KELUHAN",
                    "Error: ${e.message}",
                    e
                )

                Toast.makeText(
                    requireContext(),
                    "Terjadi kesalahan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // ==========================================
    // READ: GET DAFTAR KELUHAN DARI SUPABASE
    // ==========================================

    private fun tampilkanDaftarKeluhan() {

        viewLifecycleOwner.lifecycleScope.launch {

            try {
                val response = RetrofitClient.service.getUserComplaints(
                    apiKey = RetrofitClient.API_KEY,
                    username = "eq.$username"
                )

                if (response.isSuccessful) {

                    val daftarKeluhan = response.body().orEmpty()

                    bantuanAdapter.updateData(daftarKeluhan)

                    if (daftarKeluhan.isEmpty()) {
                        binding.tvKeluhanKosong.visibility = View.VISIBLE
                        binding.rvKeluhan.visibility = View.GONE
                    } else {
                        binding.tvKeluhanKosong.visibility = View.GONE
                        binding.rvKeluhan.visibility = View.VISIBLE
                    }

                } else {
                    Toast.makeText(
                        requireContext(),
                        "Gagal mengambil keluhan: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Terjadi kesalahan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // ==========================================
    // MENGAKTIFKAN KEMBALI TOMBOL DIALOG
    // ==========================================

    private fun btnAktifkanKirim(dialog: AlertDialog) {
        if (dialog.isShowing) {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.isEnabled = true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

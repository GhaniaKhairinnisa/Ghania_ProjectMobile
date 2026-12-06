package com.example.projek_ghania_mobile.Profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.projek_ghania_mobile.Data.api.RetrofitClient
import com.example.projek_ghania_mobile.Data.model.UserProfile
import com.example.projek_ghania_mobile.LoginActivity
import com.example.projek_ghania_mobile.R
import com.example.projek_ghania_mobile.databinding.FragmentPengaturanAkunBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch


class PengaturanAkunFragment : Fragment() {

    private var _binding: FragmentPengaturanAkunBinding? = null
    private val binding get() = _binding!!

    private var username: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPengaturanAkunBinding.inflate(
            inflater, container, false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Mengatur Toolbar
        val activity = requireActivity() as AppCompatActivity
        activity.setSupportActionBar(binding.toolbarPengaturan)

        activity.supportActionBar?.apply {
            title = "Pengaturan Akun"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        binding.toolbarPengaturan.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Mengambil username dari SharedPreferences
        val sharedPreferences = requireActivity()
            .getSharedPreferences("user_pref", android.content.Context.MODE_PRIVATE)

        username = sharedPreferences.getString("username", "") ?: ""

        if (username.isNotEmpty()) {
            tampilkanDataProfil()
        } else {
            Toast.makeText(
                requireContext(),
                "Username tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Mengambil data profil dari Supabase
    private fun tampilkanDataProfil() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.service.getUserProfile(
                    apiKey = RetrofitClient.API_KEY,
                    username = "eq.$username"
                )

                if (response.isSuccessful) {
                    val dataProfil = response.body()?.firstOrNull()

                    if (dataProfil != null) {
                        binding.etNamaLengkap.setText(dataProfil.fullName)
                        binding.etEmail.setText(dataProfil.email.orEmpty())
                        binding.etNomorTelepon.setText(
                            dataProfil.phoneNumber.orEmpty()
                        )
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Data profil belum tersedia",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Gagal mengambil data profil: ${response.code()}",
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

        binding.btnSimpan.setOnClickListener {
            simpanDataProfil()
        }

        binding.btnHapusAkun.setOnClickListener {
            tampilkanDialogHapusAkun()
        }
    }


    private fun simpanDataProfil() {

        val namaLengkap = binding.etNamaLengkap.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val nomorTelepon = binding.etNomorTelepon.text.toString().trim()

        // Validasi nama lengkap
        if (namaLengkap.isEmpty()) {
            binding.etNamaLengkap.error = "Nama lengkap harus diisi"
            return
        }

        if (username.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Username tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {

            binding.btnSimpan.isEnabled = false

            try {
                // Memeriksa apakah profil sudah tersedia
                val cekProfil = RetrofitClient.service.getUserProfile(
                    apiKey = RetrofitClient.API_KEY,
                    username = "eq.$username"
                )

                if (!cekProfil.isSuccessful) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal memeriksa data profil: ${cekProfil.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }

                // Membuat objek data profil
                val profil = UserProfile(
                    username = username,
                    fullName = namaLengkap,
                    email = email.ifEmpty { null },
                    phoneNumber = nomorTelepon.ifEmpty { null }
                )

                val dataSudahAda = !cekProfil.body().isNullOrEmpty()

                // POST jika data belum ada, PATCH jika sudah ada
                val response = if (dataSudahAda) {
                    RetrofitClient.service.updateUserProfile(
                        apiKey = RetrofitClient.API_KEY,
                        username = "eq.$username",
                        profile = profil
                    )
                } else {
                    RetrofitClient.service.insertUserProfile(
                        apiKey = RetrofitClient.API_KEY,
                        profile = profil
                    )
                }

                if (response.isSuccessful) {
                    Toast.makeText(
                        requireContext(),
                        "Pengaturan akun berhasil disimpan",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Gagal menyimpan data: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Terjadi kesalahan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

            } finally {
                binding.btnSimpan.isEnabled = true
            }
        }
    }

    private fun tampilkanDialogHapusAkun() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Akun?")
            .setMessage(
                "Apakah kamu yakin ingin menghapus akun? " +
                        "Seluruh informasi profil dan pengaturan privasi akan " +
                        "dihapus secara permanen. Tindakan ini tidak dapat dibatalkan."
            )
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .setPositiveButton("Hapus Akun") { _, _ ->
                hapusAkun()
            }
            .show()
    }


    private fun hapusAkun() {

        if (username.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Username tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {

            binding.btnHapusAkun.isEnabled = false

            try {
                val response = RetrofitClient.service.deleteUserProfile(
                    apiKey = RetrofitClient.API_KEY,
                    username = "eq.$username"
                )

                if (response.isSuccessful) {

                    if (!response.body().isNullOrEmpty()) {

                        // Menghapus sesi login lokal
                        val sharedPreferences = requireActivity()
                            .getSharedPreferences(
                                "user_pref",
                                android.content.Context.MODE_PRIVATE
                            )

                        sharedPreferences.edit().clear().apply()

                        Toast.makeText(
                            requireContext(),
                            "Akun berhasil dihapus",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Kembali ke halaman Login
                        val intent = android.content.Intent(
                            requireContext(),
                            LoginActivity::class.java
                        )

                        intent.flags =
                            android.content.Intent.FLAG_ACTIVITY_NEW_TASK or
                                    android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK

                        startActivity(intent)

                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Data akun tidak ditemukan",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } else {
                    Toast.makeText(
                        requireContext(),
                        "Gagal menghapus akun: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Terjadi kesalahan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

            } finally {
                if (_binding != null) {
                    binding.btnHapusAkun.isEnabled = true
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

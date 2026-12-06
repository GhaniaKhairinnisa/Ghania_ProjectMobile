
package com.example.projek_ghania_mobile.Profile

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.projek_ghania_mobile.Data.api.RetrofitClient
import com.example.projek_ghania_mobile.Data.model.UserPrivacySettings
import com.example.projek_ghania_mobile.R
import com.example.projek_ghania_mobile.databinding.FragmentPrivasiKeamananBinding
import kotlinx.coroutines.launch

class PrivasiKeamananFragment : Fragment() {

    private var _binding: FragmentPrivasiKeamananBinding? = null
    private val binding get() = _binding!!

    private var username: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPrivasiKeamananBinding.inflate(
            inflater, container, false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Mengatur Toolbar
        val activity = requireActivity() as AppCompatActivity
        activity.setSupportActionBar(binding.toolbarPrivasi)

        activity.supportActionBar?.apply {
            title = "Privasi & Keamanan"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        binding.toolbarPrivasi.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Mengambil username akun yang sedang login
        val sharedPreferences = requireActivity()
            .getSharedPreferences("user_pref", Context.MODE_PRIVATE)

        username = sharedPreferences.getString("username", "") ?: ""

        // Mengambil pengaturan privasi dari Supabase
        if (username.isNotEmpty()) {
            tampilkanPengaturanPrivasi()
        } else {
            Toast.makeText(
                requireContext(),
                "Username tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
        }
        binding.btnSimpanPrivasi.setOnClickListener {
            simpanPengaturanPrivasi()
        }
    }

    // Mengambil pengaturan privasi dari Supabase
    private fun tampilkanPengaturanPrivasi() {

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.service.getPrivacySettings(
                    apiKey = RetrofitClient.API_KEY,
                    username = "eq.$username"
                )

                if (response.isSuccessful) {

                    val pengaturan = response.body()?.firstOrNull()

                    if (pengaturan != null) {

                        // Menampilkan pengaturan dari Supabase
                        binding.switchShowProfile.isChecked =
                            pengaturan.showProfile

                        binding.switchShowEmail.isChecked =
                            pengaturan.showEmail

                        binding.switchShowPhoneNumber.isChecked =
                            pengaturan.showPhoneNumber

                        binding.switchAllowNotifications.isChecked =
                            pengaturan.allowNotifications

                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Pengaturan privasi belum tersedia",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } else {
                    Toast.makeText(
                        requireContext(),
                        "Gagal mengambil pengaturan: ${response.code()}",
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

    // Menyimpan pengaturan privasi ke Supabase
    private fun simpanPengaturanPrivasi() {

        if (username.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Username tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {

            binding.btnSimpanPrivasi.isEnabled = false

            try {
                // Memeriksa apakah pengaturan privasi sudah tersedia
                val cekPengaturan = RetrofitClient.service.getPrivacySettings(
                    apiKey = RetrofitClient.API_KEY,
                    username = "eq.$username"
                )

                if (!cekPengaturan.isSuccessful) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal memeriksa pengaturan: ${cekPengaturan.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }

                // Mengambil nilai dari masing-masing Switch
                val pengaturan = UserPrivacySettings(
                    username = username,
                    showProfile = binding.switchShowProfile.isChecked,
                    showEmail = binding.switchShowEmail.isChecked,
                    showPhoneNumber = binding.switchShowPhoneNumber.isChecked,
                    allowNotifications = binding.switchAllowNotifications.isChecked
                )

                // Memeriksa apakah data sudah tersedia
                val dataSudahAda = !cekPengaturan.body().isNullOrEmpty()

                // POST jika belum ada, PATCH jika sudah ada
                val response = if (dataSudahAda) {

                    RetrofitClient.service.updatePrivacySettings(
                        apiKey = RetrofitClient.API_KEY,
                        username = "eq.$username",
                        settings = pengaturan
                    )

                } else {

                    RetrofitClient.service.insertPrivacySettings(
                        apiKey = RetrofitClient.API_KEY,
                        settings = pengaturan
                    )
                }

                if (response.isSuccessful) {
                    Toast.makeText(
                        requireContext(),
                        "Pengaturan privasi berhasil disimpan",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Gagal menyimpan pengaturan: ${response.code()}",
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
                    binding.btnSimpanPrivasi.isEnabled = true
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

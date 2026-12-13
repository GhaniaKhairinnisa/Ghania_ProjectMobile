package com.example.projek_ghania_mobile.Profile

import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.View.MeasureSpec
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.projek_ghania_mobile.BaseActivity
import com.example.projek_ghania_mobile.LoginActivity
import com.example.projek_ghania_mobile.R
import com.example.projek_ghania_mobile.databinding.FragmentProfileBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.projek_ghania_mobile.Tiket.RiwayatTiketFragment

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(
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

        // TOOLBAR TETAP MENGGUNAKAN PENGATURAN ASLI
        (requireActivity() as AppCompatActivity)
            .setSupportActionBar(binding.toolbar)

        (requireActivity() as AppCompatActivity)
            .supportActionBar?.title = ""

        // Mengambil username pengguna
        val sharedPref = requireContext()
            .getSharedPreferences(
                "user_pref",
                Context.MODE_PRIVATE
            )

        val username = sharedPref.getString(
            "username",
            "Kreator"
        ) ?: "Kreator"

        binding.tvNamaProfil.text = username

        // Daftar menu akun
        val menuAkun = arrayOf(
            "Pengaturan Akun",
            "Privasi & Keamanan",
            "Riwayat Transaksi"
        )

        // Daftar menu bantuan
        val menuBantuan = arrayOf(
            "Pusat Bantuan",
            "Syarat & Ketentuan"
        )

        // Adapter Standard ListView bagian akun
        binding.lvMenuProfilAkun.adapter =
            buatStandardAdapter(menuAkun)

        // Adapter Standard ListView bagian bantuan
        binding.lvMenuProfilBantuan.adapter =
            buatStandardAdapter(menuBantuan)

        // Menyesuaikan tinggi ListView di dalam NestedScrollView
        binding.lvMenuProfilAkun.post {
            sesuaikanTinggiListView(binding.lvMenuProfilAkun)
        }

        binding.lvMenuProfilBantuan.post {
            sesuaikanTinggiListView(binding.lvMenuProfilBantuan)
        }

        // Klik menu akun
        binding.lvMenuProfilAkun.setOnItemClickListener {
                _, _, position, _ ->

            when (menuAkun[position]) {

                "Pengaturan Akun" -> {
                    (requireActivity() as BaseActivity)
                        .openProfileSubFragment(
                            PengaturanAkunFragment()
                        )
                }

                "Privasi & Keamanan" -> {
                    (requireActivity() as BaseActivity)
                        .openProfileSubFragment(
                            PrivasiKeamananFragment()
                        )
                }

                "Riwayat Transaksi" -> {
                    (requireActivity() as BaseActivity)
                        .openProfileSubFragment(
                            RiwayatTiketFragment.newInstance(true)
                        )
                }
            }
        }

        // Klik menu bantuan
        binding.lvMenuProfilBantuan.setOnItemClickListener {
                _, _, position, _ ->

            when (menuBantuan[position]) {

                "Pusat Bantuan" -> {
                    (requireActivity() as BaseActivity)
                        .openProfileSubFragment(
                            PusatBantuanFragment()
                        )
                }

                "Syarat & Ketentuan" -> {
                    Toast.makeText(
                        requireContext(),
                        "Membuka: Syarat & Ketentuan",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        // Tombol Logout
        binding.btnLogoutProfil.setOnClickListener {
            tampilkanDialogLogout()
        }
    }

    // Standard ArrayAdapter dengan tampilan teks Nunito
    private fun buatStandardAdapter(
        daftarMenu: Array<String>
    ): ArrayAdapter<String> {

        return object : ArrayAdapter<String>(
            requireContext(),
            android.R.layout.simple_list_item_1,
            android.R.id.text1,
            daftarMenu
        ) {

            override fun getView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {

                val itemView = super.getView(
                    position,
                    convertView,
                    parent
                )

                val textView = itemView.findViewById<TextView>(
                    android.R.id.text1
                )

                textView.apply {
                    typeface = resources.getFont(
                        R.font.nunito_bold
                    )

                    setTextColor(
                        resources.getColor(
                            R.color.deep_ink,
                            null
                        )
                    )

                    setTextSize(
                        TypedValue.COMPLEX_UNIT_SP,
                        14f
                    )

                    setPadding(
                        16,
                        15,
                        16,
                        15
                    )

                    minHeight = 56
                    gravity = android.view.Gravity.CENTER_VERTICAL
                }

                return itemView
            }
        }
    }

    // Mengatur tinggi ListView agar seluruh item terlihat
    private fun sesuaikanTinggiListView(
        listView: ListView
    ) {

        val adapter = listView.adapter ?: return

        if (adapter.count == 0 || listView.width == 0) {
            return
        }

        var totalHeight = 0

        for (i in 0 until adapter.count) {

            val itemView = adapter.getView(
                i,
                null,
                listView
            )

            itemView.measure(
                MeasureSpec.makeMeasureSpec(
                    listView.width,
                    MeasureSpec.EXACTLY
                ),
                MeasureSpec.makeMeasureSpec(
                    0,
                    MeasureSpec.UNSPECIFIED
                )
            )

            totalHeight += itemView.measuredHeight
        }

        totalHeight += listView.dividerHeight *
                (adapter.count - 1)

        val params = listView.layoutParams
        params.height = totalHeight
        listView.layoutParams = params
    }

    // Dialog konfirmasi Logout
    private fun tampilkanDialogLogout() {

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Konfirmasi Logout")
            .setMessage(
                "Apakah Anda yakin ingin keluar?"
            )
            .setNegativeButton("Tidak") { dialog, _ ->
                dialog.dismiss()
            }
            .setPositiveButton("Ya") { _, _ ->

                val prefs = requireContext()
                    .getSharedPreferences(
                        "user_pref",
                        Context.MODE_PRIVATE
                    )

                prefs.edit().clear().apply()

                startActivity(
                    Intent(
                        requireContext(),
                        LoginActivity::class.java
                    )
                )

                requireActivity().finish()
            }
            .setCancelable(false)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

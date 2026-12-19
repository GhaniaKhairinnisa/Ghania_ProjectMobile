package com.example.projek_ghania_mobile.Tutorial

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.projek_ghania_mobile.LoginActivity
import com.example.projek_ghania_mobile.R
import com.example.projek_ghania_mobile.databinding.ActivityTutorialBinding

class TutorialActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTutorialBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityTutorialBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Mengatur jarak terhadap status bar dan navigasi Android
        ViewCompat.setOnApplyWindowInsetsListener(
            binding.root
        ) { view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            insets
        }

        // Daftar halaman tutorial
        val halaman = listOf(
            Tutorial1Fragment(),
            Tutorial2Fragment(),
            Tutorial3Fragment()
        )

        // Memasang adapter pada ViewPager2
        val pager = binding.tutorialViewPager

        pager.adapter = TutorialFragmentAdapter(
            this,
            halaman
        )

        // Menghubungkan indikator dengan ViewPager2
        binding.dotIndicator.attachTo(pager)

        // Memantau perpindahan halaman tutorial
        pager.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {

                override fun onPageSelected(position: Int) {

                    aturNavigasi(
                        position == halaman.lastIndex
                    )
                }
            }
        )

        // Mengatur tampilan navigasi awal
        aturNavigasi(
            pager.currentItem == halaman.lastIndex
        )

        // Tombol Lewati
        binding.btnLewati.setOnClickListener {
            bukaLogin()
        }

        // Tombol Selanjutnya dan Mulai Sekarang
        binding.btnLanjut.setOnClickListener {

            if (pager.currentItem == halaman.lastIndex) {

                bukaLogin()

            } else {

                pager.setCurrentItem(
                    pager.currentItem + 1,
                    true
                )
            }
        }
    }

    // Mengatur tampilan tombol berdasarkan halaman
    private fun aturNavigasi(terakhir: Boolean) {

        binding.btnLewati.visibility =
            if (terakhir) View.GONE else View.VISIBLE

        binding.btnLanjut.apply {

            text = if (terakhir) {
                getString(R.string.tutorial_mulai)
            } else {
                ""
            }

            contentDescription = if (terakhir) {
                null
            } else {
                getString(R.string.tutorial_lanjut)
            }

            iconPadding = if (terakhir) {
                (8 * resources.displayMetrics.density).toInt()
            } else {
                0
            }
        }
    }

    // Mengarahkan pengguna ke halaman Login
    private fun bukaLogin() {

        startActivity(
            Intent(this, LoginActivity::class.java)
        )

        finish()
    }
}
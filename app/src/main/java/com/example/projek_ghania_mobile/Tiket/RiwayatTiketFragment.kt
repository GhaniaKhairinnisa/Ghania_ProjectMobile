package com.example.projek_ghania_mobile.Tiket

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projek_ghania_mobile.Data.AppDatabase
import com.example.projek_ghania_mobile.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RiwayatTiketFragment : Fragment() {

    private lateinit var rvRiwayatTiket: RecyclerView
    private lateinit var tvRiwayatKosong: View
    private lateinit var riwayatTiketAdapter: RiwayatTiketAdapter

    private var tampilkanToolbar: Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_riwayat_tiket,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        tampilkanToolbar = arguments?.getBoolean(
            ARG_TAMPILKAN_TOOLBAR,
            false
        ) ?: false

        aturToolbar(view)

        rvRiwayatTiket =
            view.findViewById(R.id.rvRiwayatTiket)

        tvRiwayatKosong =
            view.findViewById(R.id.tvRiwayatKosong)

        riwayatTiketAdapter = RiwayatTiketAdapter { eventId ->
            bukaDetailRiwayat(eventId)
        }

        rvRiwayatTiket.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = riwayatTiketAdapter
        }

        muatRiwayatTiket()
    }

    override fun onResume() {
        super.onResume()

        if (::riwayatTiketAdapter.isInitialized) {
            muatRiwayatTiket()
        }
    }

    private fun aturToolbar(view: View) {

        val toolbar = view.findViewById<androidx.appcompat.widget.Toolbar>(
            R.id.toolbarRiwayatTiket
        )

        toolbar.visibility = if (tampilkanToolbar) {
            View.VISIBLE
        } else {
            View.GONE
        }

        if (tampilkanToolbar) {
            toolbar.setNavigationIcon(R.drawable.ic_arrow_back)

            toolbar.setNavigationContentDescription("Kembali")

            toolbar.setNavigationOnClickListener {
                parentFragmentManager.popBackStack()
            }
        }
    }

    private fun muatRiwayatTiket() {
        viewLifecycleOwner.lifecycleScope.launch {

            val usernameAktif = requireContext()
                .getSharedPreferences("user_pref", android.content.Context.MODE_PRIVATE)
                .getString("username", null)

            if (usernameAktif.isNullOrBlank()) {
                riwayatTiketAdapter.setData(emptyList())
                tvRiwayatKosong.visibility = View.VISIBLE
                rvRiwayatTiket.visibility = View.GONE
                return@launch
            }

            val daftarTiket = withContext(Dispatchers.IO) {
                val dao = AppDatabase.getDatabase(
                    requireContext()
                ).tiketDao()

                dao.tandaiTiketKedaluwarsa(
                    System.currentTimeMillis()
                )

                dao.getRiwayatTiket(usernameAktif)
            }

            val kelompokEvent = daftarTiket
                .groupBy { it.eventId }
                .values
                .toList()

            riwayatTiketAdapter.setData(kelompokEvent)

            tvRiwayatKosong.visibility =
                if (kelompokEvent.isEmpty()) View.VISIBLE else View.GONE

            rvRiwayatTiket.visibility =
                if (kelompokEvent.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    private fun bukaDetailRiwayat(eventId: Int) {

        val detailFragment = TiketDetailFragment.newInstance(
            eventId,
            true
        )

        requireActivity().supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_container, detailFragment)
            .addToBackStack(null)
            .commit()
    }
    companion object {

        private const val ARG_TAMPILKAN_TOOLBAR =
            "tampilkan_toolbar_riwayat"

        fun newInstance(
            tampilkanToolbar: Boolean
        ): RiwayatTiketFragment {

            return RiwayatTiketFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(
                        ARG_TAMPILKAN_TOOLBAR,
                        tampilkanToolbar
                    )
                }
            }
        }
    }
}
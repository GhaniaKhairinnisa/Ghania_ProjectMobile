package com.example.projek_ghania_mobile.Tiket

import android.content.Context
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

class TiketDigitalFragment : Fragment() {

    private lateinit var rvTiketDigital: RecyclerView
    private lateinit var tvTiketKosong: View
    private lateinit var tiketDigitalAdapter: TiketDigitalAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_tiket_digital,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        rvTiketDigital = view.findViewById(R.id.rvTiketDigital)
        tvTiketKosong = view.findViewById(R.id.tvTiketKosong)

        tiketDigitalAdapter = TiketDigitalAdapter { eventId ->
            bukaDetailTiket(eventId, false)
        }

        rvTiketDigital.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = tiketDigitalAdapter
        }

        muatTiketAktif()
    }

    override fun onResume() {
        super.onResume()

        if (::tiketDigitalAdapter.isInitialized) {
            muatTiketAktif()
        }
    }

    private fun muatTiketAktif() {
        viewLifecycleOwner.lifecycleScope.launch {

            val usernameAktif = requireContext()
                .getSharedPreferences(
                    "user_pref",
                    Context.MODE_PRIVATE
                )
                .getString("username", null)

            if (usernameAktif.isNullOrBlank()) {
                tiketDigitalAdapter.setData(emptyList())
                tvTiketKosong.visibility = View.VISIBLE
                rvTiketDigital.visibility = View.GONE
                return@launch
            }

            val daftarTiket = withContext(Dispatchers.IO) {
                val dao = AppDatabase.getDatabase(
                    requireContext()
                ).tiketDao()

                dao.tandaiTiketKedaluwarsa(
                    System.currentTimeMillis()
                )

                dao.getTiketAktif(usernameAktif)
            }

            val kelompokEvent = daftarTiket
                .groupBy { it.eventId }
                .values
                .toList()

            tiketDigitalAdapter.setData(kelompokEvent)

            tvTiketKosong.visibility =
                if (kelompokEvent.isEmpty()) View.VISIBLE else View.GONE

            rvTiketDigital.visibility =
                if (kelompokEvent.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    private fun bukaDetailTiket(
        eventId: Int,
        tampilkanRiwayat: Boolean
    ) {
        val detailFragment = TiketDetailFragment.newInstance(
            eventId,
            tampilkanRiwayat
        )

        requireActivity().supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_container, detailFragment)
            .addToBackStack(null)
            .commit()
    }
}

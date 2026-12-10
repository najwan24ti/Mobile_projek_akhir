package com.example.najwan_2tif.palmsys.kebun

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.najwan_2tif.R
import com.example.najwan_2tif.databinding.ActivityKebunBinding
import com.example.najwan_2tif.palmsys.auth.Sesi
import com.example.najwan_2tif.palmsys.supabase.BlokKebunService
import com.example.najwan_2tif.palmsys.util.BaseActivity
import com.example.najwan_2tif.palmsys.util.formatAngka
import com.example.najwan_2tif.palmsys.util.formatDesimal
import com.example.najwan_2tif.palmsys.util.panggilSupabase

/**
 * Halaman Kebun: ringkasan kebun (luas, jumlah pokok, jumlah blok) + daftar blok.
 * Data diambil dari tabel blok_kebun di Supabase (lewat BlokKebunService).
 * Tombol "+" membuka form tambah blok, ketuk blok untuk mengubah atau menghapus.
 */
class KebunActivity : BaseActivity() {
    private lateinit var binding: ActivityKebunBinding
    private val adapter = BlokKebunAdapter { blok -> bukaForm(blok) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        binding = ActivityKebunBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val jarakTombol = (binding.btnTambah.layoutParams as ViewGroup.MarginLayoutParams).bottomMargin
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, 0)
            binding.daftarBlok.updatePadding(bottom = bars.bottom + (88 * resources.displayMetrics.density).toInt())
            binding.btnTambah.updateLayoutParams<ViewGroup.MarginLayoutParams> { bottomMargin = jarakTombol + bars.bottom }
            insets
        }

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.daftarBlok.layoutManager = LinearLayoutManager(this)
        binding.daftarBlok.adapter = adapter
        binding.btnTambah.setOnClickListener { bukaForm(null) }
    }

    /** Dipanggil setiap kembali dari form, jadi daftar selalu terbaru. */
    override fun onResume() {
        super.onResume()
        // READ: ambil semua blok milik pengguna dari tabel blok_kebun
        panggilSupabase(muat = binding.progresMuat) {
            tampilkan(BlokKebunService.semua(Sesi.idPengguna(this)))
        }
    }

    private fun tampilkan(daftar: List<BlokKebun>) {
        adapter.isi(daftar)
        binding.txtKosong.isVisible = daftar.isEmpty()

        val totalLuas = daftar.sumOf { it.luasHa }
        val totalPokok = daftar.sumOf { it.jumlahPokok }.toLong()
        binding.txtTotalLuas.text = getString(R.string.kebun_luas_format, formatDesimal(totalLuas))
        binding.txtTotalPokok.text = formatAngka(totalPokok)
        binding.txtJumlahBlok.text = daftar.size.toString()

        val produktif = daftar.filter { it.fase == BlokKebun.Fase.MUDA || it.fase == BlokKebun.Fase.PRODUKTIF }
        binding.txtProduktif.text = getString(
            R.string.kebun_produktif_format,
            formatDesimal(produktif.sumOf { it.luasHa }),
            formatDesimal(totalLuas)
        )
        binding.progresProduktif.max = 100
        binding.progresProduktif.progress =
            if (totalLuas > 0) (produktif.sumOf { it.luasHa } / totalLuas * 100).toInt() else 0
    }

    /** blok = null → form tambah, selain itu form ubah. */
    private fun bukaForm(blok: BlokKebun?) {
        startActivity(Intent(this, FormBlokActivity::class.java).putExtra(FormBlokActivity.EXTRA_BLOK, blok))
    }
}

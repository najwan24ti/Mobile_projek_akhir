package com.example.najwan_2tif.palmsys.transaksi

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import com.example.najwan_2tif.R
import com.example.najwan_2tif.databinding.ActivityTransaksiBinding
import com.example.najwan_2tif.palmsys.auth.Sesi
import com.example.najwan_2tif.palmsys.supabase.TransaksiService
import com.example.najwan_2tif.palmsys.util.BaseActivity
import com.example.najwan_2tif.palmsys.util.formatRupiah
import com.example.najwan_2tif.palmsys.util.panggilSupabase

/**
 * Halaman Semua Transaksi: daftar dari tabel transaksi di Supabase (ListView + CustomAdapter).
 * Tombol "+" = tambah transaksi, ketuk baris = ubah / hapus.
 */
class TransaksiActivity : BaseActivity() {
    private lateinit var binding: ActivityTransaksiBinding
    private lateinit var adapter: TransaksiAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        binding = ActivityTransaksiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val jarakTombol = (binding.btnTambah.layoutParams as ViewGroup.MarginLayoutParams).bottomMargin
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, 0)
            binding.daftarTransaksi.updatePadding(bottom = bars.bottom + (88 * resources.displayMetrics.density).toInt())
            binding.btnTambah.updateLayoutParams<ViewGroup.MarginLayoutParams> { bottomMargin = jarakTombol + bars.bottom }
            insets
        }

        binding.toolbar.setNavigationOnClickListener { finish() }

        // ListView + CustomAdapter
        adapter = TransaksiAdapter(this)
        binding.daftarTransaksi.adapter = adapter
        binding.daftarTransaksi.emptyView = binding.txtKosong
        binding.daftarTransaksi.setOnItemClickListener { _, _, posisi, _ -> bukaForm(adapter.getItem(posisi)) }
        binding.btnTambah.setOnClickListener { bukaForm(null) }
    }

    /** Dipanggil setiap kembali dari form, jadi daftar selalu terbaru. */
    override fun onResume() {
        super.onResume()
        // READ: ambil semua transaksi pengguna dari tabel transaksi
        panggilSupabase(muat = binding.progresMuat) {
            val daftar = TransaksiService.semua(Sesi.idPengguna(this))
            adapter.isi(daftar)
            tampilkanRingkasan(daftar)
        }
    }

    private fun tampilkanRingkasan(daftar: List<Transaksi>) {
        val pemasukan = daftar.filter { it.pemasukan }.sumOf { it.nominal }
        val pengeluaran = -daftar.filter { !it.pemasukan }.sumOf { it.nominal }
        binding.txtPemasukan.text = formatRupiah(pemasukan)
        binding.txtPengeluaran.text = formatRupiah(pengeluaran)
        binding.txtJumlah.text = getString(R.string.transaksi_jumlah, daftar.size)
    }

    /** transaksi = null → form tambah, selain itu form ubah. */
    private fun bukaForm(transaksi: Transaksi?) {
        startActivity(
            Intent(this, FormTransaksiActivity::class.java)
                .putExtra(FormTransaksiActivity.EXTRA_TRANSAKSI, transaksi)
        )
    }
}

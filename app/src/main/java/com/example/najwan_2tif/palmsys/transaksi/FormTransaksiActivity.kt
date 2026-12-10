package com.example.najwan_2tif.palmsys.transaksi

import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.os.BundleCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.example.najwan_2tif.R
import com.example.najwan_2tif.databinding.ActivityFormTransaksiBinding
import com.example.najwan_2tif.palmsys.auth.Sesi
import com.example.najwan_2tif.palmsys.supabase.TransaksiService
import com.example.najwan_2tif.palmsys.util.BaseActivity
import com.example.najwan_2tif.palmsys.util.LOCALE_ID
import com.example.najwan_2tif.palmsys.util.panggilSupabase
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.abs

/**
 * Form tambah / ubah / hapus transaksi.
 * Tanpa EXTRA_TRANSAKSI = tambah (CREATE), dengan EXTRA_TRANSAKSI = ubah (UPDATE) atau hapus (DELETE).
 */
class FormTransaksiActivity : BaseActivity() {
    private lateinit var binding: ActivityFormTransaksiBinding
    private var transaksiLama: Transaksi? = null
    private var tanggal: LocalDate = LocalDate.now()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        binding = ActivityFormTransaksiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        binding.toolbar.setNavigationOnClickListener { finish() }

        transaksiLama = intent.extras?.let {
            BundleCompat.getSerializable(it, EXTRA_TRANSAKSI, Transaksi::class.java)
        }
        binding.toolbar.setTitle(
            if (transaksiLama == null) R.string.transaksi_tambah_judul else R.string.transaksi_ubah_judul
        )
        binding.btnHapus.isVisible = transaksiLama != null

        binding.grupJenis.check(R.id.btnPemasukan)
        transaksiLama?.let { isiForm(it) }
        tampilkanTanggal()

        binding.inputJudul.doAfterTextChanged { binding.layoutJudul.error = null }
        binding.inputNominal.doAfterTextChanged { binding.layoutNominal.error = null }
        binding.inputTanggal.setOnClickListener { pilihTanggal() }
        binding.btnSimpan.setOnClickListener { simpan() }
        binding.btnHapus.setOnClickListener { konfirmasiHapus() }
    }

    private fun isiForm(t: Transaksi) {
        binding.grupJenis.check(if (t.pemasukan) R.id.btnPemasukan else R.id.btnPengeluaran)
        binding.inputJudul.setText(t.judul)
        binding.inputKeterangan.setText(t.keterangan)
        binding.inputNominal.setText(abs(t.nominal).toString())
        tanggal = runCatching { LocalDate.parse(t.tanggal) }.getOrDefault(LocalDate.now())
    }

    private fun tampilkanTanggal() {
        binding.inputTanggal.setText(tanggal.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", LOCALE_ID)))
    }

    private fun pilihTanggal() {
        val pemilih = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.transaksi_tanggal)
            .setSelection(tanggal.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
            .build()
        pemilih.addOnPositiveButtonClickListener { milidetik ->
            tanggal = Instant.ofEpochMilli(milidetik).atZone(ZoneOffset.UTC).toLocalDate()
            tampilkanTanggal()
        }
        pemilih.show(supportFragmentManager, "tanggal")
    }

    private fun simpan() {
        val judul = binding.inputJudul.text.toString().trim()
        val nominal = binding.inputNominal.text.toString().toLongOrNull()
        val pemasukan = binding.grupJenis.checkedButtonId == R.id.btnPemasukan

        var valid = true
        if (judul.isEmpty()) { binding.layoutJudul.error = getString(R.string.transaksi_error_judul); valid = false }
        if (nominal == null || nominal <= 0) {
            binding.layoutNominal.error = getString(R.string.transaksi_error_nominal); valid = false
        }
        if (!valid) return

        val transaksi = Transaksi(
            id = transaksiLama?.id ?: 0,
            judul = judul,
            keterangan = binding.inputKeterangan.text.toString().trim(),
            nominal = if (pemasukan) nominal!! else -nominal!!,
            tanggal = tanggal.toString()
        )
        panggilSupabase(muat = binding.progresSimpan, tombol = binding.btnSimpan) {
            if (transaksiLama == null) {
                TransaksiService.tambah(Sesi.idPengguna(this), transaksi)   // CREATE
            } else {
                TransaksiService.ubah(transaksi)                             // UPDATE
            }
            Toast.makeText(this, getString(R.string.transaksi_tersimpan, judul), Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun konfirmasiHapus() {
        val t = transaksiLama ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.transaksi_hapus_judul, t.judul))
            .setMessage(R.string.transaksi_hapus_pesan)
            .setNegativeButton(R.string.batal, null)
            .setPositiveButton(R.string.kebun_hapus) { _, _ ->
                panggilSupabase(muat = binding.progresSimpan, tombol = binding.btnHapus) {
                    TransaksiService.hapus(t.id)                              // DELETE
                    Toast.makeText(this, getString(R.string.transaksi_terhapus, t.judul), Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .show()
    }

    companion object {
        const val EXTRA_TRANSAKSI = "extra_transaksi"
    }
}

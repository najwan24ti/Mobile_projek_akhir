package com.example.najwan_2tif.palmsys.kebun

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
import com.example.najwan_2tif.databinding.ActivityFormBlokBinding
import com.example.najwan_2tif.palmsys.auth.Sesi
import com.example.najwan_2tif.palmsys.supabase.BlokKebunService
import com.example.najwan_2tif.palmsys.supabase.SupabaseException
import com.example.najwan_2tif.palmsys.util.BaseActivity
import com.example.najwan_2tif.palmsys.util.panggilSupabase
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Calendar

/**
 * Form tambah / ubah blok kebun.
 * Tanpa EXTRA_BLOK = tambah blok baru (CREATE), dengan EXTRA_BLOK = ubah / hapus blok itu (UPDATE / DELETE).
 */
class FormBlokActivity : BaseActivity() {
    private lateinit var binding: ActivityFormBlokBinding
    private var blokLama: BlokKebun? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        binding = ActivityFormBlokBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        binding.toolbar.setNavigationOnClickListener { finish() }

        blokLama = intent.extras?.let { BundleCompat.getSerializable(it, EXTRA_BLOK, BlokKebun::class.java) }
        blokLama?.let { isiForm(it) }
        binding.toolbar.setTitle(if (blokLama == null) R.string.kebun_tambah_judul else R.string.kebun_ubah_judul)
        binding.btnHapus.isVisible = blokLama != null

        // Pesan error hilang begitu kolomnya diketik lagi
        listOf(
            binding.inputNama to binding.layoutNama, binding.inputLuas to binding.layoutLuas,
            binding.inputPokok to binding.layoutPokok, binding.inputTahun to binding.layoutTahun
        ).forEach { (input, layout) -> input.doAfterTextChanged { layout.error = null } }

        binding.btnSimpan.setOnClickListener { simpan() }
        binding.btnHapus.setOnClickListener { konfirmasiHapus() }
    }

    private fun isiForm(blok: BlokKebun) {
        binding.inputNama.setText(blok.nama)
        binding.inputLuas.setText(blok.luasHa.toString().removeSuffix(".0").replace('.', ','))
        binding.inputPokok.setText(blok.jumlahPokok.toString())
        binding.inputTahun.setText(blok.tahunTanam.toString())
        binding.inputCatatan.setText(blok.catatan)
    }

    private fun simpan() {
        listOf(binding.layoutNama, binding.layoutLuas, binding.layoutPokok, binding.layoutTahun)
            .forEach { it.error = null }

        // "blok d" -> "Blok D" supaya penulisan nama blok seragam
        val nama = binding.inputNama.text.toString().trim().split(Regex("\\s+"))
            .joinToString(" ") { kata -> kata.replaceFirstChar { it.uppercase() } }
        // Petani biasa menulis desimal pakai koma: "4,5" ha
        val luas = binding.inputLuas.text.toString().replace(',', '.').toDoubleOrNull()
        val pokok = binding.inputPokok.text.toString().toIntOrNull()
        val tahun = binding.inputTahun.text.toString().toIntOrNull()
        val tahunIni = Calendar.getInstance().get(Calendar.YEAR)
        val idLama = blokLama?.id ?: 0

        var valid = true
        if (nama.isEmpty()) { binding.layoutNama.error = getString(R.string.kebun_error_nama); valid = false }
        if (luas == null || luas <= 0) { binding.layoutLuas.error = getString(R.string.kebun_error_luas); valid = false }
        if (pokok == null || pokok <= 0) { binding.layoutPokok.error = getString(R.string.kebun_error_pokok); valid = false }
        if (tahun == null || tahun !in 1950..tahunIni) {
            binding.layoutTahun.error = getString(R.string.kebun_error_tahun, tahunIni); valid = false
        }
        if (!valid) return

        val blok = BlokKebun(idLama, nama, luas!!, pokok!!, tahun!!, binding.inputCatatan.text.toString().trim())
        panggilSupabase(muat = binding.progresSimpan, tombol = binding.btnSimpan) {
            try {
                if (blokLama == null) {
                    BlokKebunService.tambah(Sesi.idPengguna(this), blok)   // CREATE
                } else {
                    BlokKebunService.ubah(blok)                             // UPDATE
                }
            } catch (e: SupabaseException) {
                // 409 = nama blok sudah dipakai (unique user_id + nama di database)
                if (!e.dataKembar) throw e
                binding.layoutNama.error = getString(R.string.kebun_error_nama_dipakai)
                return@panggilSupabase
            }
            Toast.makeText(this, getString(R.string.kebun_tersimpan, nama), Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun konfirmasiHapus() {
        val blok = blokLama ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.kebun_hapus_judul, blok.nama))
            .setMessage(R.string.kebun_hapus_pesan)
            .setNegativeButton(R.string.batal, null)
            .setPositiveButton(R.string.kebun_hapus) { _, _ ->
                panggilSupabase(muat = binding.progresSimpan, tombol = binding.btnHapus) {
                    BlokKebunService.hapus(blok.id)                         // DELETE
                    Toast.makeText(this, getString(R.string.kebun_terhapus, blok.nama), Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .show()
    }

    companion object {
        const val EXTRA_BLOK = "extra_blok"
    }
}

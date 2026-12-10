package com.example.najwan_2tif.palmsys.profil

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.example.najwan_2tif.R
import com.example.najwan_2tif.databinding.ActivityProfilBinding
import com.example.najwan_2tif.palmsys.auth.LoginActivity
import com.example.najwan_2tif.palmsys.auth.Sesi
import com.example.najwan_2tif.palmsys.kebun.KebunActivity
import com.example.najwan_2tif.palmsys.pengaturan.PengaturanActivity
import com.example.najwan_2tif.palmsys.supabase.BlokKebunService
import com.example.najwan_2tif.palmsys.pengaturan.Tema
import com.example.najwan_2tif.palmsys.util.BaseActivity
import com.example.najwan_2tif.palmsys.util.atur
import com.example.najwan_2tif.palmsys.util.formatDesimal
import com.example.najwan_2tif.palmsys.util.panggilSupabase
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProfilActivity : BaseActivity() {
    private lateinit var binding: ActivityProfilBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        binding = ActivityProfilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        binding.toolbar.setNavigationOnClickListener { finish() }

        tampilkanIdentitas()
        tampilkanMenu()

        binding.btnKeluar.setOnClickListener { konfirmasiKeluar() }
    }

    /** Identitas diambil dari sesi login (data tabel users di Supabase). */
    private fun tampilkanIdentitas() {
        val pengguna = Sesi.pengguna(this)
        val nama = pengguna?.nama ?: intent.getStringExtra(EXTRA_NAMA).orEmpty().ifBlank { "Petani" }
        binding.txtNama.text = nama
        binding.txtAvatar.text = nama.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }

        val akun = pengguna?.akun ?: intent.getStringExtra(EXTRA_AKUN).orEmpty()
        binding.txtAkun.text = akun
        binding.txtAkun.isVisible = akun.isNotBlank()

        pengguna?.let {
            binding.txtLokasi.text = it.lokasi
            binding.txtLuas.text = getString(R.string.profil_luas_format, formatDesimal(it.luasKebun))
        }
    }

    /** Jumlah blok & luas diambil dari tabel blok_kebun, diperbarui setiap kembali ke Profil. */
    override fun onResume() {
        super.onResume()
        panggilSupabase {
            val blok = BlokKebunService.semua(Sesi.idPengguna(this))
            binding.txtBlok.text = blok.size.toString()
            if (blok.isNotEmpty()) {
                binding.txtLuas.text = getString(R.string.profil_luas_format, formatDesimal(blok.sumOf { it.luasHa }))
            }
        }
    }

    private fun tampilkanMenu() {
        // Akun
        binding.menuEditProfil.atur(R.drawable.ic_edit, R.string.profil_edit,
            R.color.tile_peach, R.color.tile_peach_bg) { segeraHadir(R.string.profil_edit) }
        binding.menuKataSandi.atur(R.drawable.ic_lock, R.string.profil_kata_sandi,
            R.color.tile_purple, R.color.tile_purple_bg) { segeraHadir(R.string.profil_kata_sandi) }
        binding.menuDataKebun.atur(R.drawable.ic_park, R.string.profil_data_kebun,
            R.color.tile_green, R.color.tile_green_bg) {
            startActivity(Intent(this, KebunActivity::class.java))
        }

        // Pengaturan: keduanya membuka halaman Pengaturan
        val tema = Tema.aktif(this)
        binding.menuWarna.atur(R.drawable.ic_palette, R.string.profil_warna_tema,
            tema.warna, R.color.palm_surface) { bukaPengaturan() }
        binding.menuWarna.txtNilai.setText(tema.nama)
        binding.menuWarna.txtNilai.isVisible = true
        binding.menuPengaturan.atur(R.drawable.ic_settings, R.string.profil_pengaturan,
            R.color.palm_text_muted, R.color.palm_surface) { bukaPengaturan() }

        // Lainnya
        binding.menuBantuan.atur(R.drawable.ic_help, R.string.profil_bantuan,
            R.color.tile_blue, R.color.tile_blue_bg) { segeraHadir(R.string.profil_bantuan) }
        binding.menuTentang.atur(R.drawable.ic_info, R.string.profil_tentang,
            R.color.palm_text_muted, R.color.palm_surface) {}
        binding.menuTentang.txtNilai.text = getString(R.string.profil_versi, versiAplikasi())
        binding.menuTentang.txtNilai.isVisible = true
        binding.menuTentang.imgPanah.isVisible = false
        binding.menuTentang.root.isClickable = false
    }

    private fun bukaPengaturan() {
        startActivity(Intent(this, PengaturanActivity::class.java))
    }

    private fun versiAplikasi(): String =
        packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()

    private fun konfirmasiKeluar() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.profil_keluar_judul)
            .setMessage(R.string.profil_keluar_pesan)
            .setNegativeButton(R.string.batal, null)
            .setPositiveButton(R.string.profil_keluar) { _, _ ->
                Sesi.keluar(this)
                startActivity(
                    Intent(this, LoginActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                )
            }
            .show()
    }

    private fun segeraHadir(@StringRes fitur: Int) {
        Toast.makeText(this, getString(R.string.segera_hadir, getString(fitur)), Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRA_NAMA = "extra_nama"
        const val EXTRA_AKUN = "extra_akun"
    }
}

package com.example.najwan_2tif.palmsys.auth

import android.content.Context
import androidx.core.content.edit

/** Data pengguna yang sedang login (dari tabel users, tanpa kata sandi). */
data class Pengguna(
    val id: Long,
    val nama: String,
    val akun: String,
    val lokasi: String,
    val luasKebun: Double
)

/**
 * Sesi login: menyimpan pengguna yang sedang masuk di HP,
 * supaya halaman lain tahu data siapa yang harus diambil dari database (user_id).
 */
object Sesi {
    private const val PREFS = "palmsys_sesi"

    fun simpan(context: Context, p: Pengguna) {
        prefs(context).edit {
            putLong("id", p.id)
            putString("nama", p.nama)
            putString("akun", p.akun)
            putString("lokasi", p.lokasi)
            putFloat("luas", p.luasKebun.toFloat())
        }
    }

    /** Pengguna yang sedang login, atau null kalau belum login. */
    fun pengguna(context: Context): Pengguna? {
        val p = prefs(context)
        if (!p.contains("id")) return null
        return Pengguna(
            id = p.getLong("id", 0),
            nama = p.getString("nama", "").orEmpty(),
            akun = p.getString("akun", "").orEmpty(),
            lokasi = p.getString("lokasi", "").orEmpty(),
            luasKebun = p.getFloat("luas", 0f).toDouble()
        )
    }

    /** id pengguna yang sedang login (0 kalau belum login). */
    fun idPengguna(context: Context): Long = prefs(context).getLong("id", 0)

    fun keluar(context: Context) = prefs(context).edit { clear() }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}

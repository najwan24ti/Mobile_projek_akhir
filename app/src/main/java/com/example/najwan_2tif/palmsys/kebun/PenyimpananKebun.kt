package com.example.najwan_2tif.palmsys.kebun

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

/**
 * Menyimpan daftar blok kebun di HP (SharedPreferences, dalam bentuk JSON).
 * Saat aplikasi pertama dibuka, diisi 3 blok contoh supaya halaman tidak kosong.
 */
object PenyimpananKebun {
    private const val PREFS = "palmsys_kebun"
    private const val KUNCI = "daftar_blok"

    private val contoh = listOf(
        BlokKebun(1, "Blok A", 4.5, 612, 2012, "Dekat jalan utama"),
        BlokKebun(2, "Blok B", 3.0, 405, 2016),
        BlokKebun(3, "Blok C", 5.0, 680, 2004, "Tanah gambut, perlu parit")
    )

    fun semua(context: Context): List<BlokKebun> {
        val teks = prefs(context).getString(KUNCI, null) ?: return contoh
        val array = JSONArray(teks)
        return List(array.length()) { i -> keBlok(array.getJSONObject(i)) }
    }

    fun cari(context: Context, id: Long): BlokKebun? = semua(context).find { it.id == id }

    /** Tambah blok baru (id = 0) atau ganti blok lama dengan id yang sama. */
    fun simpan(context: Context, blok: BlokKebun) {
        val daftar = semua(context).toMutableList()
        val indeks = daftar.indexOfFirst { it.id == blok.id }
        if (blok.id == 0L || indeks < 0) {
            val idBaru = (daftar.maxOfOrNull { it.id } ?: 0) + 1
            daftar.add(blok.copy(id = idBaru))
        } else {
            daftar[indeks] = blok
        }
        tulis(context, daftar)
    }

    fun hapus(context: Context, id: Long) {
        tulis(context, semua(context).filterNot { it.id == id })
    }

    /** Nama blok sudah dipakai blok lain? (tidak peka huruf besar/kecil) */
    fun namaDipakai(context: Context, nama: String, kecualiId: Long): Boolean =
        semua(context).any { it.id != kecualiId && it.nama.equals(nama.trim(), ignoreCase = true) }

    private fun tulis(context: Context, daftar: List<BlokKebun>) {
        val array = JSONArray()
        daftar.forEach { array.put(keJson(it)) }
        prefs(context).edit { putString(KUNCI, array.toString()) }
    }

    private fun keJson(blok: BlokKebun) = JSONObject()
        .put("id", blok.id)
        .put("nama", blok.nama)
        .put("luas", blok.luasHa)
        .put("pokok", blok.jumlahPokok)
        .put("tahun", blok.tahunTanam)
        .put("catatan", blok.catatan)

    private fun keBlok(json: JSONObject) = BlokKebun(
        id = json.getLong("id"),
        nama = json.optString("nama"),
        luasHa = json.optDouble("luas", 0.0),
        jumlahPokok = json.optInt("pokok"),
        tahunTanam = json.optInt("tahun"),
        catatan = json.optString("catatan")
    )

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}

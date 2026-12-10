package com.example.najwan_2tif.palmsys.supabase

import com.example.najwan_2tif.palmsys.kebun.BlokKebun
import org.json.JSONArray
import org.json.JSONObject

/**
 * Service CRUD untuk tabel **blok_kebun** (fitur Kebun).
 * Semua data disaring per pengguna lewat kolom user_id.
 */
object BlokKebunService {
    private const val TABEL = "blok_kebun"

    /** READ: semua blok milik pengguna, urut nama. */
    suspend fun semua(userId: Long): List<BlokKebun> {
        val array = JSONArray(SupabaseClient.get("$TABEL?user_id=eq.$userId&order=nama.asc"))
        return List(array.length()) { i -> keBlok(array.getJSONObject(i)) }
    }

    /** CREATE: tambah blok baru. */
    suspend fun tambah(userId: Long, blok: BlokKebun) {
        SupabaseClient.post(TABEL, keJson(blok).put("user_id", userId))
    }

    /** UPDATE: ubah blok berdasarkan id. */
    suspend fun ubah(blok: BlokKebun) {
        SupabaseClient.patch("$TABEL?id=eq.${blok.id}", keJson(blok))
    }

    /** DELETE: hapus blok berdasarkan id. */
    suspend fun hapus(id: Long) {
        SupabaseClient.delete("$TABEL?id=eq.$id")
    }

    private fun keJson(blok: BlokKebun) = JSONObject()
        .put("nama", blok.nama)
        .put("luas_ha", blok.luasHa)
        .put("jumlah_pokok", blok.jumlahPokok)
        .put("tahun_tanam", blok.tahunTanam)
        .put("catatan", blok.catatan)

    private fun keBlok(json: JSONObject) = BlokKebun(
        id = json.getLong("id"),
        nama = json.optString("nama"),
        luasHa = json.optDouble("luas_ha", 0.0),
        jumlahPokok = json.optInt("jumlah_pokok"),
        tahunTanam = json.optInt("tahun_tanam"),
        catatan = json.optString("catatan")
    )
}

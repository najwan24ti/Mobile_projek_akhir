package com.example.najwan_2tif.palmsys.supabase

import com.example.najwan_2tif.palmsys.transaksi.Transaksi
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs

/**
 * Service CRUD untuk tabel **transaksi** (pemasukan & pengeluaran kebun).
 * Di database nominal selalu positif + kolom "jenis"; di aplikasi pengeluaran ditulis negatif.
 */
object TransaksiService {
    private const val TABEL = "transaksi"

    /** READ: semua transaksi pengguna, yang terbaru di atas. */
    suspend fun semua(userId: Long): List<Transaksi> {
        val array = JSONArray(SupabaseClient.get("$TABEL?user_id=eq.$userId&order=tanggal.desc,id.desc"))
        return List(array.length()) { i -> keTransaksi(array.getJSONObject(i)) }
    }

    /** CREATE: tambah transaksi baru. */
    suspend fun tambah(userId: Long, transaksi: Transaksi) {
        SupabaseClient.post(TABEL, keJson(transaksi).put("user_id", userId))
    }

    /** UPDATE: ubah transaksi berdasarkan id. */
    suspend fun ubah(transaksi: Transaksi) {
        SupabaseClient.patch("$TABEL?id=eq.${transaksi.id}", keJson(transaksi))
    }

    /** DELETE: hapus transaksi berdasarkan id. */
    suspend fun hapus(id: Long) {
        SupabaseClient.delete("$TABEL?id=eq.$id")
    }

    private fun keJson(t: Transaksi) = JSONObject()
        .put("judul", t.judul)
        .put("keterangan", t.keterangan)
        .put("jenis", if (t.pemasukan) JENIS_PEMASUKAN else JENIS_PENGELUARAN)
        .put("nominal", abs(t.nominal))
        .put("tanggal", t.tanggal)

    private fun keTransaksi(json: JSONObject): Transaksi {
        val nominal = json.optLong("nominal")
        return Transaksi(
            id = json.getLong("id"),
            judul = json.optString("judul"),
            keterangan = json.optString("keterangan"),
            nominal = if (json.optString("jenis") == JENIS_PENGELUARAN) -nominal else nominal,
            tanggal = json.optString("tanggal")
        )
    }

    private const val JENIS_PEMASUKAN = "pemasukan"
    private const val JENIS_PENGELUARAN = "pengeluaran"
}

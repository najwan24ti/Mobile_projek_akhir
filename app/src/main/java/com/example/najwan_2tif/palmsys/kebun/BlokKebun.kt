package com.example.najwan_2tif.palmsys.kebun

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.example.najwan_2tif.R
import java.io.Serializable
import java.util.Calendar

/**
 * Data satu blok kebun sawit (satu baris di tabel blok_kebun).
 * Umur tanaman dihitung dari tahun tanam, lalu dipakai untuk menentukan fase tanaman.
 */
data class BlokKebun(
    val id: Long,
    val nama: String,
    val luasHa: Double,
    val jumlahPokok: Int,
    val tahunTanam: Int,
    val catatan: String = ""
) : Serializable {
    /** Umur tanaman dalam tahun (0 kalau baru ditanam tahun ini). */
    val umur: Int get() = (Calendar.getInstance().get(Calendar.YEAR) - tahunTanam).coerceAtLeast(0)

    /** Kerapatan tanaman. Standar sawit sekitar 130–143 pokok per hektar. */
    val pokokPerHa: Int get() = if (luasHa > 0) (jumlahPokok / luasHa).toInt() else 0

    val fase: Fase get() = Fase.dariUmur(umur)

    /** Fase tanaman sawit berdasarkan umur. */
    enum class Fase(@param:StringRes val label: Int, @param:ColorRes val warna: Int, @param:ColorRes val warnaLatar: Int) {
        BELUM_MENGHASILKAN(R.string.kebun_fase_tbm, R.color.tile_blue, R.color.tile_blue_bg),
        MUDA(R.string.kebun_fase_muda, R.color.tile_green, R.color.tile_green_bg),
        PRODUKTIF(R.string.kebun_fase_produktif, R.color.tile_green, R.color.tile_green_bg),
        TUA(R.string.kebun_fase_tua, R.color.palm_yellow, R.color.palm_yellow_soft),
        PEREMAJAAN(R.string.kebun_fase_peremajaan, R.color.tile_peach, R.color.tile_peach_bg);

        companion object {
            fun dariUmur(umur: Int) = when {
                umur < 3 -> BELUM_MENGHASILKAN   // TBM: belum berbuah
                umur < 9 -> MUDA                 // mulai panen, buah masih kecil
                umur < 19 -> PRODUKTIF           // puncak produksi
                umur < 25 -> TUA                 // produksi mulai turun
                else -> PEREMAJAAN               // saatnya replanting
            }
        }
    }
}

package com.example.najwan_2tif.palmsys.transaksi

import com.example.najwan_2tif.R
import com.example.najwan_2tif.palmsys.util.LOCALE_ID
import java.io.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Satu transaksi kebun (satu baris di tabel transaksi).
 * Nominal positif = pemasukan, negatif = pengeluaran. Tanggal ditulis "yyyy-MM-dd".
 */
data class Transaksi(
    val id: Long = 0,
    val judul: String,
    val keterangan: String,
    val nominal: Long,
    val tanggal: String = LocalDate.now().toString()
) : Serializable {
    val pemasukan: Boolean get() = nominal >= 0

    val ikon: Int get() = if (pemasukan) R.drawable.ic_eco else R.drawable.ic_receipt

    /** "29 Sep · 3.780 kg" */
    val keteranganTampil: String
        get() {
            val tgl = runCatching {
                LocalDate.parse(tanggal).format(DateTimeFormatter.ofPattern("d MMM", LOCALE_ID))
            }.getOrDefault(tanggal)
            return if (keterangan.isBlank()) tgl else "$tgl · $keterangan"
        }
}

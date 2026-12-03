package com.example.najwan_2tif.palmsys.kebun

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.najwan_2tif.R
import com.example.najwan_2tif.databinding.ItemBlokKebunBinding
import com.example.najwan_2tif.palmsys.util.formatAngka
import com.example.najwan_2tif.palmsys.util.formatDesimal

/**
 * Adapter RecyclerView untuk daftar blok di halaman Kebun.
 * Tiap item memakai layout item_blok_kebun.xml.
 */
class BlokKebunAdapter(
    private val onKlik: (BlokKebun) -> Unit
) : RecyclerView.Adapter<BlokKebunAdapter.BlokViewHolder>() {

    private var daftar: List<BlokKebun> = emptyList()

    class BlokViewHolder(val binding: ItemBlokKebunBinding) : RecyclerView.ViewHolder(binding.root)

    fun isi(daftarBaru: List<BlokKebun>) {
        daftar = daftarBaru
        @Suppress("NotifyDataSetChanged")
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BlokViewHolder {
        val binding = ItemBlokKebunBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BlokViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BlokViewHolder, position: Int) {
        val blok = daftar[position]
        val b = holder.binding
        val context = b.root.context
        val warna = context.getColor(blok.fase.warna)
        val warnaLatar = context.getColor(blok.fase.warnaLatar)

        // "Blok A" -> "A", "Blok Belakang" -> "BE"
        b.txtInisial.text = blok.nama.replace(Regex("^blok", RegexOption.IGNORE_CASE), "").trim()
            .substringBefore(' ').take(2).uppercase().ifBlank { "?" }
        b.txtInisial.setTextColor(warna)
        b.txtInisial.backgroundTintList = ColorStateList.valueOf(warnaLatar)

        b.txtNama.text = blok.nama
        b.txtFase.setText(blok.fase.label)
        b.txtFase.setTextColor(warna)
        b.txtFase.backgroundTintList = ColorStateList.valueOf(warnaLatar)

        b.txtLuas.text = context.getString(R.string.kebun_luas_format, formatDesimal(blok.luasHa))
        b.txtPokok.text = context.getString(R.string.kebun_pokok_format, formatAngka(blok.jumlahPokok.toLong()))
        b.txtUmur.text = context.getString(R.string.kebun_umur_format, blok.umur, blok.tahunTanam)

        b.txtCatatan.text = blok.catatan
        b.txtCatatan.isVisible = blok.catatan.isNotBlank()

        b.root.setOnClickListener { onKlik(blok) }
    }

    override fun getItemCount(): Int = daftar.size
}

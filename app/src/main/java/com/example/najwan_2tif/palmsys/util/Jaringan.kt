package com.example.najwan_2tif.palmsys.util

import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.najwan_2tif.palmsys.supabase.SupabaseException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Jalankan pemanggilan ke Supabase tanpa membuat layar macet.
 * - [muat]  : view loading (progress bar) yang tampil selama proses berjalan
 * - [tombol]: tombol yang dimatikan sementara supaya tidak ditekan dua kali
 * Kalau gagal (misalnya tidak ada internet), pesan errornya ditampilkan sebagai Toast.
 */
fun AppCompatActivity.panggilSupabase(
    muat: View? = null,
    tombol: View? = null,
    aksi: suspend () -> Unit
): Job = lifecycleScope.launch {
    muat?.isVisible = true
    tombol?.isEnabled = false
    try {
        aksi()
    } catch (e: SupabaseException) {
        Toast.makeText(this@panggilSupabase, e.message, Toast.LENGTH_LONG).show()
    } finally {
        muat?.isVisible = false
        tombol?.isEnabled = true
    }
}

# Struktur Proyek PalmSys

Alur aplikasi: **Onboarding → Login (atau Daftar) → Beranda → Catat Penjualan / Transaksi / Kebun / Profil → Pengaturan**

## Cara cepat mencari file

Satu fitur = satu folder Kotlin. Layout & teksnya memakai **awalan nama yang sama** dengan foldernya,
jadi kalau mau mengubah fitur Kebun cukup cari kata `kebun`:

| Mau mengubah... | Kode Kotlin (folder) | Layout (`res/layout/`) | Teks (`strings.xml`) |
|---|---|---|---|
| Layar pengenalan | `onboarding/` | `activity_onboarding`, `item_onboarding` | `onboarding_...` |
| Login & Daftar akun | `auth/` | `activity_login`, `activity_daftar` | `login_...`, `daftar_...` |
| Beranda | `beranda/` | `activity_beranda`, `item_menu_beranda` | `beranda_...`, `nav_...` |
| Catat penjualan TBS | `penjualan/` | `activity_catat_penjualan` | `penjualan_...` |
| Semua transaksi (CRUD) | `transaksi/` | `activity_transaksi`, `item_transaksi`, `activity_form_transaksi` | `transaksi_...` |
| **Kebun & blok** | `kebun/` | `activity_kebun`, `item_blok_kebun`, `activity_form_blok` | `kebun_...` |
| Profil | `profil/` | `activity_profil`, `item_menu_profil` | `profil_...` |
| Pengaturan & warna tema | `pengaturan/` | `activity_pengaturan`, `item_pilihan_warna` | `pengaturan_...` |
| Koneksi database Supabase | `supabase/` | – | – |

Tips di Android Studio: tekan **Shift dua kali** lalu ketik nama file (misal `KebunActivity`), atau
**Ctrl+Shift+F** lalu ketik `kebun_` untuk melihat semua teks halaman Kebun.

## Peta folder

```
app/src/main/
├── AndroidManifest.xml            ← daftar semua halaman (Activity), diberi nomor sesuai alur
├── java/com/example/najwan_2tif/palmsys/
│   ├── onboarding/                ← 0. layar pengenalan
│   ├── auth/                      ← 1. login, daftar, sesi pengguna
│   ├── beranda/                   ← 2. halaman utama + grid menu
│   ├── penjualan/                 ← 3. catat penjualan TBS + scan nota
│   ├── transaksi/                 ← 3b. semua transaksi (tambah/ubah/hapus)
│   ├── kebun/                     ← 3c. data kebun & blok (tambah/ubah/hapus)
│   ├── profil/                    ← 4. profil petani
│   ├── pengaturan/                ← 5. warna tema & pengaturan
│   ├── supabase/                  ← koneksi database (REST API Supabase)
│   ├── komponen/                  ← tampilan buatan sendiri (kaca, navigasi bawah)
│   └── util/                      ← alat bantu umum (BaseActivity, format angka)
└── res/
    ├── layout/    drawable/    values/    color/    menu/
```

## Kode Kotlin
`app/src/main/java/com/example/najwan_2tif/palmsys/`

| Folder | File | Isi |
|---|---|---|
| `onboarding/` | `OnboardingActivity.kt` | Layar pengenalan 3 halaman (ViewPager2), muncul sekali saat pertama buka |
| `onboarding/` | `OnboardingAdapter.kt`, `HalamanOnboarding.kt` | Adapter + data tiap halaman onboarding |
| `auth/` | `LoginActivity.kt` | Halaman login |
| `auth/` | `DaftarActivity.kt` | Halaman registrasi akun baru (validasi isian) |
| `auth/` | `Pengguna.kt` | Model pengguna + `Sesi` (menyimpan pengguna yang sedang login di SharedPreferences) |
| `beranda/` | `BerandaActivity.kt` | Halaman beranda (saldo, menu, transaksi terakhir, navigasi bawah) |
| `beranda/` | `MenuBerandaAdapter.kt`, `MenuBeranda.kt` | **RecyclerView** grid menu 4 kolom di Beranda |
| `penjualan/` | `CatatPenjualanActivity.kt` | Form catat penjualan TBS + rumus hitungnya |
| `penjualan/` | `PembacaNota.kt` | Fitur scan nota: baca berat bruto dari teks OCR ML Kit (tes: `app/src/test/.../PembacaNotaTest.kt`) |
| `transaksi/` | `Transaksi.kt` | Model data satu transaksi (dipakai Beranda & halaman Transaksi) |
| `transaksi/` | `TransaksiActivity.kt` | Halaman Semua Transaksi (ListView) + tombol Tambah transaksi |
| `transaksi/` | `FormTransaksiActivity.kt` | Form tambah / ubah / hapus transaksi (pemasukan atau pengeluaran) |
| `transaksi/` | `TransaksiAdapter.kt` | **CustomAdapter** (turunan `BaseAdapter`) untuk ListView transaksi |
| `kebun/` | `KebunActivity.kt` | Halaman Kebun: ringkasan (luas, pokok, jumlah blok, bagian yang sudah berbuah) + daftar blok |
| `kebun/` | `FormBlokActivity.kt` | Form tambah / ubah / hapus blok, dengan validasi isian |
| `kebun/` | `BlokKebunAdapter.kt` | **RecyclerView** adapter untuk card blok |
| `kebun/` | `BlokKebun.kt` | Model data blok + hitung umur & fase tanaman (Belum berbuah, Muda, Produktif, Tua, Perlu peremajaan) |
| `profil/` | `ProfilActivity.kt` | Halaman profil (identitas, ringkasan kebun dari `kebun/`, pengaturan, keluar) |
| `pengaturan/` | `PengaturanActivity.kt` | Halaman pengaturan: pilih warna tema, notifikasi, sinkron |
| `pengaturan/` | `Tema.kt` | Daftar warna tema (Oranye, Merah, Ungu, Hijau, Biru) + simpan pilihan user |
| `komponen/` | `KacaDrawable.kt` | Background card kaca (liquid glass) yang dipakai dari XML (`bg_kartu.xml`, `bg_saldo_card.xml`, dll.) |
| `komponen/` | `LiquidGlassNav.kt` | Navigasi bawah bergaya Liquid Glass (custom View: digambar di `onDraw`, gerak pakai simulasi pegas) |
| `util/` | `BaseActivity.kt` | Induk semua halaman: memasang warna tema pilihan user |
| `util/` | `BarisMenu.kt` | Fungsi `atur()` untuk mengisi satu baris menu (`item_menu_profil.xml`) |
| `supabase/` | `SupabaseClient.kt` | Pengirim request HTTP (OkHttp) ke REST API Supabase: `get`, `post`, `patch`, `delete` |
| `supabase/` | `UserService.kt` | Tabel `users`: `daftar()` (Register → INSERT) dan `masuk()` (login lewat fungsi `rpc/masuk`) |
| `supabase/` | `BlokKebunService.kt` | CRUD tabel `blok_kebun` |
| `supabase/` | `TransaksiService.kt` | CRUD tabel `transaksi` |
| `util/` | `Jaringan.kt` | `panggilSupabase { }`: jalankan request di background, tampilkan loading & pesan error |
| `util/` | `Format.kt` | Format angka & rupiah (`formatRupiah`, `formatAngka`, `formatDesimal`) |

Fitur baru → buat folder baru di `palmsys/` (misal `pengeluaran/`, `laporan/`), lalu ikuti pola folder `kebun/`:
`<Fitur>Activity.kt` (halaman), `<Model>.kt` (data), `supabase/<Fitur>Service.kt` (simpan data ke database), `<Model>Adapter.kt` (daftar).

## Database Supabase
- Project Supabase **palmsys**, 3 tabel: `users` (Register), `blok_kebun` (CRUD 1), `transaksi` (CRUD 2).
- Skema lengkap (tabel, RLS, fungsi `masuk`): [`supabase/schema.sql`](supabase/schema.sql) — jalankan sekali di SQL Editor Supabase.
- Diagram tldraw: [`docs/diagram_supabase.tldr`](docs/diagram_supabase.tldr) (buka di tldraw.com → menu → Open), berisi 2 halaman:
  1. **Database & Service**: tabel, relasi, service, dan Activity (gambar: `docs/diagram_supabase.png`)
  2. **Flowchart Aplikasi**: alur aplikasi dalam 8 frame, masing-masing ada kotak penjelasan (gambar: `docs/flowchart_aplikasi.png`)
- Capture hasil Register & CRUD: `docs/capture_supabase/`.
- URL & key **tidak** ikut di-push. Tambahkan di `local.properties`:
  ```
  supabase.url=https\://<project-ref>.supabase.co
  supabase.key=<publishable key>
  ```

## Cara membuka halaman Kebun
- Tab **Kebun** di navigasi bawah Beranda
- Menu **Blok Kebun** di grid Beranda
- Baris **Data kebun & blok** di halaman Profil

## Resource
`app/src/main/res/` (Android tidak mengizinkan subfolder di sini, jadi file dikelompokkan lewat awalan nama)

| Folder | Aturan nama | Contoh |
|---|---|---|
| `layout/` | `activity_<halaman>.xml` untuk halaman, `item_<nama>.xml` untuk potongan berulang | `activity_kebun.xml`, `item_blok_kebun.xml` |
| `drawable/` | `ic_` = ikon, `bg_` = latar/bentuk | `ic_add.xml`, `bg_saldo_card.xml` |
| `menu/` | `menu_<tempat>.xml` | `menu_catat_penjualan.xml` |
| `color/` | warna yang berubah saat dipilih | `chip_bg.xml`, `chip_text.xml` |
| `values/strings.xml` | dikelompokkan per halaman: `login_`, `beranda_`, `kebun_`, ... | `kebun_simpan` |
| `values/colors.xml` | `palm_` = warna dasar, `tema_` = warna tema, `tile_` = warna ikon menu | `palm_text`, `tile_green` |
| `values/themes.xml` | `Theme.PalmSys` (oranye) + `.Merah`, `.Ungu`, `.Hijau`, `.Biru` | |

## Warna tema (bisa diganti user)
- Jangan tulis `@color/palm_orange...` langsung di layout. Pakai warna tema:
  `?attr/warnaUtama`, `?attr/warnaUtamaGelap`, `?attr/warnaUtamaLembut` (didefinisikan di `values/attrs.xml`).
- Tiap warna punya style di `values/themes.xml`: `Theme.PalmSys` (oranye), `Theme.PalmSys.Merah`, `.Ungu`, `.Hijau`, `.Biru`.
- Halaman baru wajib `extends BaseActivity` (bukan `AppCompatActivity`) supaya ikut berganti warna.
- Tambah warna baru: tambah 3 warna di `colors.xml` → 1 style di `themes.xml` → 1 baris di `Tema.kt`.

## Card kaca (liquid glass)
- Semua card memakai background kaca dari `KacaDrawable`. Cukup pakai `@drawable/bg_kartu` (putih), `bg_saldo_card` (warna tema),
  `bg_kartu_pengingat` (kuning), `bg_ringkasan`, `bg_banner_offline`, atau `bg_saldo_item` (kotak kaca kecil di dalam card berwarna).
- Atur tampilannya di file XML-nya: `app:kacaPekat` (0 = bening, 1 = tidak tembus), `app:kacaRadius`, `app:kacaWarnaAwal/Akhir`.
- Supaya efek kaca terlihat, halaman memakai background bercahaya: `bg_beranda` (Beranda & Onboarding) dan `bg_halaman` (halaman lain).

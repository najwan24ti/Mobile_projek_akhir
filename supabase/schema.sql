-- =====================================================================
-- Database PalmSys (Supabase / PostgreSQL)
-- Jalankan sekali di Supabase Dashboard > SQL Editor.
--
-- 3 tabel:
--   users       : akun petani (diisi dari halaman Daftar / Register)
--   blok_kebun  : data blok kebun sawit milik user      (fitur CRUD 1)
--   transaksi   : pemasukan & pengeluaran kebun         (fitur CRUD 2)
-- =====================================================================

-- 1. Tabel users ------------------------------------------------------
create table public.users (
id bigint generated always as identity primary key,
nama text not null check (char_length(nama) >= 3),
akun text not null,                        -- email atau nomor HP (untuk login)
lokasi text not null,
luas_kebun numeric(8,2) not null check (luas_kebun > 0),
password_hash text not null,               -- SHA-256, kata sandi asli tidak disimpan
created_at timestamptz not null default now()
);

-- 2. Tabel blok_kebun -------------------------------------------------
create table public.blok_kebun (
id bigint generated always as identity primary key,
user_id bigint not null references public.users(id) on delete cascade,
nama text not null,
luas_ha numeric(8,2) not null check (luas_ha > 0),
jumlah_pokok int not null check (jumlah_pokok > 0),
tahun_tanam int not null check (tahun_tanam between 1950 and 2100),
catatan text not null default '',
created_at timestamptz not null default now(),
unique (user_id, nama)
);

-- 3. Tabel transaksi --------------------------------------------------
create table public.transaksi (
id bigint generated always as identity primary key,
user_id bigint not null references public.users(id) on delete cascade,
judul text not null,
keterangan text not null default '',
jenis text not null check (jenis in ('pemasukan', 'pengeluaran')),
nominal bigint not null check (nominal > 0),
tanggal date not null default current_date,
created_at timestamptz not null default now()
);

-- satu akun hanya boleh didaftarkan sekali (huruf besar/kecil dianggap sama)
create unique index users_akun_unik on public.users (lower(akun));
create index on public.blok_kebun (user_id);
create index on public.transaksi (user_id, tanggal desc);

-- Keamanan (Row Level Security) ---------------------------------------
-- users: aplikasi hanya boleh MENAMBAH (register). Membaca data user tidak boleh
-- langsung, supaya password_hash tidak bisa diambil; login lewat fungsi masuk().
alter table public.users enable row level security;
alter table public.blok_kebun enable row level security;
alter table public.transaksi enable row level security;

create policy "register user baru" on public.users
for insert to anon with check (true);

create policy "kelola blok kebun" on public.blok_kebun
for all to anon using (true) with check (true);

create policy "kelola transaksi" on public.transaksi
for all to anon using (true) with check (true);

grant insert on public.users to anon;
grant select, insert, update, delete on public.blok_kebun, public.transaksi to anon;

-- Fungsi login: cocokkan akun + hash sandi, kembalikan data user tanpa hash.
create or replace function public.masuk(p_akun text, p_hash text)
returns table (id bigint, nama text, akun text, lokasi text, luas_kebun numeric)
language sql
security definer
set search_path = public
as $$
select u.id, u.nama, u.akun, u.lokasi, u.luas_kebun
from public.users u
where lower(u.akun) = lower(trim(p_akun)) and u.password_hash = p_hash;
$$;

revoke all on function public.masuk(text, text) from public;
grant execute on function public.masuk(text, text) to anon;

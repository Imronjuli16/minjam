# Minjam - Aplikasi Pinjaman Online (Spring Boot)

Java 21+ | Spring Boot 3.3 | PostgreSQL | JWT | Swagger UI

## Cara menjalankan
1. Buat database:  `CREATE DATABASE minjam;`
2. Sesuaikan user/password DB di `src/main/resources/application.properties`
   (atau set environment variable `DB_USERNAME`, `DB_PASSWORD`, `DB_URL`).
3. Buka folder ini di VS Code (File > Open Folder).
4. Jalankan lewat tombol **Run** di `MinjamApplication.java`, atau terminal:
   ```
   mvn spring-boot:run
   ```
   (Belum punya Maven? Jalankan sekali `mvn wrapper:wrapper` setelah Maven terpasang,
   atau pakai Spring Boot Dashboard di VS Code.)
5. Tabel dibuat otomatis. Akun admin awal: `admin@minjam.com` / `admin123`.
6. Dokumentasi API: http://localhost:8080/swagger-ui.html
   Contoh request: file `requests.http` (extension REST Client).

## Endpoint
| Method | URL | Akses | Fungsi |
|---|---|---|---|
| POST | /api/auth/register | publik | daftar nasabah |
| POST | /api/auth/login | publik | login, dapat token JWT |
| POST | /api/loans | USER | ajukan pinjaman |
| GET | /api/loans | USER | daftar pinjaman saya |
| GET | /api/loans/{id} | USER/ADMIN | detail + jadwal cicilan |
| POST | /api/loans/{id}/pay | USER | bayar cicilan berikutnya |
| GET | /api/admin/loans?status= | ADMIN | semua pinjaman |
| PUT | /api/admin/loans/{id}/approve | ADMIN | setujui (buat jadwal cicilan) |
| PUT | /api/admin/loans/{id}/reject | ADMIN | tolak |

Header untuk endpoint yang dilindungi: `Authorization: Bearer <token>`

## Struktur paket (com.minjam)
- `config` : SecurityConfig, DataInitializer (admin awal)
- `security` : JwtService, JwtAuthFilter, CustomUserDetailsService
- `entity` : AppUser, Loan, Installment + enum
- `repository` : Spring Data JPA
- `service` : AuthService, LoanService (logika bisnis: bunga, cicilan, approval)
- `controller` : AuthController, LoanController, AdminLoanController
- `dto` : request/response (record)
- `exception` : error handling global


# PARKIRKU — Smart Parking Management System

**Final Project Pemrograman Berorientasi Objek (PBO)**

Sekolah Tinggi Teknologi Terpadu Nurul Fikri  
Program Studi Teknik Informatika  
Tahun Akademik 2026/2027

---

## Profil Anggota Kelompok 18

**Topik:** Simulasi Sistem Parkir Kendaraan (*ParkirKu — Smart Parking Management System*)

| No | Nama | NIM | Peran | Fokus Utama |
|---:|---|---|---|---|
| 1 | Muhammad Sultan Ridho | 0110225099 | Ketua Kelompok & Core OOP | Arsitektur project, setup Maven/Git, layer `model`, dan pilar utama OOP |
| 2 | Akmal Aditya Lokananta | 0110225115 | Database & Data Access | Desain `dbparkir.sql`, constraint, JDBC, `PreparedStatement`, DAO, CRUD, dan SQL JOIN |
| 3 | Refaldi Rahman | 0110225167 | Business Logic & Testing | Logika masuk/keluar, perhitungan biaya, transaksi database, exception handling, dan pengujian |
| 4 | Alfandi Panca Saputra | 0110225026 | GUI, Animasi & Simulasi | Antarmuka Java Swing/FlatLaf, denah 2D `Graphics2D`, simulasi otomatis, statistik, dan export CSV |
| 5 | Hammad Wildan Hidayat | 0110225017 | Dokumentasi Pendukung | Pendataan teknologi, panduan instalasi, batasan sistem, dan kesimpulan |

### Pembagian Tugas dan Materi Penjelasan

#### 1. Muhammad Sultan Ridho (`0110225099`) — Ketua Kelompok & Core OOP
- **Bagian yang Dikerjakan:**
  - Koordinasi arsitektur project, konfigurasi Maven (`pom.xml`), struktur package, alur Git/GitHub, serta titik masuk utama aplikasi (`app/Main.java`).
  - Perancangan dan implementasi seluruh class pada package `model` (`Kendaraan`, `Motor`, `Mobil`, `JenisKendaraan`, `SlotParkir`, `TarifParkir`, dan `TransaksiParkir`).
  - Penerapan konsep inti OOP pada model data (encapsulation, constructor, inheritance, abstraction, polymorphism, method overriding, dan method overloading).
- **Bagian Penjelasan (README / Presentasi):**
  - **Bab 1** — Deskripsi Project
  - **Bab 2** — Tujuan Pengembangan
  - **Bab 5** — Struktur Project
  - **Bab 6** — Arsitektur Aplikasi
  - **Bab 7.1–7.6, 7.8–7.9** — Class & Object, Encapsulation, Constructor, Inheritance, Abstraction, Polymorphism, Method Overriding, dan Method Overloading

#### 2. Akmal Aditya Lokananta (`0110225115`) — Database & Data Access
- **Bagian yang Dikerjakan:**
  - Perancangan skema PostgreSQL pada `dbparkir.sql` (5 tabel, 5 primary key, 6 foreign key, data awal 40 baris) beserta seluruh constraint termasuk partial unique index `slot_aktif`.
  - Konfigurasi koneksi database menggunakan JDBC dan environment variable `DB_PASSWORD` pada `util/KoneksiDB.java`.
  - Pembuatan interface dan implementasi pada package `dao` (`JenisKendaraanDao`, `KendaraanDao`, `SlotParkirDao`, `TarifParkirDao`, `TransaksiParkirDao` beserta kelas `*DaoImpl`, serta `ParkirGateDao`, `ResetParkirDao`, dan `LaporanParkirDao`).
  - Implementasi `PreparedStatement`, `try-with-resources`, operasi CRUD lengkap (Kendaraan, Slot Parkir, Tarif Parkir), dan query laporan menggunakan SQL `JOIN` 5 tabel.
- **Bagian Penjelasan (README / Presentasi):**
  - **Bab 7.7** — Interface (studi kasus interface DAO)
  - **Bab 8** — Implementasi Database & Entity Relationship Diagram (ERD)
  - **Bab 9** — Database Constraint
  - **Bab 10** — JDBC
  - **Bab 11** — PreparedStatement
  - **Bab 12** — Data Access Object (DAO)
  - **Bab 13** — Implementasi CRUD
  - **Bab 14** — SQL JOIN

#### 3. Refaldi Rahman (`0110225167`) — Business Logic & Testing
- **Bagian yang Dikerjakan:**
  - Pengembangan logika bisnis kendaraan masuk dan keluar pada `service/ParkirService.java` (validasi nomor plat, pencegahan parkir ganda, pencarian slot otomatis, dan pengikatan tarif aktif).
  - Implementasi perhitungan durasi (`Duration`) dan total biaya parkir menggunakan `BigDecimal` dengan pembulatan ke atas dan minimum 1 jam.
  - Pengaturan database transaction (`setAutoCommit(false)`, `commit()`, `rollback()`, `FOR UPDATE`) serta exception handling pada alur layanan dan database.
  - Pembuatan dan pelaksanaan pengujian manual (`TestModel`, `TestDao`, `TestDaoParkir`, `TestDaoTransaksi`, dan `TestParkirService`) serta verifikasi skenario error handling.
- **Bagian Penjelasan (README / Presentasi):**
  - **Bab 7.10** — Exception Handling
  - **Bab 15** — Logika Bisnis Aplikasi (Kendaraan Masuk & Keluar)
  - **Bab 16** — Perhitungan Biaya Parkir
  - **Bab 17** — Database Transaction
  - **Bab 22** — Pengujian Aplikasi & Skenario Uji

#### 4. Alfandi Panca Saputra (`0110225026`) — GUI, Animasi & Simulasi
- **Bagian yang Dikerjakan:**
  - Perancangan antarmuka desktop Java Swing dengan tema modern FlatLaf pada package `ui` (Dashboard, Gate Control, Master Data, navigasi `CardLayout`, `SwingWorker`, dan `Timer`).
  - Pembuatan visualisasi denah parkir 2D dan animasi kendaraan menggunakan `Graphics2D` pada `ui/ParkingMapPanel.java` (20 slot: A01–A10 Motor, B01–B10 Mobil).
  - Pengembangan fitur simulasi otomatis pada `service/SimulasiService.java` yang terintegrasi dengan `ui/DashboardParkir.java` (plat berawalan `SIM`, rasio aktivitas masuk 60% dan keluar 40%).
  - Pengembangan `ui/LaporanParkirPanel.java`, mencakup statistik transaksi, grafik pendapatan 7 hari terakhir berbasis `Graphics2D`, filter/pencarian (`TableRowSorter` & `RowFilter`), serta export laporan ke CSV.
- **Bagian Penjelasan (README / Presentasi):**
  - **Bab 4** — Fitur Aplikasi (sekaligus alur demo antarmuka)
  - **Bab 18** — Graphical User Interface (GUI)
  - **Bab 19** — Animasi dan Simulasi
  - **Bab 20** — Statistik dan Export Laporan

#### 5. Hammad Wildan Hidayat (`0110225017`) — Dokumentasi Pendukung
- **Bagian yang Dikerjakan:**
  - Pendataan daftar teknologi dan tools yang digunakan selama pengembangan project.
  - Penyusunan panduan instalasi dan langkah menjalankan aplikasi di lingkungan lokal.
  - Pencatatan batasan sistem versi saat ini serta penyusunan bagian penutup/kesimpulan pada dokumentasi project.
- **Bagian Penjelasan (README / Presentasi):**
  - **Bab 3** — Teknologi yang Digunakan
  - **Bab 21** — Cara Menjalankan Aplikasi
  - **Bab 23** — Batasan Sistem
  - **Bab 24** — Kesimpulan

---

## 1. Deskripsi Project

ParkirKu merupakan aplikasi desktop manajemen parkir berbasis Java Swing dan PostgreSQL yang dirancang untuk membantu pengelolaan kendaraan, slot parkir, tarif, transaksi, serta laporan pendapatan parkir.

Aplikasi ini menerapkan konsep Object-Oriented Programming (OOP), koneksi database menggunakan JDBC, Data Access Object (DAO), PreparedStatement, CRUD, dan SQL JOIN.

ParkirKu juga dilengkapi dengan visualisasi denah parkir 2D dan simulasi kendaraan masuk serta keluar secara otomatis.

## 2. Tujuan Pengembangan

- Menerapkan konsep Pemrograman Berorientasi Objek.
- Mengintegrasikan Java dengan database PostgreSQL.
- Menerapkan pengelolaan data menggunakan CRUD.
- Mempermudah pengelolaan transaksi parkir.
- Menghasilkan laporan transaksi dan pendapatan.
- Membuat antarmuka aplikasi desktop yang interaktif.

## 3. Teknologi yang Digunakan

| Teknologi | Kegunaan |
|---|---|
| Java JDK 27 | Bahasa pemrograman utama |
| Java Swing | Antarmuka aplikasi desktop |
| Graphics2D | Visualisasi dan animasi kendaraan |
| FlatLaf 3.6.1 | Tema antarmuka modern |
| PostgreSQL 18 | Database relasional |
| JDBC 42.7.14 | Koneksi Java dengan PostgreSQL |
| Maven | Pengelolaan dependency |
| IntelliJ IDEA | Integrated Development Environment |
| pgAdmin 4 | Pengelolaan database |
| Git dan GitHub | Version control dan kolaborasi |

## 4. Fitur Aplikasi

### Dashboard

- Menampilkan total kapasitas parkir.
- Menampilkan jumlah slot tersedia.
- Menampilkan jumlah slot terisi.
- Menampilkan pendapatan hari ini.
- Visualisasi denah parkir secara dinamis.

### Gate Control

- Registrasi kendaraan masuk.
- Pencatatan kendaraan keluar.
- Penentuan slot parkir otomatis.
- Perhitungan durasi dan biaya parkir.
- Validasi nomor plat kendaraan.

### Simulation Control

- Start Simulation.
- Stop Simulation.
- Restart Simulation.
- Reset Data.
- Pengaturan kecepatan simulasi.
- Log aktivitas simulasi.

### Master Data

- CRUD Data Kendaraan.
- Pengelolaan Jenis Kendaraan.
- CRUD Slot Parkir.
- CRUD Tarif Parkir.
- Pencarian data.
- Validasi data duplikat.

### Laporan Parkir

- Riwayat transaksi.
- Laporan menggunakan SQL JOIN.
- Statistik kendaraan motor dan mobil.
- Statistik pendapatan parkir.
- Grafik pendapatan tujuh hari terakhir.
- Filter status transaksi.
- Export laporan ke CSV.

## 5. Struktur Project

```text
ParkirKu/
├── src/
│   └── main/
│       └── java/
│           ├── app/
│           ├── model/
│           ├── dao/
│           ├── service/
│           ├── util/
│           └── ui/
├── dbparkir.sql
├── pom.xml
├── .gitignore
└── README.md
```

### Penjelasan Package

| Package | Fungsi |
|---|---|
| app | Program utama dan pengujian manual |
| model | Representasi objek dan atribut data |
| dao | Pengelolaan akses database |
| service | Logika bisnis aplikasi |
| util | Konfigurasi koneksi database |
| ui | Antarmuka aplikasi Java Swing |

## 6. Arsitektur Aplikasi

```mermaid
flowchart TD
    A[Main Application] --> B[User Interface]
    B --> C[Service]
    B --> D[Data Access Object]
    C --> D
    C --> M[Model]
    D --> M
    C --> E[JDBC Connection]
    D --> E
    E --> F[(PostgreSQL)]
```

Aplikasi menggunakan pemisahan tanggung jawab antara antarmuka, model, logika bisnis, dan akses database.

Service menangani proses transaksi parkir, sedangkan DAO bertanggung jawab menjalankan operasi SQL. Beberapa halaman master data dan laporan mengakses DAO secara langsung.

Pemisahan tersebut membuat kode lebih terstruktur dan mudah dikembangkan.

## 7. Penerapan Konsep Pemrograman Berorientasi Objek

### 7.1 Class dan Object

Class merupakan rancangan yang mendefinisikan atribut dan perilaku suatu objek. Object merupakan instance dari sebuah class.

Class yang digunakan dalam ParkirKu antara lain:

- Kendaraan
- Motor
- Mobil
- JenisKendaraan
- SlotParkir
- TarifParkir
- TransaksiParkir

Contoh pembuatan objek:

```java
Kendaraan kendaraan = new Motor("B1234ABC", 1);
```

Objek tersebut merepresentasikan kendaraan motor dengan nomor plat tertentu.

Lokasi implementasi: [Package Model](src/main/java/model).

### 7.2 Encapsulation

Encapsulation merupakan konsep pembungkusan atribut dan method dalam sebuah class dengan membatasi akses langsung terhadap atribut.

Contoh implementasi:

```java
private String nomorPlat;

public String getNomorPlat() {
    return nomorPlat;
}

public void setNomorPlat(String nomorPlat) {
    this.nomorPlat = nomorPlat;
}
```

Atribut menggunakan access modifier `private`, sedangkan akses terhadap atribut dilakukan melalui getter dan setter.

Validasi data dilakukan pada bagian UI dan service sesuai kebutuhan aplikasi.

Lokasi implementasi: [Kendaraan.java](src/main/java/model/Kendaraan.java).

### 7.3 Constructor

Constructor digunakan untuk menginisialisasi atribut ketika objek dibuat.

```java
public Kendaraan(String nomorPlat, int idJenis) {
    this.nomorPlat = nomorPlat;
    this.idJenis = idJenis;
}
```

Constructor membantu memberikan nilai awal pada objek kendaraan.

Lokasi implementasi: [Kendaraan.java](src/main/java/model/Kendaraan.java).

### 7.4 Inheritance

Inheritance merupakan konsep pewarisan atribut dan method dari superclass kepada subclass.

Pada ParkirKu, class Motor dan Mobil mewarisi class Kendaraan.

```java
public class Motor extends Kendaraan {

    public Motor(String nomorPlat, int idJenis) {
        super(nomorPlat, idJenis);
    }

    @Override
    public String getNamaJenis() {
        return "Motor";
    }
}
```

Kata kunci `extends` digunakan untuk pewarisan, sedangkan `super` digunakan untuk memanggil constructor superclass.

```mermaid
classDiagram
    Kendaraan <|-- Motor
    Kendaraan <|-- Mobil

    class Kendaraan {
        <<abstract>>
        -int idKendaraan
        -String nomorPlat
        -int idJenis
        +getNomorPlat() String
        +getNamaJenis() String
    }

    class Motor {
        +getNamaJenis() String
    }

    class Mobil {
        +getNamaJenis() String
    }
```

Lokasi implementasi:

- [Kendaraan.java](src/main/java/model/Kendaraan.java)
- [Motor.java](src/main/java/model/Motor.java)
- [Mobil.java](src/main/java/model/Mobil.java)

### 7.5 Abstraction

Abstraction digunakan untuk mendefinisikan karakteristik umum suatu objek tanpa harus menjelaskan seluruh detail implementasinya.

ParkirKu menerapkan abstract class pada class Kendaraan.

```java
public abstract class Kendaraan {

    private int idKendaraan;
    private String nomorPlat;
    private int idJenis;

    public abstract String getNamaJenis();
}
```

Class Kendaraan tidak dapat dibuat menjadi objek secara langsung.

Method abstrak `getNamaJenis()` diimplementasikan oleh subclass Motor dan Mobil.

Potongan kode tersebut merupakan ringkasan bagian abstract class.

Lokasi implementasi: [Kendaraan.java](src/main/java/model/Kendaraan.java).

### 7.6 Polymorphism

Polymorphism memungkinkan objek yang berbeda digunakan melalui tipe referensi yang sama.

Contoh penggunaan:

```java
Kendaraan motor = new Motor("B1234ABC", 1);
Kendaraan mobil = new Mobil("B5678XYZ", 2);

System.out.println(motor.getNamaJenis());
System.out.println(mobil.getNamaJenis());
```

Output:

```text
Motor
Mobil
```

Meskipun kedua objek menggunakan tipe referensi Kendaraan, method yang dijalankan mengikuti implementasi subclass masing-masing.

Pada aplikasi, konsep ini digunakan ketika DAO mengubah ResultSet menjadi objek Motor atau Mobil dan menyimpannya dalam `List<Kendaraan>`.

Lokasi implementasi: [KendaraanDaoImpl.java](src/main/java/dao/KendaraanDaoImpl.java).

### 7.7 Interface

Interface merupakan kontrak yang mendefinisikan method yang harus diimplementasikan oleh suatu class.

Contoh interface DAO:

```java
public interface KendaraanDao {

    int insert(Kendaraan kendaraan)
            throws SQLException;

    List<Kendaraan> findAll()
            throws SQLException;

    Kendaraan findByPlat(String nomorPlat)
            throws SQLException;

    int update(Kendaraan kendaraan)
            throws SQLException;

    int delete(int idKendaraan)
            throws SQLException;
}
```

Interface tersebut diimplementasikan oleh class KendaraanDaoImpl.

```java
public class KendaraanDaoImpl
        implements KendaraanDao {
    // Implementasi method DAO
}
```

Interface yang digunakan:

- JenisKendaraanDao
- KendaraanDao
- SlotParkirDao
- TarifParkirDao
- TransaksiParkirDao

Lokasi implementasi: [Package DAO](src/main/java/dao).

### 7.8 Method Overriding

Method overriding terjadi ketika subclass memberikan implementasi terhadap method yang diwarisi dari superclass atau interface.

```java
@Override
public String getNamaJenis() {
    return "Mobil";
}
```

Method `getNamaJenis()` pada Motor mengembalikan Motor, sedangkan pada Mobil mengembalikan Mobil.

Overriding juga digunakan pada implementasi DAO dan method `paintComponent()` untuk menggambar antarmuka.

### 7.9 Method Overloading

Method overloading memungkinkan penggunaan nama method atau constructor yang sama dengan parameter berbeda.

Contoh constructor pada TransaksiParkir:

```java
public TransaksiParkir() {
}

public TransaksiParkir(
        int idKendaraan,
        int idSlot,
        int idTarif,
        OffsetDateTime waktuMasuk) {

    this.idKendaraan = idKendaraan;
    this.idSlot = idSlot;
    this.idTarif = idTarif;
    this.waktuMasuk = waktuMasuk;
}
```

Constructor tanpa parameter digunakan ketika objek akan diisi melalui setter, sedangkan constructor dengan parameter digunakan saat membuat transaksi baru.

Lokasi implementasi: [TransaksiParkir.java](src/main/java/model/TransaksiParkir.java).

### 7.10 Exception Handling

Exception handling digunakan untuk menangani kesalahan selama aplikasi berjalan.

Contoh konsep penanganan transaksi:

```java
try {
    // Menjalankan operasi database
    con.commit();
} catch (SQLException | RuntimeException e) {
    rollback(con, e);
    throw e;
}
```

ParkirKu menggunakan exception handling untuk menangani:

- Kesalahan koneksi database.
- Nomor plat tidak valid.
- Kendaraan sudah terparkir.
- Kendaraan tidak ditemukan.
- Slot parkir penuh.
- Tarif tidak tersedia.
- Data duplikat.
- Penghapusan data yang memiliki relasi.

Kesalahan ditampilkan melalui dialog peringatan pada antarmuka.

Lokasi implementasi: [ParkirService.java](src/main/java/service/ParkirService.java).

## 8. Implementasi Database

Database ParkirKu menggunakan PostgreSQL dengan nama `dbparkir`.

Database terdiri dari lima tabel, lima primary key, dan enam foreign key.

| Tabel | Fungsi |
|---|---|
| jenis_kendaraan | Menyimpan referensi jenis kendaraan |
| kendaraan | Menyimpan data kendaraan |
| slot_parkir | Menyimpan lokasi slot parkir |
| tarif_parkir | Menyimpan tarif berdasarkan jenis |
| transaksi_parkir | Menyimpan riwayat transaksi parkir |

### Struktur Tabel

| Tabel | Primary Key | Foreign Key |
|---|---|---|
| jenis_kendaraan | id_jenis | - |
| kendaraan | id_kendaraan | id_jenis |
| slot_parkir | id_slot | id_jenis |
| tarif_parkir | id_tarif | id_jenis |
| transaksi_parkir | id_transaksi | id_kendaraan, id_slot, id_tarif |

### Entity Relationship Diagram

```mermaid
erDiagram
    jenis_kendaraan ||--o{ kendaraan : memiliki
    jenis_kendaraan ||--o{ slot_parkir : menentukan
    jenis_kendaraan ||--o{ tarif_parkir : memiliki
    kendaraan ||--o{ transaksi_parkir : melakukan
    slot_parkir ||--o{ transaksi_parkir : digunakan
    tarif_parkir ||--o{ transaksi_parkir : menetapkan

    jenis_kendaraan {
        int id_jenis PK
        varchar nama_jenis
    }

    kendaraan {
        int id_kendaraan PK
        varchar nomor_plat
        int id_jenis FK
    }

    slot_parkir {
        int id_slot PK
        varchar nomor_slot
        int id_jenis FK
        varchar keterangan
    }

    tarif_parkir {
        int id_tarif PK
        int id_jenis FK
        numeric tarif_per_jam
    }

    transaksi_parkir {
        int id_transaksi PK
        int id_kendaraan FK
        int id_slot FK
        int id_tarif FK
        timestamptz waktu_masuk
        timestamptz waktu_keluar
        numeric total_biaya
    }
```

### Data Contoh

| Tabel | Jumlah Data |
|---|---:|
| jenis_kendaraan | 5 |
| kendaraan | 5 |
| slot_parkir | 20 |
| tarif_parkir | 5 |
| transaksi_parkir | 5 |
| **Total** | **40** |

Jumlah tersebut merupakan data awal pada file database yang disertakan.

File database: [dbparkir.sql](dbparkir.sql).

## 9. Database Constraint

Database menggunakan beberapa constraint untuk menjaga integritas data.

| Constraint | Fungsi |
|---|---|
| PRIMARY KEY | Identitas unik setiap data |
| FOREIGN KEY | Menjaga hubungan antartabel |
| UNIQUE | Mencegah data tertentu menjadi duplikat |
| NOT NULL | Memastikan atribut wajib memiliki nilai |
| CHECK | Membatasi nilai agar sesuai aturan |
| Partial Unique Index | Mencegah transaksi aktif ganda |

Contoh partial unique index:

```sql
CREATE UNIQUE INDEX slot_aktif
ON transaksi_parkir (id_slot)
WHERE waktu_keluar IS NULL;
```

Index tersebut memastikan satu slot tidak digunakan oleh lebih dari satu transaksi aktif pada waktu yang sama.

## 10. JDBC (Java Database Connectivity)

JDBC digunakan untuk menghubungkan aplikasi Java dengan database PostgreSQL.

Koneksi database dikelola melalui class KoneksiDB.

```java
private static final String URL =
        "jdbc:postgresql://localhost:5432/dbparkir";

private static final String USER = "postgres";

private static final String PASSWORD =
        System.getenv("DB_PASSWORD");
```

Koneksi dibuat menggunakan:

```java
return DriverManager.getConnection(
        URL, USER, PASSWORD);
```

Password menggunakan environment variable agar tidak tersimpan langsung dalam source code GitHub.

Lokasi implementasi: [KoneksiDB.java](src/main/java/util/KoneksiDB.java).

## 11. PreparedStatement

PreparedStatement digunakan untuk menjalankan perintah SQL dengan parameter.

Contoh:

```java
String sql = """
        INSERT INTO kendaraan
        (nomor_plat, id_jenis)
        VALUES (?, ?)
        """;

try (Connection con = KoneksiDB.getConnection();
     PreparedStatement ps =
             con.prepareStatement(sql)) {

    ps.setString(1, kendaraan.getNomorPlat());
    ps.setInt(2, kendaraan.getIdJenis());

    return ps.executeUpdate();
}
```

Keuntungan PreparedStatement:

- Memisahkan parameter dari perintah SQL.
- Membantu mencegah SQL Injection.
- Mempermudah pengisian parameter.
- Membuat operasi SQL lebih terstruktur.

Aplikasi juga menggunakan try-with-resources untuk menutup Connection, PreparedStatement, dan ResultSet secara otomatis ketika tidak lagi digunakan.

Lokasi implementasi: [KendaraanDaoImpl.java](src/main/java/dao/KendaraanDaoImpl.java).

## 12. Data Access Object (DAO)

DAO digunakan untuk memisahkan logika akses database dari antarmuka dan logika bisnis.

| Interface | Implementasi |
|---|---|
| JenisKendaraanDao | JenisKendaraanDaoImpl |
| KendaraanDao | KendaraanDaoImpl |
| SlotParkirDao | SlotParkirDaoImpl |
| TarifParkirDao | TarifParkirDaoImpl |
| TransaksiParkirDao | TransaksiParkirDaoImpl |

Selain itu, terdapat DAO khusus:

| Class | Fungsi |
|---|---|
| ParkirGateDao | Mencari kendaraan, slot, dan tarif |
| ResetParkirDao | Menghapus data simulasi atau transaksi |
| LaporanParkirDao | Mengambil laporan menggunakan JOIN |

```mermaid
classDiagram
    KendaraanDao <|.. KendaraanDaoImpl
    JenisKendaraanDao <|.. JenisKendaraanDaoImpl
    SlotParkirDao <|.. SlotParkirDaoImpl
    TarifParkirDao <|.. TarifParkirDaoImpl
    TransaksiParkirDao <|.. TransaksiParkirDaoImpl

    KendaraanDaoImpl ..> KoneksiDB
    JenisKendaraanDaoImpl ..> KoneksiDB
    SlotParkirDaoImpl ..> KoneksiDB
    TarifParkirDaoImpl ..> KoneksiDB
    TransaksiParkirDaoImpl ..> KoneksiDB
```

Lokasi implementasi: [Package DAO](src/main/java/dao).

## 13. Implementasi CRUD

CRUD merupakan singkatan dari Create, Read, Update, dan Delete.

| Operasi | SQL | Fungsi |
|---|---|---|
| Create | INSERT | Menambahkan data |
| Read | SELECT | Menampilkan data |
| Update | UPDATE | Mengubah data |
| Delete | DELETE | Menghapus data |

CRUD lengkap diterapkan pada tiga tabel utama:

| Tabel | Create | Read | Update | Delete |
|---|---|---|---|---|
| Kendaraan | Ya | Ya | Ya | Ya |
| Slot Parkir | Ya | Ya | Ya | Ya |
| Tarif Parkir | Ya | Ya | Ya | Ya |

Operasi Update kendaraan digunakan untuk mengubah nomor plat. Update slot digunakan untuk mengubah keterangan lokasi.

Data yang masih memiliki relasi transaksi tidak dapat dihapus sembarangan. Tarif yang sudah digunakan tidak dapat diubah atau dihapus melalui menu tarif.

Jenis kendaraan memiliki form tambah dan tabel referensi, sedangkan transaksi parkir dikelola melalui proses kendaraan masuk dan keluar.

## 14. SQL JOIN

SQL JOIN digunakan untuk menggabungkan informasi dari beberapa tabel yang saling berhubungan.

Pada ParkirKu, laporan transaksi menggunakan JOIN terhadap lima tabel.

```sql
SELECT
    t.id_transaksi,
    k.nomor_plat,
    j.nama_jenis,
    s.nomor_slot,
    t.waktu_masuk,
    t.waktu_keluar,
    p.tarif_per_jam,
    t.total_biaya,
    CASE
        WHEN t.waktu_keluar IS NULL
        THEN 'Terparkir'
        ELSE 'Selesai'
    END AS status
FROM transaksi_parkir t
JOIN kendaraan k
    ON t.id_kendaraan = k.id_kendaraan
JOIN jenis_kendaraan j
    ON k.id_jenis = j.id_jenis
JOIN slot_parkir s
    ON t.id_slot = s.id_slot
JOIN tarif_parkir p
    ON t.id_tarif = p.id_tarif
ORDER BY t.waktu_masuk DESC;
```

Hasil JOIN memungkinkan pengguna melihat nomor plat, jenis kendaraan, nomor slot, waktu parkir, tarif, biaya, dan status transaksi tanpa hanya menampilkan ID.

Lokasi implementasi: [LaporanParkirDao.java](src/main/java/dao/LaporanParkirDao.java).

## 15. Logika Bisnis Aplikasi

### Kendaraan Masuk

```mermaid
flowchart TD
    A[Input nomor plat dan jenis] --> B{Data valid?}
    B -- Tidak --> C[Tampilkan peringatan]
    B -- Ya --> D[Cari atau daftarkan kendaraan]
    D --> E{Sudah terparkir?}
    E -- Ya --> C
    E -- Tidak --> F{Slot tersedia?}
    F -- Tidak --> C
    F -- Ya --> G[Ambil tarif aktif]
    G --> H[Simpan transaksi]
    H --> I[Perbarui dashboard]
    I --> J[Tampilkan animasi]
```

Ketika kendaraan masuk, aplikasi mencari slot kosong sesuai jenis kendaraan dan menyimpan transaksi ke database.

### Kendaraan Keluar

```mermaid
flowchart TD
    A[Input nomor plat] --> B[Cari transaksi aktif]
    B --> C{Transaksi ditemukan?}
    C -- Tidak --> D[Tampilkan peringatan]
    C -- Ya --> E[Ambil tarif saat masuk]
    E --> F[Hitung durasi parkir]
    F --> G[Hitung total biaya]
    G --> H[Simpan waktu keluar]
    H --> I[Slot kembali tersedia]
    I --> J[Perbarui laporan]
```

Ketika kendaraan keluar, aplikasi menghitung biaya berdasarkan durasi parkir dan tarif yang tersimpan pada transaksi.

Lokasi implementasi: [ParkirService.java](src/main/java/service/ParkirService.java).

## 16. Perhitungan Biaya Parkir

Rumus biaya parkir:

```text
Jam Tagihan = Pembulatan durasi ke atas
Total Biaya = Jam Tagihan × Tarif Per Jam
```

Minimum pembayaran adalah satu jam.

Contoh tarif awal:

| Jenis | Tarif per Jam |
|---|---:|
| Motor | Rp2.000 |
| Mobil | Rp5.000 |

Contoh perhitungan motor:

| Durasi | Jam Tagihan | Total Biaya |
|---|---:|---:|
| 30 menit | 1 jam | Rp2.000 |
| 60 menit | 1 jam | Rp2.000 |
| 90 menit | 2 jam | Rp4.000 |
| 120 menit | 2 jam | Rp4.000 |

Implementasi:

```java
long jam = durasi.toHours();

if (!durasi.minusHours(jam).isZero()) {
    jam++;
}

jam = Math.max(1, jam);

BigDecimal totalBiaya =
        tarif.getTarifPerJam().multiply(
                BigDecimal.valueOf(jam)
        );
```

BigDecimal digunakan untuk merepresentasikan nilai uang secara tepat.

Duration digunakan untuk menghitung selisih waktu masuk dan keluar.

## 17. Database Transaction

Database transaction digunakan untuk menjaga konsistensi data ketika beberapa operasi database harus dijalankan sebagai satu kesatuan.

ParkirKu menggunakan:

- `setAutoCommit(false)` untuk mengatur transaksi manual.
- `commit()` untuk menyimpan perubahan ketika seluruh proses berhasil.
- `rollback()` untuk membatalkan perubahan jika terjadi kesalahan.
- `FOR UPDATE` untuk membantu mengendalikan akses bersamaan terhadap data tertentu.

Contohnya, apabila proses kendaraan masuk gagal karena slot penuh, perubahan dalam transaksi tersebut dapat dibatalkan.

Lokasi implementasi: [ParkirService.java](src/main/java/service/ParkirService.java).

## 18. Graphical User Interface (GUI)

Antarmuka ParkirKu dibuat menggunakan Java Swing.

| Komponen | Fungsi |
|---|---|
| JFrame | Jendela utama aplikasi |
| JPanel | Panel pengelompokan komponen |
| JLabel | Menampilkan informasi |
| JButton | Tombol interaksi |
| JTextField | Input data |
| JComboBox | Pilihan data |
| JTable | Menampilkan data berbentuk tabel |
| JScrollPane | Menampilkan area yang dapat digulir |
| JOptionPane | Dialog informasi dan peringatan |
| CardLayout | Navigasi antarhalaman |
| SwingWorker | Menjalankan proses database tanpa memblokir UI |
| Timer | Mengatur interval simulasi dan animasi |

FlatLaf digunakan untuk memberikan tema antarmuka gelap yang modern.

Lokasi implementasi: [Package UI](src/main/java/ui).

## 19. Animasi dan Simulasi

Animasi kendaraan dibuat menggunakan Graphics2D melalui class ParkingMapPanel.

Animasi menampilkan kendaraan berdasarkan perubahan transaksi aktif di database.

Kapasitas awal parkir terdiri dari:

- A01 sampai A10 untuk Motor.
- B01 sampai B10 untuk Mobil.

Simulasi otomatis dikelola oleh SimulasiService dan menggunakan ParkirService untuk menjalankan proses masuk dan keluar.

Simulasi menggunakan nomor plat khusus dengan awalan SIM agar dapat dibedakan dari kendaraan manual.

Apabila slot kosong dan kendaraan simulasi tersedia, sistem memiliki peluang aktivitas masuk sebesar 60% dan keluar sebesar 40%. Kondisi parkiran penuh dapat memicu kendaraan simulasi keluar.

Data simulasi tersimpan di database dan dapat muncul dalam laporan.

Lokasi implementasi:

- [ParkingMapPanel.java](src/main/java/ui/ParkingMapPanel.java)
- [SimulasiService.java](src/main/java/service/SimulasiService.java)
- [DashboardParkir.java](src/main/java/ui/DashboardParkir.java)

## 20. Statistik dan Export Laporan

Halaman laporan menampilkan:

- Total transaksi.
- Jumlah transaksi motor.
- Jumlah transaksi mobil.
- Total pendapatan.
- Grafik pendapatan tujuh hari terakhir.

Grafik dibuat menggunakan Graphics2D tanpa library grafik tambahan.

Pencarian dan filter menggunakan TableRowSorter dan RowFilter.

Laporan dapat diekspor dalam format CSV dan dibuka menggunakan aplikasi spreadsheet seperti Microsoft Excel.

Data yang diekspor mengikuti hasil filter dan urutan tabel yang ditampilkan.

Lokasi implementasi: [LaporanParkirPanel.java](src/main/java/ui/LaporanParkirPanel.java).

## 21. Cara Menjalankan Aplikasi

### Persyaratan

- Java JDK 27 sesuai konfigurasi Maven.
- IntelliJ IDEA.
- PostgreSQL 18.
- Maven.

### Instalasi

1. Clone atau download repository ParkirKu.
2. Buka project melalui IntelliJ IDEA.
3. Muat dependency Maven melalui pom.xml.
4. Buat database kosong bernama dbparkir.
5. Restore file dbparkir.sql menggunakan psql.

```bash
psql -h localhost -p 5432 -U postgres -d dbparkir -X -v ON_ERROR_STOP=1 --single-transaction -f dbparkir.sql
```

6. Buka Run > Edit Configurations pada IntelliJ.
7. Tambahkan environment variable:

```text
DB_PASSWORD=password_postgresql_lokal
```

8. Sesuaikan konfigurasi database apabila diperlukan.
9. Jalankan app/Main.java.
10. Pastikan status Database online muncul.

Gunakan password PostgreSQL masing-masing dan jangan menyimpan password asli dalam repository.

## 22. Pengujian Aplikasi

Project memiliki beberapa class pengujian manual:

| Class | Tujuan |
|---|---|
| TestModel | Pengujian objek model |
| TestDao | Pengujian akses data |
| TestDaoParkir | Pengujian DAO slot dan tarif |
| TestDaoTransaksi | Pengujian transaksi |
| TestParkirService | Pengujian logika kendaraan masuk dan keluar |

Skenario pengujian aplikasi mencakup:

- Koneksi database.
- Penambahan kendaraan.
- Pengubahan data.
- Penghapusan data.
- Validasi nomor plat.
- Kendaraan masuk dan keluar.
- Perhitungan biaya parkir.
- Simulasi kendaraan.
- Pencarian dan filter laporan.
- Export CSV.
- Backup dan restore database.

Gunakan database pengujian apabila menjalankan pengujian yang dapat mengubah atau menghapus data.

## 23. Batasan Sistem

- Sistem operasional melayani Motor dan Mobil.
- Bus, Truk, dan Sepeda merupakan data referensi tambahan.
- Denah mendukung maksimal 20 slot sesuai rancangan saat ini.
- Animasi merupakan simulasi visual, bukan integrasi perangkat fisik.
- Sistem belum terintegrasi dengan pembayaran elektronik.
- Sistem belum memiliki reservasi parkir online.
- Reset Data menghapus kendaraan dan transaksi secara permanen.

## 24. Kesimpulan

ParkirKu merupakan aplikasi manajemen parkir yang mengintegrasikan konsep Pemrograman Berorientasi Objek dengan database relasional dan antarmuka desktop.

Penerapan Encapsulation, Inheritance, Abstraction, Polymorphism, Interface, DAO, JDBC, PreparedStatement, CRUD, serta SQL JOIN menghasilkan aplikasi yang memiliki struktur kode terorganisasi dan dapat dikembangkan lebih lanjut.

Aplikasi ini menjadi implementasi pembelajaran PBO dalam bentuk sistem manajemen parkir yang interaktif.

---

**ParkirKu — Smart Parking Management System**

Final Project Pemrograman Berorientasi Objek  
Teknik Informatika — STT Terpadu Nurul Fikri

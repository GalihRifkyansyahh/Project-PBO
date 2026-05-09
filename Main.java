import java.util.ArrayList;
import java.util.Scanner;

// ============================================================================
// 1. SUPERCLASS (ABSTRACTION & INHERITANCE)
// ============================================================================
abstract class Pelanggan {
    protected String nama;
    protected int jamMulai;
    protected int lamaMain;
    protected String jenisPelanggan;

    public Pelanggan(String nama, int jamMulai, int lamaMain, String jenisPelanggan) {
        this.nama = nama;
        this.jamMulai = jamMulai;
        this.lamaMain = lamaMain;
        this.jenisPelanggan = jenisPelanggan;
    }

    public String getNama() { return nama; }
    public int getJamMulai() { return jamMulai; }
    public int getJamSelesai() { return jamMulai + lamaMain; }
    public String getJenisPelanggan() { return jenisPelanggan; }
    
    // Method abstrak untuk memicu Polymorphism
    public abstract double hitungBiaya();
    public abstract String getStatusTransaksi();
}

// ============================================================================
// 2. SUBCLASS PELANGGAN BIASA (POLYMORPHISM)
// ============================================================================
class PelangganBiasa extends Pelanggan {
    private boolean isBooking;

    public PelangganBiasa(String nama, int jamMulai, int lamaMain, boolean isBooking) {
        super(nama, jamMulai, lamaMain, "Pelanggan Biasa");
        this.isBooking = isBooking;
    }

    @Override
    public double hitungBiaya() {
        return lamaMain * 30000;
    }

    @Override
    public String getStatusTransaksi() {
        return isBooking ? "BOOKING" : "DATANG LANGSUNG";
    }

    public double hitungDP() {
        return hitungBiaya() / 2;
    }
    
    public boolean getIsBooking() {
        return isBooking;
    }
}

// ============================================================================
// 3. SUBCLASS MEMBER (POLYMORPHISM)
// ============================================================================
class Member extends Pelanggan {
    private String idMember;
    private String hariTetap;
    private int sisaSesi;

    public Member(String nama, String idMember, String hariTetap, int jamMulai, int lamaMain) {
        super(nama, jamMulai, lamaMain, "Member");
        this.idMember = idMember;
        this.hariTetap = hariTetap;
        this.sisaSesi = 4; // Default 4 sesi per bulan
    }

    public String getIdMember() { return idMember; }
    public int getSisaSesi() { return sisaSesi; }

    public void gunakanSesi() {
        if (sisaSesi > 0) sisaSesi--;
    }

    @Override
    public double hitungBiaya() {
        return 300000; // Harga flat bulanan
    }

    @Override
    public String getStatusTransaksi() {
        return "MEMBER AKTIF";
    }
}

// ============================================================================
// 4. CLASS LAPANGAN (ENCAPSULATION & OBJECT ASSOCIATION)
// ============================================================================
class Lapangan {
    private int nomorLapangan;
    private ArrayList<Pelanggan> jadwalBooking;

    public Lapangan(int nomorLapangan) {
        this.nomorLapangan = nomorLapangan;
        this.jadwalBooking = new ArrayList<>();
    }

    public int getNomor() { return nomorLapangan; }
    
    public ArrayList<Pelanggan> getJadwal() { return jadwalBooking; }

    // Mengecek apakah jam yang direquest bentrok dengan jadwal yang sudah ada
    public boolean isTersedia(int jamRequest, int lamaRequest) {
        int selesaiRequest = jamRequest + lamaRequest;
        for (Pelanggan p : jadwalBooking) {
            if ((jamRequest >= p.getJamMulai() && jamRequest < p.getJamSelesai()) ||
                (selesaiRequest > p.getJamMulai() && selesaiRequest <= p.getJamSelesai()) ||
                (jamRequest <= p.getJamMulai() && selesaiRequest >= p.getJamSelesai())) {
                return false; // Bentrok
            }
        }
        return true;
    }

    public void tambahJadwal(Pelanggan p) {
        jadwalBooking.add(p);
    }
}

// ============================================================================
// 5. CLASS BARANG TOKO
// ============================================================================
class Barang {
    private String nama;
    private double harga;
    private int stok;

    public Barang(String nama, double harga, int stok) {
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
    }

    public String getNama() { return nama; }
    public double getHarga() { return harga; }
    public int getStok() { return stok; }

    public void kurangiStok(int jumlah) {
        if (stok >= jumlah) stok -= jumlah;
    }
}

// ============================================================================
// 6. MAIN SYSTEM (CLI EXECUTION)
// ============================================================================
public class Main {
    static Scanner scanner = new Scanner(System.in);
    static ArrayList<Lapangan> daftarLapangan = new ArrayList<>();
    static ArrayList<Member> databaseMember = new ArrayList<>();
    static ArrayList<Barang> daftarBarang = new ArrayList<>();
    
    // Konfigurasi Jam Operasional
    static final int JAM_BUKA = 7;
    static final int JAM_TUTUP = 22;

    public static void main(String[] args) {
        inisialisasiData();
        boolean isRunning = true;

        while (isRunning) {
            clearScreen();
            tampilkanHeader();
            
            System.out.print("Pilih menu (1-5): ");
            int pilihan = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (pilihan) {
                case 1:
                    menuCekLapangan();
                    break;
                case 2:
                    menuTransaksiBiasa();
                    break;
                case 3:
                    menuMember();
                    break;
                case 4:
                    menuToko();
                    break;
                case 5:
                    System.out.println("\n[SISTEM] Menyimpan riwayat transaksi harian...");
                    System.out.println("[SISTEM] Memutuskan koneksi dengan memori sementara...\n");
                    System.out.println("Terima kasih telah menggunakan Sistem Manajemen GOR SILMA.");
                    System.out.println("Sampai jumpa kembali!\n");
                    System.out.println("Exiting program...");
                    isRunning = false;
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }

            if (isRunning) pause();
        }
    }

    // --- METHOD PENDUKUNG UI ---
    static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    static void pause() {
        System.out.println("\nTekan [ENTER] untuk kembali ke menu utama...");
        scanner.nextLine();
    }

    static void tampilkanHeader() {
        System.out.println("=====================================================");
        System.out.println("      SISTEM MANAJEMEN GOR SILMA BADMINTON");
        System.out.println("          Lokasi: Bekasi, West Java");
        System.out.println("=====================================================");
        System.out.println("1. Cek Ketersediaan Lapangan");
        System.out.println("2. Transaksi Sewa / Booking (Pelanggan Biasa)");
        System.out.println("3. Pendaftaran / Penggunaan Member");
        System.out.println("4. Kasir Toko Perlengkapan");
        System.out.println("5. Keluar");
        System.out.println("=====================================================");
    }

    static void inisialisasiData() {
        clearScreen();
        System.out.println("=====================================================");
        System.out.println("      SISTEM MANAJEMEN GOR SILMA BADMINTON");
        System.out.println("          Lokasi: Bekasi, West Java");
        System.out.println("=====================================================");
        System.out.println("--- INISIALISASI SISTEM ---");
        for (int i = 1; i <= 8; i++) {
            daftarLapangan.add(new Lapangan(i));
        }
        System.out.println("[INFO] 8 Lapangan Siap Digunakan.");

        daftarBarang.add(new Barang("Shuttlecock", 10000, 50));
        daftarBarang.add(new Barang("Air Mineral", 5000, 100));
        daftarBarang.add(new Barang("Sewa Sepatu", 20000, 10));
        System.out.println("[INFO] Stok Barang Toko Berhasil Dimuat.\n");
    }

    // --- LOGIKA MENU 1 ---
    static void menuCekLapangan() {
        System.out.println("\n[STATUS LAPANGAN SAAT INI]");
        for (Lapangan lap : daftarLapangan) {
            System.out.print("- Lapangan " + lap.getNomor() + ": ");
            if (lap.getJadwal().isEmpty()) {
                System.out.println("[TERSEDIA]");
            } else {
                for (int i = 0; i < lap.getJadwal().size(); i++) {
                    Pelanggan p = lap.getJadwal().get(i);
                    String stat = p instanceof PelangganBiasa ? ((PelangganBiasa)p).getStatusTransaksi() : "DIPAKAI";
                    if(i > 0) System.out.print("               "); // Indentasi jika lebih dari 1 penyewa
                    System.out.printf("[%s] - %s (%02d.00 - %02d.00) | %s\n", 
                        stat, p.getNama(), p.getJamMulai(), p.getJamSelesai(), p.getJenisPelanggan());
                }
            }
        }
    }

    // --- LOGIKA MENU 2 ---
    static void menuTransaksiBiasa() {
        System.out.println("\n--- TRANSAKSI PELANGGAN BIASA ---");
        System.out.print("Nama Penanggung Jawab : ");
        String nama = scanner.nextLine();
        System.out.print("Lama Sewa (Jam)       : ");
        int lama = scanner.nextInt();
        System.out.print("Jenis (1. Booking / 2. Datang Langsung): ");
        int jenis = scanner.nextInt();
        boolean isBooking = (jenis == 1);

        System.out.println("\n[INFO] GOR Buka: 07.00 - 22.00 WIB");
        System.out.print("Rencana Main Jam (Format 24 Jam, cth: 19): ");
        int jam = scanner.nextInt();

        // Validasi Jam Operasional
        if (jam < JAM_BUKA || (jam + lama) > JAM_TUTUP) {
            System.out.println("\nTRANSAKSI DITOLAK!");
            System.out.printf("Sewa %d jam dari pukul %02d.00 akan selesai pukul %02d.00.\n", lama, jam, (jam + lama));
            System.out.println("GOR sudah tutup pukul 22.00 WIB. Silakan atur ulang waktu main.");
            return;
        }

        PelangganBiasa pBiasa = new PelangganBiasa(nama, jam, lama, isBooking);
        
        System.out.println("\n[PROSES POLIMORFISME & ENKAPSULASI]");
        System.out.printf("Waktu Main  : %02d.00 - %02d.00 WIB (%d Jam)\n", pBiasa.getJamMulai(), pBiasa.getJamSelesai(), lama);
        System.out.printf("Total Biaya : Rp %,.0f (30rb/jam)\n", pBiasa.hitungBiaya());
        
        if (isBooking) {
            System.out.println("Status      : BOOKING (Wajib DP 50%)");
            System.out.printf("Tagihan DP  : Rp %,.0f\n", pBiasa.hitungDP());
        } else {
            System.out.println("Status      : DATANG LANGSUNG (Lunas)");
        }

        boolean suksesDialokasikan = false;
        while (!suksesDialokasikan) {
            System.out.print("\nPilih Nomor Lapangan (1-8): ");
            int noLap = scanner.nextInt();
            
            if (noLap >= 1 && noLap <= 8) {
                Lapangan lapDipilih = daftarLapangan.get(noLap - 1);
                
                if (lapDipilih.isTersedia(jam, lama)) {
                    lapDipilih.tambahJadwal(pBiasa);
                    if (isBooking) {
                        System.out.printf("[INFO] Pembayaran DP Rp %,.0f diterima.\n", pBiasa.hitungDP());
                        System.out.printf("[INFO] Lapangan %d Berhasil di-booking atas nama %s.\n", noLap, nama);
                    } else {
                        System.out.printf("[INFO] Pembayaran Lunas Rp %,.0f diterima.\n", pBiasa.hitungBiaya());
                        System.out.printf("[INFO] Lapangan %d Berhasil disewa atas nama %s.\n", noLap, nama);
                    }
                    suksesDialokasikan = true;
                } else {
                    System.out.printf("\nMaaf, Lapangan %d sudah DIBOOKING pada jam tersebut.\n", noLap);
                    System.out.println("Silakan pilih lapangan lain!");
                }
            } else {
                System.out.println("Nomor lapangan tidak valid.");
            }
        }
    }

    // --- LOGIKA MENU 3 ---
    static void menuMember() {
        System.out.println("\n--- MENU MEMBER GOR SILMA ---");
        System.out.println("1. Daftar Member Baru (Rp 300.000/bulan)");
        System.out.println("2. Gunakan Sesi Main (Check-in)");
        System.out.print("Pilih: ");
        int pil = scanner.nextInt();
        scanner.nextLine();

        if (pil == 1) {
            System.out.println("\n--- PENDAFTARAN MEMBER ---");
            System.out.print("Nama Member     : ");
            String nama = scanner.nextLine();
            System.out.print("Hari Main Tetap : ");
            String hari = scanner.nextLine();
            System.out.print("Jam Main Tetap (Mulai, cth: 15)  : ");
            int jam = scanner.nextInt();
            System.out.print("Lama Main (Jam) : ");
            int lama = scanner.nextInt();

            String idBaru = "MEM-00" + (databaseMember.size() + 1);
            Member memberBaru = new Member(nama, idBaru, hari, jam, lama);
            databaseMember.add(memberBaru);

            System.out.println("\n[INFO] Member Berhasil Terdaftar!");
            System.out.println("ID Pelanggan : " + memberBaru.getIdMember());
            System.out.println("Sisa Sesi    : " + memberBaru.getSisaSesi() + " Sesi (Berlaku 1 bulan)");
            System.out.printf("Biaya Flat   : Rp %,.0f (Lunas)\n", memberBaru.hitungBiaya());

        } else if (pil == 2) {
            System.out.println("\n--- CHECK-IN MEMBER ---");
            System.out.print("Masukkan ID Member: ");
            String searchId = scanner.nextLine();
            
            Member m = null;
            for (Member mem : databaseMember) {
                if (mem.getIdMember().equalsIgnoreCase(searchId)) {
                    m = mem; break;
                }
            }

            if (m != null) {
                System.out.println("Nama ditemukan: " + m.getNama());
                System.out.println("Sisa Sesi Anda: " + m.getSisaSesi() + " Sesi");
                
                if (m.getSisaSesi() > 0) {
                    System.out.print("\nPilih Lapangan (1-8): ");
                    int noLap = scanner.nextInt();
                    System.out.print("Rencana Main Jam (Format 24 Jam, cth: 19): ");
                    int jam = scanner.nextInt();

                    Lapangan lapDipilih = daftarLapangan.get(noLap - 1);
                    if (lapDipilih.isTersedia(jam, m.lamaMain)) {
                        System.out.println("\nMengurangi jatah sesi member...");
                        m.gunakanSesi();
                        
                        // Menambahkan Member ke jadwal lapangan (Polymorphism upcasting)
                        lapDipilih.tambahJadwal(new Member(m.getNama(), m.getIdMember(), "", jam, m.lamaMain));
                        
                        System.out.printf("[INFO] Lapangan %d Berhasil diakses menggunakan Sesi Member.\n", noLap);
                        System.out.println("[INFO] Sisa sesi main Anda bulan ini: " + m.getSisaSesi() + " Sesi.");
                    } else {
                        System.out.println("Lapangan penuh di jam tersebut.");
                    }
                } else {
                    System.out.println("Sesi Anda sudah habis bulan ini.");
                }
            } else {
                System.out.println("ID Member tidak ditemukan.");
            }
        }
    }

    // --- LOGIKA MENU 4 ---
    static void menuToko() {
        System.out.println("\n--- KASIR TOKO BADMINTON ---");
        System.out.println("Siapa yang melakukan pembelian barang?");
        System.out.println("[Daftar Pelanggan Aktif Saat Ini]");
        
        ArrayList<String> aktifList = new ArrayList<>();
        for (Lapangan lap : daftarLapangan) {
            for (Pelanggan p : lap.getJadwal()) {
                aktifList.add(p.getNama() + " (Lapangan " + lap.getNomor() + ")");
            }
        }

        for (int i = 0; i < aktifList.size(); i++) {
            System.out.println((i + 1) + ". " + aktifList.get(i));
        }
        int indexUmum = aktifList.size() + 1;
        System.out.println(indexUmum + ". Pembeli Umum (Bukan Penyewa)");
        
        System.out.print("Pilih (1-" + indexUmum + "): ");
        int pilPembeli = scanner.nextInt();
        
        String namaPembeli = (pilPembeli == indexUmum) ? "Pembeli Umum" : aktifList.get(pilPembeli - 1).split(" \\(")[0];
        
        System.out.println("\nPembeli Terpilih: " + namaPembeli);
        System.out.println("\nDaftar Barang Tersedia:");
        for (int i = 0; i < daftarBarang.size(); i++) {
            Barang b = daftarBarang.get(i);
            System.out.printf("%d. %s (Rp %,.0f/pcs) - Stok: %d\n", (i+1), b.getNama(), b.getHarga(), b.getStok());
        }

        System.out.print("\nPilih Barang (1-" + daftarBarang.size() + "): ");
        int pilBarang = scanner.nextInt();
        System.out.print("Jumlah Beli : ");
        int qty = scanner.nextInt();

        Barang brg = daftarBarang.get(pilBarang - 1);
        
        if (brg.getStok() >= qty) {
            double total = brg.getHarga() * qty;
            System.out.println("\n[PROSES TRANSAKSI TOKO]");
            System.out.printf("Total Belanja : Rp %,.0f (%d x Rp %,.0f)\n", total, qty, brg.getHarga());
            brg.kurangiStok(qty);
            
            if(namaPembeli.equals("Pembeli Umum")) {
                System.out.println("[INFO] Pembayaran Lunas dari Pembeli Umum.");
            } else {
                System.out.println("[INFO] Pembayaran Lunas. Transaksi dicatat atas nama: " + namaPembeli + ".");
            }
            System.out.printf("[INFO] Stok %s tersisa: %d.\n", brg.getNama(), brg.getStok());
        } else {
            System.out.println("Maaf, stok tidak mencukupi.");
        }
    }
}
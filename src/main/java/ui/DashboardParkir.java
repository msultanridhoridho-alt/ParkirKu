
package ui;

import dao.*;
import model.*;
import service.ParkirService;
import service.SimulasiService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class DashboardParkir extends JFrame {

    // WARNA TEMA

    private static final Color BG = Color.decode("#0B1120");
    private static final Color SIDEBAR = Color.decode("#111827");
    private static final Color CARD = Color.decode("#151E30");
    private static final Color BLUE = Color.decode("#2563EB");
    private static final Color GREEN = Color.decode("#34D399");
    private static final Color ORANGE = Color.decode("#FBBF24");
    private static final Color MUTED = Color.decode("#94A3B8");
    private static final Color TEXT = Color.decode("#E2E8F0");

    // SERVICE DAN DAO

    private final ParkirService service =
            new ParkirService();

    private final SimulasiService simulasiService =
            new SimulasiService();

    private final ResetParkirDao resetDao =
            new ResetParkirDao();

    private final KendaraanDao kendaraanDao =
            new KendaraanDaoImpl();

    private final SlotParkirDao slotDao =
            new SlotParkirDaoImpl();

    private final TransaksiParkirDao transaksiDao =
            new TransaksiParkirDaoImpl();

    // KOMPONEN DASHBOARD

    private final JLabel kapasitas = new JLabel("-");
    private final JLabel tersedia = new JLabel("-");
    private final JLabel terisi = new JLabel("-");
    private final JLabel pendapatan = new JLabel("-");

    private final JLabel status =
            new JLabel("Menghubungkan database...");

    private final JLabel infoGate =
            new JLabel("Siap menerima kendaraan.");

    private final JTextField inputPlat =
            new JTextField();

    private final JComboBox<String> inputJenis =
            new JComboBox<>(new String[]{"Motor", "Mobil"});

    private final JButton btnMasuk =
            tombol("Kendaraan Masuk", Color.decode("#059669"));

    private final JButton btnKeluar =
            tombol("Kendaraan Keluar", Color.decode("#DC2626"));

    private final JButton btnRefresh =
            tombol("Refresh Data", BLUE);

    private final JButton btnRiwayatRefresh =
            tombol("Perbarui Riwayat", BLUE);

    // PANEL HALAMAN

    private final ParkingMapPanel parkingMap =
            new ParkingMapPanel();

    private final KendaraanPanel kendaraanPanel =
            new KendaraanPanel();

    private final JenisKendaraanPanel jenisKendaraanPanel =
            new JenisKendaraanPanel();

    private final SlotParkirPanel slotParkirPanel =
            new SlotParkirPanel();

    private final TarifParkirPanel tarifParkirPanel =
            new TarifParkirPanel();

    private final LaporanParkirPanel laporanParkirPanel =
            new LaporanParkirPanel();

    private final CardLayout cardLayout =
            new CardLayout();

    private final JPanel halaman =
            new JPanel(cardLayout);

    // KOMPONEN SIMULASI

    private final JButton btnStartSimulasi =
            tombol("Start Simulation", Color.decode("#059669"));

    private final JButton btnStopSimulasi =
            tombol("Stop Simulation", Color.decode("#DC2626"));

    private final JButton btnRestartSimulasi =
            tombol("Restart Simulation", BLUE);

    private final JButton btnResetData =
            tombol("Reset Data", Color.decode("#B45309"));

    private final JComboBox<String> kecepatanSimulasi =
            new JComboBox<>(new String[]{
                    "Lambat", "Normal", "Cepat"
            });

    private final JLabel statusSimulasi =
            new JLabel("Simulation Stopped");

    private final JTextArea logSimulasi =
            new JTextArea(3, 30);

    private final ArrayDeque<String> riwayatSimulasi =
            new ArrayDeque<>();

    private final Timer timerSimulasi =
            new Timer(4500, e -> langkahSimulasi());

    // TABEL RIWAYAT

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "Nomor Plat", "Jenis", "Slot",
                            "Waktu Masuk", "Waktu Keluar",
                            "Biaya", "Status"
                    }, 0) {

                @Override
                public boolean isCellEditable(
                        int row, int column) {
                    return false;
                }
            };

    private final JTable tabel = new JTable(tableModel);

    private final ZoneId zona =
            ZoneId.of("Asia/Jakarta");

    private final DateTimeFormatter formatWaktu =
            DateTimeFormatter.ofPattern(
                    "dd/MM/yyyy HH:mm:ss");

    private final NumberFormat rupiah =
            NumberFormat.getNumberInstance(
                    Locale.forLanguageTag("id-ID"));

    private boolean sibuk;

    // CONSTRUCTOR

    public DashboardParkir() {

        setTitle("ParkirKu - Smart Parking Management");
        setSize(1250, 850);
        setMinimumSize(new Dimension(950, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        getContentPane().setBackground(BG);

        setLayout(new BorderLayout());

        add(buatSidebar(), BorderLayout.WEST);

        halaman.add(buatDashboard(), "dashboard");
        halaman.add(kendaraanPanel, "kendaraan");
        halaman.add(jenisKendaraanPanel, "jenis");
        halaman.add(slotParkirPanel, "slot");
        halaman.add(tarifParkirPanel, "tarif");
        halaman.add(buatRiwayat(), "riwayat");
        halaman.add(laporanParkirPanel, "laporan");

        add(halaman, BorderLayout.CENTER);

        btnMasuk.addActionListener(e -> kendaraanMasuk());
        btnKeluar.addActionListener(e -> kendaraanKeluar());
        btnRefresh.addActionListener(e -> refreshData());
        btnRiwayatRefresh.addActionListener(e -> refreshData());

        timerSimulasi.setCoalesce(true);

        refreshData();
    }

    // SIDEBAR

    private JPanel buatSidebar() {

        JPanel panel = new JPanel();

        panel.setBackground(SIDEBAR);
        panel.setPreferredSize(new Dimension(220, 0));

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setBorder(
                new EmptyBorder(24, 15, 20, 15));

        panel.add(label("PARKIRKU", 27, Color.WHITE));

        panel.add(label(
                "SMART PARKING SYSTEM", 10, MUTED));

        panel.add(Box.createVerticalStrut(30));

        JButton dashboard = tombol("Dashboard", BLUE);
        JButton kendaraan = tombol("Data Kendaraan", CARD);
        JButton jenis = tombol("Jenis Kendaraan", CARD);
        JButton slot = tombol("Slot Parkir", CARD);
        JButton tarif = tombol("Tarif Parkir", CARD);
        JButton riwayat = tombol("Riwayat Transaksi", CARD);
        JButton laporan = tombol("Laporan Parkir", CARD);

        JButton[] menu = {
                dashboard, kendaraan, jenis,
                slot, tarif, riwayat, laporan
        };

        String[] namaHalaman = {
                "dashboard", "kendaraan", "jenis",
                "slot", "tarif", "riwayat", "laporan"
        };

        for (int i = 0; i < menu.length; i++) {

            JButton btn = menu[i];

            String tujuan = namaHalaman[i];

            btn.setAlignmentX(Component.LEFT_ALIGNMENT);

            btn.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 42));

            btn.addActionListener(e -> {

                if (sibuk
                        || kendaraanPanel.isSibuk()
                        || jenisKendaraanPanel.isSibuk()
                        || slotParkirPanel.isSibuk()
                        || tarifParkirPanel.isSibuk()
                        || laporanParkirPanel.isSibuk()) {

                    return;
                }

                if (timerSimulasi.isRunning()
                        && !"dashboard".equals(tujuan)) {

                    hentikanSimulasi();
                }

                cardLayout.show(halaman, tujuan);

                for (JButton b : menu) {
                    b.setBackground(b == btn ? BLUE : CARD);
                }

                switch (tujuan) {

                    case "kendaraan" ->
                            kendaraanPanel.muatData();

                    case "jenis" ->
                            jenisKendaraanPanel.muatData();

                    case "slot" ->
                            slotParkirPanel.muatData();

                    case "tarif" ->
                            tarifParkirPanel.muatData();

                    case "laporan" ->
                            laporanParkirPanel.muatData();

                    default ->
                            refreshData();
                }
            });
        }

        panel.add(label("OPERASIONAL", 11, MUTED));
        panel.add(Box.createVerticalStrut(10));
        panel.add(dashboard);

        panel.add(Box.createVerticalStrut(22));

        panel.add(label("MASTER DATA", 11, MUTED));
        panel.add(Box.createVerticalStrut(10));

        panel.add(kendaraan);
        panel.add(Box.createVerticalStrut(8));
        panel.add(jenis);
        panel.add(Box.createVerticalStrut(8));
        panel.add(slot);
        panel.add(Box.createVerticalStrut(8));
        panel.add(tarif);

        panel.add(Box.createVerticalStrut(22));

        panel.add(label("LAPORAN", 11, MUTED));
        panel.add(Box.createVerticalStrut(10));

        panel.add(riwayat);
        panel.add(Box.createVerticalStrut(8));
        panel.add(laporan);

        panel.add(Box.createVerticalGlue());

        status.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        status.setForeground(MUTED);

        panel.add(status);
        panel.add(Box.createVerticalStrut(10));

        panel.add(label("ParkirKu v1.7", 12, MUTED));

        return panel;
    }

    // HALAMAN DASHBOARD

    private JScrollPane buatDashboard() {

        JPanel panel = new JPanel();

        panel.setBackground(BG);

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setBorder(
                new EmptyBorder(18, 22, 18, 22));

        panel.add(label(
                "Parking Overview", 28, Color.WHITE));

        panel.add(label(
                "Monitoring aktivitas parkir kendaraan",
                12, MUTED));

        panel.add(Box.createVerticalStrut(14));

        // STATISTIK

        JPanel statistik = new JPanel(
                new GridLayout(1, 4, 10, 0));

        statistik.setOpaque(false);

        statistik.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        statistik.setPreferredSize(
                new Dimension(740, 83));

        statistik.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 95));

        statistik.add(buatStatistik(
                "Total Kapasitas", kapasitas,
                Color.decode("#60A5FA")));

        statistik.add(buatStatistik(
                "Slot Tersedia", tersedia, GREEN));

        statistik.add(buatStatistik(
                "Slot Terisi", terisi, ORANGE));

        statistik.add(buatStatistik(
                "Pendapatan Hari Ini", pendapatan,
                Color.decode("#A78BFA")));

        panel.add(statistik);
        panel.add(Box.createVerticalStrut(14));

        // DENAH PARKIR

        JPanel denah = kartu();

        denah.setLayout(new BorderLayout(0, 8));

        denah.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        denah.add(label(
                        "Live Parking Map", 19, Color.WHITE),
                BorderLayout.NORTH);

        denah.add(parkingMap, BorderLayout.CENTER);

        denah.add(label(
                "Hijau: Kosong   |   Oranye: Motor   |   Biru: Mobil",
                11, MUTED), BorderLayout.SOUTH);

        denah.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 395));

        panel.add(denah);
        panel.add(Box.createVerticalStrut(14));

        // GATE CONTROL

        JPanel gate = kartu();

        gate.setLayout(new BorderLayout(8, 9));

        gate.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        gate.add(label(
                        "Gate Control", 19, Color.WHITE),
                BorderLayout.NORTH);

        JPanel form = new JPanel(
                new GridLayout(1, 2, 10, 0));

        form.setOpaque(false);

        inputPlat.putClientProperty(
                "JTextField.placeholderText",
                "Contoh: B 1234 ABC");

        inputPlat.setPreferredSize(
                new Dimension(220, 34));

        form.add(inputPlat);
        form.add(inputJenis);

        gate.add(form, BorderLayout.CENTER);

        JPanel aksi = new JPanel(
                new GridLayout(1, 3, 8, 0));

        aksi.setOpaque(false);

        aksi.add(btnMasuk);
        aksi.add(btnKeluar);
        aksi.add(btnRefresh);

        JPanel footer = new JPanel(
                new BorderLayout(0, 8));

        footer.setOpaque(false);

        footer.add(aksi, BorderLayout.NORTH);

        infoGate.setForeground(MUTED);

        infoGate.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        footer.add(infoGate, BorderLayout.SOUTH);

        gate.add(footer, BorderLayout.SOUTH);

        gate.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 170));

        panel.add(gate);
        panel.add(Box.createVerticalStrut(14));

        // SIMULATION CONTROL

        panel.add(buatKontrolSimulasi());

        panel.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(panel);

        scroll.setBorder(null);

        scroll.getVerticalScrollBar()
                .setUnitIncrement(16);

        scroll.getViewport().setBackground(BG);

        return scroll;
    }

    // KONTROL SIMULASI

    private JPanel buatKontrolSimulasi() {

        JPanel panel = kartu();

        panel.setLayout(new BorderLayout(10, 10));

        panel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JPanel header = new JPanel(new BorderLayout());

        header.setOpaque(false);

        header.add(label(
                        "Simulation Control", 19, Color.WHITE),
                BorderLayout.WEST);

        statusSimulasi.setForeground(MUTED);

        header.add(statusSimulasi, BorderLayout.EAST);

        panel.add(header, BorderLayout.NORTH);

        JPanel kontrol = new JPanel(
                new GridLayout(2, 1, 8, 8));

        kontrol.setOpaque(false);

        kecepatanSimulasi.setSelectedItem("Normal");

        kontrol.add(kecepatanSimulasi);

        JPanel tombolSimulasi = new JPanel(
                new GridLayout(1, 4, 8, 0));

        tombolSimulasi.setOpaque(false);

        tombolSimulasi.add(btnStartSimulasi);
        tombolSimulasi.add(btnStopSimulasi);
        tombolSimulasi.add(btnRestartSimulasi);
        tombolSimulasi.add(btnResetData);

        kontrol.add(tombolSimulasi);

        panel.add(kontrol, BorderLayout.CENTER);

        logSimulasi.setEditable(false);
        logSimulasi.setBackground(BG);
        logSimulasi.setForeground(GREEN);

        logSimulasi.setFont(
                new Font("Monospaced", Font.PLAIN, 12));

        logSimulasi.setBorder(
                new EmptyBorder(8, 8, 8, 8));

        logSimulasi.setText(
                "Simulasi belum dijalankan.");

        JScrollPane scrollLog =
                new JScrollPane(logSimulasi);

        scrollLog.setBorder(null);

        panel.add(scrollLog, BorderLayout.SOUTH);

        btnStopSimulasi.setEnabled(false);

        btnStartSimulasi.addActionListener(
                e -> mulaiSimulasi());

        btnStopSimulasi.addActionListener(
                e -> hentikanSimulasi());

        btnRestartSimulasi.addActionListener(
                e -> restartSimulasi());

        btnResetData.addActionListener(
                e -> resetSemuaData());

        kecepatanSimulasi.addActionListener(
                e -> aturKecepatan());

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 260));

        return panel;
    }

    // HALAMAN RIWAYAT

    private JPanel buatRiwayat() {

        JPanel panel = new JPanel(
                new BorderLayout(15, 18));

        panel.setBackground(BG);

        panel.setBorder(
                new EmptyBorder(22, 22, 22, 22));

        panel.add(label(
                        "Riwayat Transaksi Parkir",
                        28, Color.WHITE),
                BorderLayout.NORTH);

        tabel.setRowHeight(36);
        tabel.setFillsViewportHeight(true);
        tabel.setAutoCreateRowSorter(true);

        tabel.setBackground(CARD);
        tabel.setForeground(TEXT);

        tabel.setGridColor(
                Color.decode("#263449"));

        tabel.setSelectionBackground(BLUE);

        tabel.getTableHeader().setBackground(
                Color.decode("#263449"));

        tabel.getTableHeader().setForeground(TEXT);

        tabel.getTableHeader()
                .setReorderingAllowed(false);

        tabel.getTableHeader().setPreferredSize(
                new Dimension(0, 40));

        JScrollPane scroll = new JScrollPane(tabel);

        scroll.getViewport().setBackground(CARD);

        panel.add(scroll, BorderLayout.CENTER);

        panel.add(btnRiwayatRefresh, BorderLayout.SOUTH);

        return panel;
    }

    // KARTU STATISTIK

    private JPanel buatStatistik(
            String judul, JLabel nilai, Color warna) {

        JPanel panel = kartu();

        panel.setLayout(new BorderLayout(0, 5));

        panel.add(label(judul, 12, MUTED),
                BorderLayout.NORTH);

        nilai.setFont(
                new Font("SansSerif", Font.BOLD, 25));

        nilai.setForeground(warna);

        panel.add(nilai, BorderLayout.CENTER);

        return panel;
    }

    // DATA DASHBOARD

    private record DataDashboard(
            List<SlotParkir> slots,
            List<TransaksiParkir> transaksi,
            Map<Integer, Kendaraan> kendaraan
    ) {}

    private DataDashboard ambilData()
            throws Exception {

        List<SlotParkir> slots =
                slotDao.findAll();

        List<TransaksiParkir> transaksi =
                transaksiDao.findAll();

        Map<Integer, Kendaraan> daftar =
                new HashMap<>();

        for (Kendaraan k : kendaraanDao.findAll()) {
            daftar.put(k.getIdKendaraan(), k);
        }

        return new DataDashboard(
                slots, transaksi, daftar);
    }

    // REFRESH DATA

    private void refreshData() {
        refreshData(() -> {});
    }

    private void refreshData(Runnable setelahRefresh) {

        jalankan(this::ambilData, data -> {

            tampilkanData(data);

            setelahRefresh.run();

        }, e -> {

            status.setText("Refresh gagal");

            status.setForeground(ORANGE);

            if (timerSimulasi.isRunning()) {
                hentikanSimulasi();
            }

            tampilkanError(e);
        });
    }

    private void tampilkanData(DataDashboard data) {

        Map<Integer, String> namaSlot =
                new HashMap<>();

        for (SlotParkir s : data.slots()) {

            namaSlot.put(
                    s.getIdSlot(), s.getNomorSlot());
        }

        long aktif = data.transaksi().stream()
                .filter(TransaksiParkir::isAktif)
                .count();

        BigDecimal total = BigDecimal.ZERO;

        LocalDate hariIni = LocalDate.now(zona);

        for (TransaksiParkir t : data.transaksi()) {

            if (!t.isAktif()
                    && t.getTotalBiaya() != null
                    && t.getWaktuKeluar()
                    .atZoneSameInstant(zona)
                    .toLocalDate()
                    .equals(hariIni)) {

                total = total.add(t.getTotalBiaya());
            }
        }

        kapasitas.setText(
                String.valueOf(data.slots().size()));

        terisi.setText(String.valueOf(aktif));

        tersedia.setText(String.valueOf(
                data.slots().size() - aktif));

        pendapatan.setText(
                "Rp" + rupiah.format(total));

        parkingMap.setData(
                data.slots(),
                data.transaksi(),
                data.kendaraan());

        tableModel.setRowCount(0);

        for (TransaksiParkir t : data.transaksi()) {

            Kendaraan k = data.kendaraan()
                    .get(t.getIdKendaraan());

            tableModel.addRow(new Object[]{

                    k == null ? "-" : k.getNomorPlat(),

                    k == null ? "-" : k.getNamaJenis(),

                    namaSlot.getOrDefault(
                            t.getIdSlot(), "-"),

                    t.getWaktuMasuk()
                            .atZoneSameInstant(zona)
                            .format(formatWaktu),

                    t.isAktif() ? "-" :
                            t.getWaktuKeluar()
                                    .atZoneSameInstant(zona)
                                    .format(formatWaktu),

                    t.getTotalBiaya() == null ? "-" :
                            "Rp" + rupiah.format(
                                    t.getTotalBiaya()),

                    t.isAktif() ? "Terparkir" : "Selesai"
            });
        }

        status.setText("Database online");

        status.setForeground(GREEN);
    }

    // KENDARAAN MASUK

    private void kendaraanMasuk() {

        String plat = inputPlat.getText();

        String jenis =
                (String) inputJenis.getSelectedItem();

        String platNormal = plat.toUpperCase(Locale.ROOT)
                .replaceAll("\\s+", "");

        if (platNormal.matches("SIM[0-9A-F]{10}")) {

            tampilkanError(
                    new IllegalArgumentException(
                            "Format plat khusus simulasi!"));

            return;
        }

        jalankan(

                () -> service.kendaraanMasuk(plat, jenis),

                hasil -> {

                    inputPlat.setText("");

                    infoGate.setForeground(GREEN);

                    infoGate.setText(
                            "Masuk berhasil: "
                                    + hasil.nomorPlat()
                                    + " | Slot "
                                    + hasil.nomorSlot());

                    refreshData();
                },

                this::tampilkanError
        );
    }

    // KENDARAAN KELUAR

    private void kendaraanKeluar() {

        String plat = inputPlat.getText();

        jalankan(

                () -> service.kendaraanKeluar(plat),

                hasil -> {

                    inputPlat.setText("");

                    infoGate.setForeground(GREEN);

                    infoGate.setText(
                            "Keluar: " + hasil.nomorPlat()
                                    + " | "
                                    + hasil.durasiMenit()
                                    + " menit"
                                    + " | Tagihan "
                                    + hasil.jamTagihan()
                                    + " jam"
                                    + " | Rp"
                                    + rupiah.format(
                                    hasil.totalBiaya()));

                    refreshData();
                },

                this::tampilkanError
        );
    }

    // START SIMULATION

    private void mulaiSimulasi() {

        if (sibuk || timerSimulasi.isRunning()) return;

        aturKecepatan();

        timerSimulasi.start();

        statusSimulasi.setText("Simulation Running");

        statusSimulasi.setForeground(GREEN);

        setSibuk(false);

        tambahLogSimulasi("Simulasi dimulai.");

        langkahSimulasi();
    }

    // STOP SIMULATION

    private void hentikanSimulasi() {

        timerSimulasi.stop();

        statusSimulasi.setText("Simulation Stopped");

        statusSimulasi.setForeground(MUTED);

        setSibuk(sibuk);

        tambahLogSimulasi("Simulasi dihentikan.");
    }

    // RESTART SIMULATION

    private void restartSimulasi() {

        if (sibuk) return;

        boolean berjalan = timerSimulasi.isRunning();

        timerSimulasi.stop();

        int pilihan = JOptionPane.showConfirmDialog(

                this,

                "Data simulasi lama akan dihapus permanen.\n"
                        + "Data kendaraan manual tetap tersimpan.\n\n"
                        + "Mulai simulasi baru?",

                "Restart Simulation",

                JOptionPane.YES_NO_OPTION,

                JOptionPane.WARNING_MESSAGE
        );

        if (pilihan != JOptionPane.YES_OPTION) {

            if (berjalan) timerSimulasi.start();

            setSibuk(false);

            return;
        }

        hentikanSimulasi();

        jalankan(() -> {

            resetDao.resetSimulasi();

            return true;

        }, hasil -> {

            parkingMap.resetVisual();

            riwayatSimulasi.clear();

            logSimulasi.setText("");

            tambahLogSimulasi("Data simulasi berhasil direset.");

            infoGate.setForeground(GREEN);

            infoGate.setText("Simulasi berhasil direset.");

            refreshData(this::mulaiSimulasi);

        }, this::tampilkanError);
    }

    // RESET DATA

    private void resetSemuaData() {

        if (sibuk) return;

        boolean berjalan = timerSimulasi.isRunning();

        timerSimulasi.stop();

        int pilihan = JOptionPane.showConfirmDialog(

                this,

                "PERINGATAN!\n\n"
                        + "Seluruh data kendaraan dan transaksi\n"
                        + "akan dihapus secara permanen.\n\n"
                        + "Pendapatan kembali menjadi Rp0.\n"
                        + "Jenis, tarif dan slot tetap tersimpan.\n\n"
                        + "Apakah kamu yakin?",

                "Reset Seluruh Data",

                JOptionPane.YES_NO_OPTION,

                JOptionPane.WARNING_MESSAGE
        );

        if (pilihan != JOptionPane.YES_OPTION) {

            if (berjalan) timerSimulasi.start();

            setSibuk(false);

            return;
        }

        hentikanSimulasi();

        jalankan(() -> {

            resetDao.resetSemua();

            return true;

        }, hasil -> {

            parkingMap.resetVisual();

            riwayatSimulasi.clear();

            logSimulasi.setText("");

            inputPlat.setText("");

            tambahLogSimulasi(
                    "Seluruh data berhasil direset.");

            infoGate.setForeground(GREEN);

            infoGate.setText(
                    "Reset berhasil. Parkiran kosong.");

            refreshData();

        }, this::tampilkanError);
    }

    // KECEPATAN SIMULASI

    private void aturKecepatan() {

        String pilihan =
                (String) kecepatanSimulasi.getSelectedItem();

        int delay = switch (pilihan) {

            case "Lambat" -> 8000;
            case "Cepat" -> 3200;
            default -> 4500;
        };

        timerSimulasi.setDelay(delay);
        timerSimulasi.setInitialDelay(delay);

        if (timerSimulasi.isRunning()) {
            timerSimulasi.restart();
        }
    }

    // PROSES SIMULASI

    private void langkahSimulasi() {

        if (sibuk || !timerSimulasi.isRunning()) return;

        jalankan(

                simulasiService::jalankanSimulasi,

                hasil -> {

                    tambahLogSimulasi(hasil);

                    infoGate.setForeground(GREEN);

                    infoGate.setText(hasil);

                    refreshData();
                },

                e -> {

                    hentikanSimulasi();

                    tampilkanError(e);
                }
        );
    }

    // LOG SIMULASI

    private void tambahLogSimulasi(String pesan) {

        String waktu = LocalTime.now(zona)
                .format(DateTimeFormatter.ofPattern(
                        "HH:mm:ss"));

        riwayatSimulasi.addLast(
                "[" + waktu + "] " + pesan);

        while (riwayatSimulasi.size() > 3) {
            riwayatSimulasi.removeFirst();
        }

        logSimulasi.setText(
                String.join("\n", riwayatSimulasi));
    }

    // SWING WORKER

    private <T> void jalankan(
            Callable<T> tugas,
            Consumer<T> sukses,
            Consumer<Exception> gagal) {

        if (sibuk) return;

        setSibuk(true);

        new SwingWorker<T, Void>() {

            @Override
            protected T doInBackground()
                    throws Exception {

                return tugas.call();
            }

            @Override
            protected void done() {

                setSibuk(false);

                try {

                    sukses.accept(get());

                } catch (Exception e) {

                    Throwable sebab = e.getCause();

                    gagal.accept(
                            sebab instanceof Exception ex
                                    ? ex : e);
                }
            }

        }.execute();
    }

    // STATUS TOMBOL

    private void setSibuk(boolean value) {

        sibuk = value;

        btnMasuk.setEnabled(!value);
        btnKeluar.setEnabled(!value);
        btnRefresh.setEnabled(!value);
        btnRiwayatRefresh.setEnabled(!value);

        btnStartSimulasi.setEnabled(
                !value && !timerSimulasi.isRunning());

        btnStopSimulasi.setEnabled(
                timerSimulasi.isRunning());

        btnRestartSimulasi.setEnabled(!value);
        btnResetData.setEnabled(!value);
    }

    // PESAN ERROR

    private void tampilkanError(Exception e) {

        String pesan = e.getMessage() == null
                ? "Terjadi kesalahan."
                : e.getMessage();

        if (e instanceof java.sql.SQLException) {
            pesan = "Operasi database gagal. Periksa koneksi dan data.";
        }

        infoGate.setForeground(ORANGE);

        infoGate.setText("Gagal: " + pesan);

        JOptionPane.showMessageDialog(
                this,
                pesan,
                "ParkirKu - Peringatan",
                JOptionPane.ERROR_MESSAGE);
    }

    // KOMPONEN TAMPILAN

    private JPanel kartu() {

        JPanel panel = new JPanel();

        panel.setBackground(CARD);

        panel.setBorder(
                new EmptyBorder(12, 14, 12, 14));

        return panel;
    }

    private JLabel label(
            String teks, int ukuran, Color warna) {

        JLabel label = new JLabel(teks);

        label.setFont(
                new Font("SansSerif", Font.BOLD, ukuran));

        label.setForeground(warna);

        label.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        return label;
    }

    private JButton tombol(
            String teks, Color warna) {

        JButton tombol = new JButton(teks);

        tombol.setBackground(warna);

        tombol.setForeground(Color.WHITE);

        tombol.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        tombol.setPreferredSize(
                new Dimension(150, 35));

        tombol.setFocusPainted(false);

        tombol.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        return tombol;
    }
}

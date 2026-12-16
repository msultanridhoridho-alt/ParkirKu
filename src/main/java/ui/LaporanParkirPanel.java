
package ui;

import dao.LaporanParkirDao;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;

import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Arrays;
import java.util.regex.Pattern;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.io.BufferedWriter;

public class LaporanParkirPanel extends JPanel {

    // WARNA TEMA

    private static final Color BG = Color.decode("#0B1120");
    private static final Color CARD = Color.decode("#151E30");
    private static final Color TEXT = Color.decode("#E2E8F0");
    private static final Color MUTED = Color.decode("#94A3B8");
    private static final Color GREEN = Color.decode("#34D399");
    private static final Color BLUE = Color.decode("#60A5FA");
    private static final Color ORANGE = Color.decode("#FBBF24");

    // DAO

    private final LaporanParkirDao dao =
            new LaporanParkirDao();

    // KOMPONEN STATISTIK

    private final JLabel totalTransaksi = new JLabel("0");
    private final JLabel pendapatan = new JLabel("Rp0");
    private final JLabel totalMotor = new JLabel("0");
    private final JLabel totalMobil = new JLabel("0");

    private final JLabel informasi =
            new JLabel("Siap digunakan.");

    // PENCARIAN DAN FILTER

    private final JTextField inputCari =
            new JTextField();

    private final JComboBox<String> filterStatus =
            new JComboBox<>(new String[]{
                    "Semua Status",
                    "Terparkir",
                    "Selesai"
            });

    private final JButton btnRefresh =
            tombol("Refresh Laporan", "#2563EB");

    private final JButton btnExport =
            tombol("Export CSV", "#059669");

    // FORMAT DATA

    private final NumberFormat rupiah =
            NumberFormat.getNumberInstance(
                    Locale.forLanguageTag("id-ID"));

    private final ZoneId zona =
            ZoneId.of("Asia/Jakarta");

    private final DateTimeFormatter format =
            DateTimeFormatter.ofPattern(
                    "dd/MM/yyyy HH:mm:ss");

    private List<LaporanParkirDao.BarisLaporan> daftarData =
            List.of();

    // TABEL LAPORAN

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "ID",
                            "Nomor Plat",
                            "Jenis",
                            "Slot",
                            "Waktu Masuk",
                            "Waktu Keluar",
                            "Tarif/Jam",
                            "Total Biaya",
                            "Status"
                    }, 0) {

                @Override
                public boolean isCellEditable(
                        int row, int column) {
                    return false;
                }

                @Override
                public Class<?> getColumnClass(int column) {

                    if (column == 0)
                        return Integer.class;

                    if (column == 6 || column == 7)
                        return BigDecimal.class;

                    return String.class;
                }
            };

    private final JTable tabel =
            new JTable(tableModel);

    private final TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(tableModel);

    // GRAFIK

    private final GrafikPendapatan grafik =
            new GrafikPendapatan();

    private boolean sibuk;

    // CONSTRUCTOR

    public LaporanParkirPanel() {

        setBackground(BG);

        setLayout(new BorderLayout(12, 12));

        setBorder(new EmptyBorder(
                18, 22, 18, 22));

        JPanel atas = new JPanel();

        atas.setOpaque(false);

        atas.setLayout(new BoxLayout(
                atas, BoxLayout.Y_AXIS));

        atas.add(label(
                "Parking Analytics", 28, TEXT));

        atas.add(label(
                "Rekap transaksi dan pendapatan parkir",
                13, MUTED));

        atas.add(Box.createVerticalStrut(12));

        // STATISTIK

        JPanel statistik = new JPanel(
                new GridLayout(1, 4, 10, 0));

        statistik.setOpaque(false);

        statistik.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        statistik.add(kartu(
                "Total Transaksi",
                totalTransaksi,
                BLUE));

        statistik.add(kartu(
                "Pendapatan",
                pendapatan,
                GREEN));

        statistik.add(kartu(
                "Motor",
                totalMotor,
                ORANGE));

        statistik.add(kartu(
                "Mobil",
                totalMobil,
                Color.decode("#A78BFA")));

        atas.add(statistik);

        atas.add(Box.createVerticalStrut(12));

        // GRAFIK PENDAPATAN

        JPanel panelGrafik =
                new JPanel(new BorderLayout(0, 5));

        panelGrafik.setBackground(CARD);

        panelGrafik.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        panelGrafik.setBorder(
                new EmptyBorder(12, 14, 12, 14));

        panelGrafik.add(label(
                "Pendapatan 7 Hari Terakhir",
                17, TEXT), BorderLayout.NORTH);

        panelGrafik.add(
                grafik, BorderLayout.CENTER);

        atas.add(panelGrafik);

        atas.add(Box.createVerticalStrut(12));

        // PENCARIAN

        JPanel pencarian = new JPanel(
                new BorderLayout(10, 0));

        pencarian.setOpaque(false);

        pencarian.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        inputCari.putClientProperty(
                "JTextField.placeholderText",
                "Cari plat, jenis atau slot parkir...");

        inputCari.setPreferredSize(
                new Dimension(250, 36));

        pencarian.add(
                inputCari, BorderLayout.CENTER);

        pencarian.add(
                filterStatus, BorderLayout.EAST);

        atas.add(pencarian);

        add(atas, BorderLayout.NORTH);

        // TABEL

        tabel.setRowHeight(34);

        tabel.setBackground(CARD);

        tabel.setForeground(TEXT);

        tabel.setFillsViewportHeight(true);

        tabel.setRowSorter(sorter);

        tabel.setGridColor(
                Color.decode("#263449"));

        tabel.setSelectionBackground(
                Color.decode("#2563EB"));

        tabel.getTableHeader().setBackground(
                Color.decode("#263449"));

        tabel.getTableHeader().setForeground(TEXT);

        tabel.getTableHeader()
                .setReorderingAllowed(false);

        tabel.setAutoResizeMode(
                JTable.AUTO_RESIZE_OFF);

        int[] lebarKolom = {
                50, 130, 85, 60,
                165, 165, 100, 110, 100
        };

        for (int i = 0; i < lebarKolom.length; i++) {

            tabel.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(lebarKolom[i]);
        }

        // FORMAT NOMINAL RUPIAH

        tabel.setDefaultRenderer(
                BigDecimal.class,
                new DefaultTableCellRenderer() {

                    @Override
                    protected void setValue(Object value) {

                        setText(value == null
                                ? "-"
                                : "Rp" + rupiah.format(value));

                        setHorizontalAlignment(
                                SwingConstants.RIGHT);
                    }
                });

        JScrollPane scroll =
                new JScrollPane(tabel);

        scroll.getViewport().setBackground(CARD);

        add(scroll, BorderLayout.CENTER);

        // BAGIAN BAWAH

        JPanel bawah = new JPanel(
                new BorderLayout(10, 10));

        bawah.setOpaque(false);

        informasi.setForeground(MUTED);

        bawah.add(informasi, BorderLayout.NORTH);

        JPanel aksi = new JPanel(
                new GridLayout(1, 2, 10, 0));

        aksi.setOpaque(false);

        aksi.add(btnRefresh);
        aksi.add(btnExport);

        bawah.add(aksi, BorderLayout.SOUTH);

        add(bawah, BorderLayout.SOUTH);

        // AKSI TOMBOL

        btnRefresh.addActionListener(
                e -> muatData());

        btnExport.addActionListener(
                e -> exportCSV());

        filterStatus.addActionListener(
                e -> terapkanFilter());

        inputCari.getDocument().addDocumentListener(
                new DocumentListener() {

                    public void insertUpdate(DocumentEvent e) {
                        terapkanFilter();
                    }

                    public void removeUpdate(DocumentEvent e) {
                        terapkanFilter();
                    }

                    public void changedUpdate(DocumentEvent e) {
                        terapkanFilter();
                    }
                });

        setSibuk(false);
    }

    // MEMUAT DATA DARI POSTGRESQL

    public void muatData() {

        if (sibuk) return;

        setSibuk(true);

        informasi.setText("Memuat laporan...");

        new SwingWorker<
                List<LaporanParkirDao.BarisLaporan>,
                Void>() {

            @Override
            protected List<LaporanParkirDao.BarisLaporan>
            doInBackground() throws Exception {

                return dao.findAll();
            }

            @Override
            protected void done() {

                try {

                    daftarData = get();

                    tableModel.setRowCount(0);

                    for (var data : daftarData) {

                        tableModel.addRow(new Object[]{

                                data.idTransaksi(),
                                data.nomorPlat(),
                                data.jenis(),
                                data.nomorSlot(),

                                formatWaktu(
                                        data.waktuMasuk()),

                                formatWaktu(
                                        data.waktuKeluar()),

                                data.tarifPerJam(),

                                data.totalBiaya(),

                                data.status()
                        });
                    }

                    terapkanFilter();

                } catch (Exception e) {

                    tampilkanError(
                            "Gagal memuat laporan. "
                                    + "Periksa koneksi database.");

                } finally {

                    setSibuk(false);
                }
            }

        }.execute();
    }

    // PENCARIAN DAN FILTER

    private void terapkanFilter() {

        List<RowFilter<DefaultTableModel, Integer>>
                filters = new ArrayList<>();

        String kata = inputCari.getText()
                .trim()
                .replaceAll("\\s+", "");

        if (!kata.isEmpty()) {

            filters.add(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(kata),
                            1, 2, 3));
        }

        String status = (String)
                filterStatus.getSelectedItem();

        if (!"Semua Status".equals(status)) {

            filters.add(
                    RowFilter.regexFilter(
                            "^" + Pattern.quote(status) + "$",
                            8));
        }

        sorter.setRowFilter(
                filters.isEmpty()
                        ? null
                        : RowFilter.andFilter(filters));

        hitungStatistik();

        btnExport.setEnabled(
                !sibuk && tabel.getRowCount() > 0);
    }

    // MENGHITUNG STATISTIK DAN GRAFIK

    private void hitungStatistik() {

        int motor = 0;
        int mobil = 0;

        BigDecimal total = BigDecimal.ZERO;

        LocalDate hariIni = LocalDate.now(zona);

        LocalDate awal = hariIni.minusDays(6);

        BigDecimal[] pendapatanHarian =
                new BigDecimal[7];

        Arrays.fill(
                pendapatanHarian,
                BigDecimal.ZERO);

        String[] tanggal = new String[7];

        DateTimeFormatter formatTanggal =
                DateTimeFormatter.ofPattern("dd/MM");

        for (int i = 0; i < 7; i++) {

            tanggal[i] = awal.plusDays(i)
                    .format(formatTanggal);
        }

        for (int i = 0; i < tabel.getRowCount(); i++) {

            int row =
                    tabel.convertRowIndexToModel(i);

            var data = daftarData.get(row);

            if ("Motor".equals(data.jenis())) {
                motor++;
            }

            if ("Mobil".equals(data.jenis())) {
                mobil++;
            }

            if (data.waktuKeluar() != null
                    && data.totalBiaya() != null) {

                total = total.add(
                        data.totalBiaya());

                LocalDate tanggalKeluar =
                        data.waktuKeluar()
                                .atZoneSameInstant(zona)
                                .toLocalDate();

                long index =
                        java.time.temporal.ChronoUnit.DAYS
                                .between(awal, tanggalKeluar);

                if (index >= 0 && index < 7) {

                    pendapatanHarian[(int) index] =
                            pendapatanHarian[(int) index]
                                    .add(data.totalBiaya());
                }
            }
        }

        totalTransaksi.setText(
                String.valueOf(tabel.getRowCount()));

        totalMotor.setText(
                String.valueOf(motor));

        totalMobil.setText(
                String.valueOf(mobil));

        pendapatan.setText(
                "Rp" + rupiah.format(total));

        grafik.setData(
                tanggal,
                pendapatanHarian);

        informasi.setForeground(GREEN);

        informasi.setText(
                "Menampilkan "
                        + tabel.getRowCount()
                        + " dari "
                        + tableModel.getRowCount()
                        + " transaksi.");
    }

    // EXPORT LAPORAN KE CSV

    private void exportCSV() {

        if (sibuk || tabel.getRowCount() == 0) {
            return;
        }

        JFileChooser chooser =
                new JFileChooser();

        chooser.setDialogTitle(
                "Simpan Laporan Parkir");

        chooser.setFileFilter(
                new javax.swing.filechooser
                        .FileNameExtensionFilter(
                        "CSV Files", "csv"));

        chooser.setSelectedFile(
                new java.io.File(
                        "Laporan_ParkirKu_"
                                + LocalDate.now(zona)
                                + ".csv"));

        int pilihan =
                chooser.showSaveDialog(this);

        if (pilihan != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path tujuan =
                chooser.getSelectedFile().toPath();

        if (!tujuan.toString()
                .toLowerCase(Locale.ROOT)
                .endsWith(".csv")) {

            tujuan = Path.of(
                    tujuan.toString() + ".csv");
        }

        if (Files.exists(tujuan)) {

            int konfirmasi =
                    JOptionPane.showConfirmDialog(
                            this,
                            "File sudah ada. Timpa file?",
                            "Konfirmasi",
                            JOptionPane.YES_NO_OPTION);

            if (konfirmasi != JOptionPane.YES_OPTION) {
                return;
            }
        }

        final Path file = tujuan;

        // Menyalin data sesuai filter dan urutan tabel

        List<String> barisCSV =
                new ArrayList<>();

        List<String> header =
                new ArrayList<>();

        for (int c = 0;
             c < tableModel.getColumnCount(); c++) {

            header.add(
                    csvValue(
                            tableModel.getColumnName(c)));
        }

        barisCSV.add(
                String.join(";", header));

        for (int r = 0;
             r < tabel.getRowCount(); r++) {

            int modelRow =
                    tabel.convertRowIndexToModel(r);

            List<String> kolom =
                    new ArrayList<>();

            for (int c = 0;
                 c < tableModel.getColumnCount(); c++) {

                kolom.add(csvValue(
                        tableModel.getValueAt(
                                modelRow, c)));
            }

            barisCSV.add(
                    String.join(";", kolom));
        }

        setSibuk(true);

        informasi.setText(
                "Menyimpan laporan...");

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground()
                    throws Exception {

                try (BufferedWriter writer =
                             Files.newBufferedWriter(
                                     file,
                                     StandardCharsets.UTF_8)) {

                    // UTF-8 BOM untuk kompatibilitas Excel
                    writer.write('\uFEFF');

                    for (String baris : barisCSV) {

                        writer.write(baris);
                        writer.newLine();
                    }
                }

                return null;
            }

            @Override
            protected void done() {

                try {

                    get();

                    informasi.setForeground(GREEN);

                    informasi.setText(
                            "Laporan berhasil disimpan.");

                    JOptionPane.showMessageDialog(
                            LaporanParkirPanel.this,

                            "Export CSV berhasil!\n\n"
                                    + file.toAbsolutePath(),

                            "ParkirKu",

                            JOptionPane.INFORMATION_MESSAGE);

                } catch (Exception e) {

                    tampilkanError(
                            "Gagal menyimpan laporan.");

                } finally {

                    setSibuk(false);
                }
            }

        }.execute();
    }

    // FORMAT DATA CSV

    private String csvValue(Object value) {

        if (value == null) {
            return "";
        }

        if (value instanceof BigDecimal angka) {

            return angka.stripTrailingZeros()
                    .toPlainString();
        }

        if (value instanceof Number) {
            return value.toString();
        }

        String teks = value.toString();

        // Mencegah teks dibaca sebagai formula Excel

        if (teks.stripLeading()
                .matches("(?s)^[=+\\-@].*")) {

            teks = "'" + teks;
        }

        return "\"" + teks.replace("\"", "\"\"") + "\"";
    }

    // CLASS GRAFIK PENDAPATAN

    private class GrafikPendapatan extends JPanel {

        private String[] tanggal =
                new String[7];

        private BigDecimal[] nilai =
                new BigDecimal[7];

        public GrafikPendapatan() {

            Arrays.fill(tanggal, "-");

            Arrays.fill(nilai, BigDecimal.ZERO);

            setPreferredSize(
                    new Dimension(700, 180));

            setBackground(CARD);
        }

        public void setData(
                String[] tanggal,
                BigDecimal[] nilai) {

            this.tanggal = tanggal.clone();

            this.nilai = nilai.clone();

            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            Graphics2D g =
                    (Graphics2D) graphics.create();

            try {

                g.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int kiri = 65;
                int kanan = 15;
                int atas = 25;
                int bawah = 30;

                int lebar =
                        getWidth() - kiri - kanan;

                int tinggi =
                        getHeight() - atas - bawah;

                if (lebar <= 0 || tinggi <= 0) {
                    return;
                }

                double maksimum = 1000;

                for (BigDecimal n : nilai) {

                    maksimum = Math.max(
                            maksimum,
                            n.doubleValue());
                }

                maksimum *= 1.25;

                g.setFont(new Font(
                        "SansSerif", Font.PLAIN, 10));

                // GARIS GRID

                for (int i = 0; i <= 4; i++) {

                    int y = atas
                            + tinggi
                            - tinggi * i / 4;

                    g.setColor(
                            Color.decode("#263449"));

                    g.drawLine(
                            kiri, y,
                            kiri + lebar, y);

                    g.setColor(MUTED);

                    g.drawString(
                            rupiah.format(
                                    maksimum * i / 4),

                            3, y + 4);
                }

                double jarak = lebar / 7.0;

                int lebarBatang =
                        Math.max(1,
                                Math.min(55,
                                        (int) (jarak * 0.55)));

                // BATANG GRAFIK

                for (int i = 0; i < 7; i++) {

                    int x = (int) (
                            kiri + i * jarak
                                    + (jarak - lebarBatang) / 2);

                    int tinggiBatang =
                            (int) (
                                    nilai[i].doubleValue()
                                            / maksimum
                                            * tinggi);

                    int y =
                            atas + tinggi - tinggiBatang;

                    if (tinggiBatang > 0) {

                        g.setPaint(new GradientPaint(
                                x, y, BLUE,
                                x, atas + tinggi,
                                Color.decode("#2563EB")));

                        g.fillRoundRect(
                                x, y,
                                lebarBatang,
                                tinggiBatang,
                                8, 8);

                        g.setColor(TEXT);

                        String nominal =
                                rupiah.format(nilai[i]);

                        int panjang =
                                g.getFontMetrics()
                                        .stringWidth(nominal);

                        g.drawString(
                                nominal,
                                x + (lebarBatang - panjang) / 2,
                                y - 6);
                    }

                    g.setColor(MUTED);

                    int panjangTanggal =
                            g.getFontMetrics()
                                    .stringWidth(tanggal[i]);

                    g.drawString(
                            tanggal[i],
                            x + (lebarBatang
                                    - panjangTanggal) / 2,
                            atas + tinggi + 18);
                }

            } finally {

                g.dispose();
            }
        }
    }

    // FORMAT WAKTU

    private String formatWaktu(
            OffsetDateTime waktu) {

        return waktu == null
                ? "-"
                : waktu.atZoneSameInstant(zona)
                .format(format);
    }

    // STATUS PROSES

    public boolean isSibuk() {
        return sibuk;
    }

    private void setSibuk(boolean value) {

        sibuk = value;

        btnRefresh.setEnabled(!value);

        btnExport.setEnabled(
                !value && tabel.getRowCount() > 0);

        inputCari.setEnabled(!value);

        filterStatus.setEnabled(!value);
    }

    // PENANGANAN ERROR

    private void tampilkanError(String pesan) {

        informasi.setForeground(
                Color.decode("#F87171"));

        informasi.setText(pesan);

        JOptionPane.showMessageDialog(
                this,
                pesan,
                "ParkirKu - Peringatan",
                JOptionPane.ERROR_MESSAGE);
    }

    // KOMPONEN TAMPILAN

    private JPanel kartu(
            String judul,
            JLabel nilai,
            Color warna) {

        JPanel panel = new JPanel(
                new BorderLayout(0, 5));

        panel.setBackground(CARD);

        panel.setBorder(
                new EmptyBorder(12, 14, 12, 14));

        panel.add(
                label(judul, 12, MUTED),
                BorderLayout.NORTH);

        nilai.setForeground(warna);

        nilai.setFont(
                new Font(
                        "SansSerif", Font.BOLD, 24));

        panel.add(nilai, BorderLayout.CENTER);

        return panel;
    }

    private JLabel label(
            String teks,
            int ukuran,
            Color warna) {

        JLabel label = new JLabel(teks);

        label.setFont(new Font(
                "SansSerif", Font.BOLD, ukuran));

        label.setForeground(warna);

        label.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        return label;
    }

    private JButton tombol(
            String teks, String warna) {

        JButton button =
                new JButton(teks);

        button.setBackground(
                Color.decode(warna));

        button.setForeground(Color.WHITE);

        button.setFont(new Font(
                "SansSerif", Font.BOLD, 13));

        button.setPreferredSize(
                new Dimension(150, 36));

        button.setFocusPainted(false);

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        return button;
    }
}

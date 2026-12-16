
package ui;

import dao.*;
import model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class TarifParkirPanel extends JPanel {

    private static final Color BG = Color.decode("#0B1120");
    private static final Color CARD = Color.decode("#151E30");
    private static final Color TEXT = Color.decode("#E2E8F0");
    private static final Color MUTED = Color.decode("#94A3B8");
    private static final Color GREEN = Color.decode("#34D399");

    private final TarifParkirDao tarifDao =
            new TarifParkirDaoImpl();

    private final JenisKendaraanDao jenisDao =
            new JenisKendaraanDaoImpl();

    private final JComboBox<String> inputJenis =
            new JComboBox<>();

    private final JTextField inputTarif =
            new JTextField();

    private final JTextField inputCari =
            new JTextField();

    private final JLabel tarifMotor = new JLabel("-");
    private final JLabel tarifMobil = new JLabel("-");

    private final JLabel informasi =
            new JLabel("Siap digunakan.");

    private final JButton btnTambah =
            tombol("Tambah", "#059669");

    private final JButton btnUbah =
            tombol("Ubah", "#2563EB");

    private final JButton btnHapus =
            tombol("Hapus", "#DC2626");

    private final JButton btnBersihkan =
            tombol("Bersihkan", "#334155");

    private final JButton btnRefresh =
            tombol("Refresh", "#2563EB");

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "ID", "Jenis Kendaraan",
                            "Tarif per Jam (Rp)", "Status"
                    }, 0) {

                @Override
                public boolean isCellEditable(
                        int row, int column) {
                    return false;
                }
            };

    private final JTable tabel =
            new JTable(tableModel);

    private final TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(tableModel);

    private final NumberFormat rupiah =
            NumberFormat.getNumberInstance(
                    Locale.forLanguageTag("id-ID"));

    private List<JenisKendaraan> daftarJenis =
            List.of();

    private int idTerpilih = -1;
    private boolean sibuk;

    public TarifParkirPanel() {

        setBackground(BG);
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(22, 22, 22, 22));

        JPanel atas = new JPanel();

        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(
                atas, BoxLayout.Y_AXIS));

        atas.add(label("Tarif Parkir", 28, TEXT));

        atas.add(label(
                "Kelola tarif parkir kendaraan",
                13, MUTED));

        atas.add(Box.createVerticalStrut(15));

        // STATISTIK TARIF

        JPanel statistik = new JPanel(
                new GridLayout(1, 2, 12, 0));

        statistik.setOpaque(false);

        statistik.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        statistik.add(buatStatistik(
                "Tarif Motor / Jam",
                tarifMotor,
                Color.decode("#FBBF24")));

        statistik.add(buatStatistik(
                "Tarif Mobil / Jam",
                tarifMobil,
                Color.decode("#60A5FA")));

        atas.add(statistik);

        atas.add(Box.createVerticalStrut(15));

        atas.add(buatForm());

        atas.add(Box.createVerticalStrut(15));

        // PENCARIAN

        JPanel pencarian = new JPanel(
                new BorderLayout(10, 0));

        pencarian.setOpaque(false);

        pencarian.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        inputCari.putClientProperty(
                "JTextField.placeholderText",
                "Cari jenis, tarif atau status...");

        pencarian.add(
                inputCari, BorderLayout.CENTER);

        pencarian.add(
                btnRefresh, BorderLayout.EAST);

        atas.add(pencarian);

        add(atas, BorderLayout.NORTH);

        // TABEL

        tabel.setRowHeight(38);
        tabel.setBackground(CARD);
        tabel.setForeground(TEXT);
        tabel.setFillsViewportHeight(true);
        tabel.setRowSorter(sorter);

        tabel.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tabel.setGridColor(
                Color.decode("#263449"));

        tabel.setSelectionBackground(
                Color.decode("#2563EB"));

        tabel.getTableHeader().setBackground(
                Color.decode("#263449"));

        tabel.getTableHeader().setForeground(TEXT);

        tabel.getTableHeader()
                .setReorderingAllowed(false);

        JScrollPane scroll =
                new JScrollPane(tabel);

        scroll.getViewport().setBackground(CARD);

        add(scroll, BorderLayout.CENTER);

        informasi.setForeground(MUTED);

        add(informasi, BorderLayout.SOUTH);

        // AKSI TOMBOL

        btnTambah.addActionListener(
                e -> tambahData());

        btnUbah.addActionListener(
                e -> ubahData());

        btnHapus.addActionListener(
                e -> hapusData());

        btnBersihkan.addActionListener(
                e -> bersihkanForm());

        btnRefresh.addActionListener(
                e -> muatData());

        tabel.getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {
                        pilihData();
                    }
                });

        inputCari.getDocument().addDocumentListener(
                new DocumentListener() {

                    public void insertUpdate(DocumentEvent e) {
                        cariData();
                    }

                    public void removeUpdate(DocumentEvent e) {
                        cariData();
                    }

                    public void changedUpdate(DocumentEvent e) {
                        cariData();
                    }
                });

        perbaruiTombol();
    }

    // KARTU STATISTIK

    private JPanel buatStatistik(
            String judul, JLabel nilai, Color warna) {

        JPanel panel = new JPanel(
                new BorderLayout(0, 5));

        panel.setBackground(CARD);

        panel.setBorder(
                new EmptyBorder(15, 15, 15, 15));

        panel.add(
                label(judul, 13, MUTED),
                BorderLayout.NORTH);

        nilai.setFont(
                new Font("SansSerif", Font.BOLD, 27));

        nilai.setForeground(warna);

        panel.add(nilai, BorderLayout.CENTER);

        return panel;
    }

    // FORM TARIF

    private JPanel buatForm() {

        JPanel panel = new JPanel(
                new BorderLayout(10, 12));

        panel.setBackground(CARD);

        panel.setBorder(
                new EmptyBorder(15, 15, 15, 15));

        panel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        panel.add(
                label("Form Tarif Parkir", 19, TEXT),
                BorderLayout.NORTH);

        JPanel form = new JPanel(
                new GridLayout(2, 2, 12, 6));

        form.setOpaque(false);

        form.add(label("Jenis Kendaraan", 13, MUTED));

        form.add(label("Tarif Per Jam (Rp)", 13, MUTED));

        inputTarif.putClientProperty(
                "JTextField.placeholderText",
                "Contoh: 2000");

        inputTarif.setPreferredSize(
                new Dimension(220, 38));

        form.add(inputJenis);
        form.add(inputTarif);

        panel.add(form, BorderLayout.CENTER);

        JPanel aksi = new JPanel(
                new GridLayout(1, 4, 10, 0));

        aksi.setOpaque(false);

        aksi.add(btnTambah);
        aksi.add(btnUbah);
        aksi.add(btnHapus);
        aksi.add(btnBersihkan);

        panel.add(aksi, BorderLayout.SOUTH);

        return panel;
    }

    // READ

    private record DataTarif(
            List<JenisKendaraan> jenis,
            List<TarifParkir> tarif
    ) {}

    public void muatData() {

        jalankan(

                () -> new DataTarif(
                        jenisDao.findAll(),
                        tarifDao.findAll()),

                data -> {

                    daftarJenis = data.jenis();

                    inputJenis.removeAllItems();

                    Map<Integer, String> namaJenis =
                            new HashMap<>();

                    for (JenisKendaraan j : daftarJenis) {

                        namaJenis.put(
                                j.getIdJenis(),
                                j.getNamaJenis());

                        inputJenis.addItem(
                                j.getNamaJenis());
                    }

                    Map<Integer, Integer> tarifAktif =
                            new HashMap<>();

                    for (TarifParkir t : data.tarif()) {

                        tarifAktif.merge(
                                t.getIdJenis(),
                                t.getIdTarif(),
                                Math::max);
                    }

                    tableModel.setRowCount(0);

                    tarifMotor.setText("-");
                    tarifMobil.setText("-");

                    for (TarifParkir t : data.tarif()) {

                        String jenis = namaJenis.getOrDefault(
                                t.getIdJenis(), "-");

                        boolean aktif =
                                t.getIdTarif()
                                        == tarifAktif.get(t.getIdJenis());

                        tableModel.addRow(new Object[]{
                                t.getIdTarif(),
                                jenis,
                                t.getTarifPerJam(),
                                aktif ? "Aktif" : "Lama"
                        });

                        if (aktif && "Motor".equals(jenis)) {

                            tarifMotor.setText(
                                    "Rp" + rupiah.format(
                                            t.getTarifPerJam()));
                        }

                        if (aktif && "Mobil".equals(jenis)) {

                            tarifMobil.setText(
                                    "Rp" + rupiah.format(
                                            t.getTarifPerJam()));
                        }
                    }

                    bersihkanForm();

                    pesan("Total data tarif: "
                            + data.tarif().size());
                }
        );
    }

    // CREATE

    private void tambahData() {

        try {

            TarifParkir tarif = buatObjek();

            int pilihan = JOptionPane.showConfirmDialog(
                    this,
                    "Tarif baru akan berlaku untuk kendaraan "
                            + "yang masuk berikutnya. Lanjutkan?",
                    "Tambah Tarif",
                    JOptionPane.YES_NO_OPTION);

            if (pilihan != JOptionPane.YES_OPTION) {
                return;
            }

            jalankan(
                    () -> tarifDao.insert(tarif),
                    hasil -> muatData());

        } catch (Exception e) {
            tampilkanError(e);
        }
    }

    // UPDATE

    private void ubahData() {

        if (idTerpilih == -1) {
            return;
        }

        try {

            TarifParkir tarif = buatObjek();

            tarif.setIdTarif(idTerpilih);

            jalankan(
                    () -> tarifDao.update(tarif),
                    hasil -> muatData());

        } catch (Exception e) {
            tampilkanError(e);
        }
    }

    // DELETE

    private void hapusData() {

        if (idTerpilih == -1) {
            return;
        }

        int id = idTerpilih;

        int pilihan = JOptionPane.showConfirmDialog(

                this,

                "Hapus tarif yang dipilih?\n"
                        + "Jika tarif aktif dihapus, tarif sebelumnya "
                        + "akan berlaku kembali.",

                "Konfirmasi Hapus",

                JOptionPane.YES_NO_OPTION,

                JOptionPane.WARNING_MESSAGE
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        jalankan(
                () -> tarifDao.delete(id),
                hasil -> muatData());
    }

    // VALIDASI INPUT

    private TarifParkir buatObjek() {

        String teks = inputTarif.getText().trim();

        if (!teks.matches("[0-9]{1,12}")) {

            throw new IllegalArgumentException(
                    "Masukkan tarif dalam angka, contoh: 2000");
        }

        BigDecimal nominal = new BigDecimal(teks);

        if (nominal.signum() <= 0) {

            throw new IllegalArgumentException(
                    "Tarif harus lebih dari Rp0!");
        }

        String jenis =
                (String) inputJenis.getSelectedItem();

        int idJenis = daftarJenis.stream()
                .filter(j ->
                        j.getNamaJenis().equals(jenis))
                .mapToInt(JenisKendaraan::getIdJenis)
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Jenis kendaraan tidak ditemukan!"));

        return new TarifParkir(
                0, idJenis, nominal);
    }

    // PILIH DATA

    private void pilihData() {

        int row = tabel.getSelectedRow();

        if (row == -1) {

            idTerpilih = -1;
            inputTarif.setText("");

            perbaruiTombol();
            return;
        }

        int index =
                tabel.convertRowIndexToModel(row);

        idTerpilih = ((Number)
                tableModel.getValueAt(index, 0))
                .intValue();

        inputJenis.setSelectedItem(
                tableModel.getValueAt(index, 1)
                        .toString());

        BigDecimal nominal = (BigDecimal)
                tableModel.getValueAt(index, 2);

        inputTarif.setText(
                nominal.toPlainString());

        perbaruiTombol();
    }

    // PENCARIAN

    private void cariData() {

        String kata = inputCari.getText().trim();

        sorter.setRowFilter(
                kata.isEmpty() ? null :

                        RowFilter.regexFilter(
                                "(?i)" + Pattern.quote(kata),
                                1, 2, 3));
    }

    private void bersihkanForm() {

        idTerpilih = -1;

        tabel.clearSelection();

        inputTarif.setText("");

        if (inputJenis.getItemCount() > 0) {
            inputJenis.setSelectedIndex(0);
        }

        perbaruiTombol();
    }

    // SWING WORKER

    private <T> void jalankan(
            Callable<T> tugas,
            Consumer<T> sukses) {

        if (sibuk) {
            return;
        }

        sibuk = true;

        perbaruiTombol();

        new SwingWorker<T, Void>() {

            @Override
            protected T doInBackground()
                    throws Exception {

                return tugas.call();
            }

            @Override
            protected void done() {

                sibuk = false;

                perbaruiTombol();

                try {

                    sukses.accept(get());

                } catch (Exception e) {

                    Throwable sebab = e.getCause();

                    tampilkanError(
                            sebab instanceof Exception ex
                                    ? ex : e);
                }
            }

        }.execute();
    }

    public boolean isSibuk() {
        return sibuk;
    }

    private void perbaruiTombol() {

        btnTambah.setEnabled(
                !sibuk && idTerpilih == -1
                        && inputJenis.getItemCount() > 0);

        btnUbah.setEnabled(
                !sibuk && idTerpilih != -1);

        btnHapus.setEnabled(
                !sibuk && idTerpilih != -1);

        btnBersihkan.setEnabled(!sibuk);
        btnRefresh.setEnabled(!sibuk);

        inputJenis.setEnabled(
                !sibuk && idTerpilih == -1);

        inputTarif.setEnabled(!sibuk);
        inputCari.setEnabled(!sibuk);
        tabel.setEnabled(!sibuk);
    }

    private void tampilkanError(Exception e) {

        String pesan = e.getMessage();

        if (e instanceof java.sql.SQLException) {

            pesan = "Operasi database gagal. "
                    + "Periksa koneksi dan data tarif.";
        }

        if (pesan == null) {
            pesan = "Terjadi kesalahan.";
        }

        informasi.setForeground(
                Color.decode("#F87171"));

        informasi.setText(pesan);

        JOptionPane.showMessageDialog(
                this,
                pesan,
                "ParkirKu - Peringatan",
                JOptionPane.WARNING_MESSAGE);
    }

    private void pesan(String teks) {

        informasi.setForeground(GREEN);
        informasi.setText(teks);
    }

    private JLabel label(
            String teks, int ukuran, Color warna) {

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

        JButton button = new JButton(teks);

        button.setBackground(Color.decode(warna));
        button.setForeground(Color.WHITE);

        button.setFont(new Font(
                "SansSerif", Font.BOLD, 13));

        button.setPreferredSize(
                new Dimension(130, 38));

        button.setFocusPainted(false);

        button.setCursor(Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR));

        return button;
    }
}

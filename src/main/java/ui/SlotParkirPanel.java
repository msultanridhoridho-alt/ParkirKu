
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
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class SlotParkirPanel extends JPanel {

    private static final Color BG =
            Color.decode("#0B1120");

    private static final Color CARD =
            Color.decode("#151E30");

    private static final Color TEXT =
            Color.decode("#E2E8F0");

    private static final Color MUTED =
            Color.decode("#94A3B8");

    private static final Color GREEN =
            Color.decode("#34D399");

    private final SlotParkirDao slotDao =
            new SlotParkirDaoImpl();

    private final JenisKendaraanDao jenisDao =
            new JenisKendaraanDaoImpl();

    private final JTextField inputNomor =
            new JTextField();

    private final JTextField inputKeterangan =
            new JTextField();

    private final JTextField inputCari =
            new JTextField();

    private final JLabel jumlahMotor =
            new JLabel("0");

    private final JLabel jumlahMobil =
            new JLabel("0");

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
                            "ID", "Nomor Slot",
                            "Jenis Kendaraan", "Keterangan"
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

    private List<JenisKendaraan> daftarJenis =
            List.of();

    private int idTerpilih = -1;

    private boolean sibuk;

    public SlotParkirPanel() {

        setBackground(BG);
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(22, 22, 22, 22));

        JPanel atas = new JPanel();

        atas.setOpaque(false);

        atas.setLayout(new BoxLayout(
                atas, BoxLayout.Y_AXIS));

        atas.add(label(
                "Data Slot Parkir", 28, TEXT));

        atas.add(label(
                "Kelola lokasi dan kapasitas parkir",
                13, MUTED));

        atas.add(Box.createVerticalStrut(15));

        // STATISTIK SLOT

        JPanel statistik = new JPanel(
                new GridLayout(1, 2, 12, 0));

        statistik.setOpaque(false);

        statistik.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        statistik.add(buatStatistik(
                "Slot Motor", jumlahMotor,
                Color.decode("#FBBF24")));

        statistik.add(buatStatistik(
                "Slot Mobil", jumlahMobil,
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
                "Cari nomor slot, jenis atau keterangan...");

        inputCari.setPreferredSize(
                new Dimension(250, 38));

        pencarian.add(
                inputCari, BorderLayout.CENTER);

        pencarian.add(
                btnRefresh, BorderLayout.EAST);

        atas.add(pencarian);

        add(atas, BorderLayout.NORTH);

        // TABEL

        tabel.setRowHeight(36);
        tabel.setBackground(CARD);
        tabel.setForeground(TEXT);

        tabel.setGridColor(
                Color.decode("#263449"));

        tabel.setSelectionBackground(
                Color.decode("#2563EB"));

        tabel.setFillsViewportHeight(true);

        tabel.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tabel.setRowSorter(sorter);

        tabel.getTableHeader().setBackground(
                Color.decode("#263449"));

        tabel.getTableHeader().setForeground(TEXT);

        tabel.getTableHeader()
                .setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(tabel);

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

    // STATISTIK

    private JPanel buatStatistik(
            String judul, JLabel nilai, Color warna) {

        JPanel panel = new JPanel(
                new BorderLayout(0, 5));

        panel.setBackground(CARD);

        panel.setBorder(
                new EmptyBorder(12, 15, 12, 15));

        panel.add(
                label(judul, 13, MUTED),
                BorderLayout.NORTH);

        nilai.setForeground(warna);

        nilai.setFont(
                new Font("SansSerif", Font.BOLD, 26));

        panel.add(nilai, BorderLayout.CENTER);

        return panel;
    }

    // FORM

    private JPanel buatForm() {

        JPanel panel = new JPanel(
                new BorderLayout(10, 12));

        panel.setBackground(CARD);

        panel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        panel.setBorder(
                new EmptyBorder(15, 15, 15, 15));

        panel.add(
                label("Form Slot Parkir", 19, TEXT),
                BorderLayout.NORTH);

        JPanel form = new JPanel(
                new GridLayout(2, 2, 12, 6));

        form.setOpaque(false);

        form.add(label(
                "Nomor Slot", 13, MUTED));

        form.add(label(
                "Keterangan Lokasi", 13, MUTED));

        inputNomor.putClientProperty(
                "JTextField.placeholderText",
                "A01-A10 atau B01-B10");

        inputKeterangan.putClientProperty(
                "JTextField.placeholderText",
                "Contoh: Dekat pintu masuk");

        inputNomor.setPreferredSize(
                new Dimension(220, 38));

        form.add(inputNomor);
        form.add(inputKeterangan);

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

    private record DataSlot(
            List<SlotParkir> slots,
            List<JenisKendaraan> jenis
    ) {}

    public void muatData() {

        jalankan(

                () -> new DataSlot(
                        slotDao.findAll(),
                        jenisDao.findAll()),

                data -> {

                    daftarJenis = data.jenis();

                    tableModel.setRowCount(0);

                    int motor = 0;
                    int mobil = 0;

                    for (SlotParkir slot : data.slots()) {

                        String jenis = daftarJenis.stream()
                                .filter(j ->
                                        j.getIdJenis()
                                                == slot.getIdJenis())
                                .map(JenisKendaraan::getNamaJenis)
                                .findFirst()
                                .orElse("-");

                        if ("Motor".equals(jenis)) {
                            motor++;
                        } else if ("Mobil".equals(jenis)) {
                            mobil++;
                        }

                        tableModel.addRow(new Object[]{
                                slot.getIdSlot(),
                                slot.getNomorSlot(),
                                jenis,
                                slot.getKeterangan()
                        });
                    }

                    jumlahMotor.setText(
                            String.valueOf(motor));

                    jumlahMobil.setText(
                            String.valueOf(mobil));

                    bersihkanForm();

                    pesan("Total slot: "
                            + data.slots().size());
                }
        );
    }

    // CREATE

    private void tambahData() {

        try {

            String nomor = inputNomor.getText()
                    .trim()
                    .toUpperCase(Locale.ROOT);

            if (!nomor.matches("[AB](0[1-9]|10)")) {

                throw new IllegalArgumentException(
                        "Nomor slot harus A01-A10 "
                                + "atau B01-B10!");
            }

            String jenis = nomor.startsWith("A")
                    ? "Motor" : "Mobil";

            int idJenis = daftarJenis.stream()
                    .filter(j ->
                            jenis.equals(j.getNamaJenis()))
                    .mapToInt(JenisKendaraan::getIdJenis)
                    .findFirst()
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Jenis kendaraan tidak ditemukan!"));

            SlotParkir slot = new SlotParkir(
                    0, nomor, idJenis,
                    validasiKeterangan());

            jalankan(

                    () -> slotDao.insert(slot),

                    hasil -> {

                        if (hasil == 0) {

                            tampilkanError(
                                    new IllegalStateException(
                                            "Slot gagal ditambahkan!"));

                        } else {

                            pesan("Slot berhasil ditambahkan.");
                            muatData();
                        }
                    }
            );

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

            SlotParkir slot = new SlotParkir();

            slot.setIdSlot(idTerpilih);

            slot.setKeterangan(
                    validasiKeterangan());

            jalankan(

                    () -> slotDao.update(slot),

                    hasil -> {

                        if (hasil == 0) {

                            tampilkanError(
                                    new IllegalStateException(
                                            "Slot tidak ditemukan!"));

                        } else {

                            pesan("Keterangan slot berhasil diubah.");
                            muatData();
                        }
                    }
            );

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

                "Hapus slot " + inputNomor.getText() + "?",

                "Konfirmasi Hapus",

                JOptionPane.YES_NO_OPTION,

                JOptionPane.WARNING_MESSAGE
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        jalankan(

                () -> slotDao.delete(id),

                hasil -> {

                    if (hasil == 0) {

                        tampilkanError(
                                new IllegalStateException(
                                        "Slot tidak ditemukan!"));

                    } else {

                        pesan("Slot berhasil dihapus.");
                        muatData();
                    }
                }
        );
    }

    // VALIDASI KETERANGAN

    private String validasiKeterangan() {

        String teks = inputKeterangan.getText().trim();

        if (teks.length() > 80) {

            throw new IllegalArgumentException(
                    "Keterangan maksimal 80 karakter!");
        }

        return teks;
    }

    // PILIH DATA

    private void pilihData() {

        int row = tabel.getSelectedRow();

        if (row == -1) {

            idTerpilih = -1;

            inputNomor.setText("");
            inputKeterangan.setText("");

            perbaruiTombol();

            return;
        }

        int index = tabel.convertRowIndexToModel(row);

        idTerpilih = ((Number)
                tableModel.getValueAt(index, 0)).intValue();

        inputNomor.setText(
                tableModel.getValueAt(index, 1).toString());

        inputKeterangan.setText(
                tableModel.getValueAt(index, 3).toString());

        perbaruiTombol();
    }

    // PENCARIAN

    private void cariData() {

        String kata = inputCari.getText().trim();

        sorter.setRowFilter(

                kata.isEmpty() ? null :

                        RowFilter.regexFilter(
                                "(?i)" + Pattern.quote(kata),
                                1, 2, 3)
        );
    }

    private void bersihkanForm() {

        idTerpilih = -1;

        tabel.clearSelection();

        inputNomor.setText("");
        inputKeterangan.setText("");

        perbaruiTombol();
    }

    // PROSES DATABASE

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
                        && !daftarJenis.isEmpty());

        btnUbah.setEnabled(
                !sibuk && idTerpilih != -1);

        btnHapus.setEnabled(
                !sibuk && idTerpilih != -1);

        btnBersihkan.setEnabled(!sibuk);
        btnRefresh.setEnabled(!sibuk);

        inputNomor.setEnabled(
                !sibuk && idTerpilih == -1);

        inputKeterangan.setEnabled(!sibuk);

        inputCari.setEnabled(!sibuk);
        tabel.setEnabled(!sibuk);
    }

    // PESAN ERROR

    private void tampilkanError(Exception e) {

        String pesan = e.getMessage();

        if (e instanceof SQLException sql) {

            if ("23505".equals(sql.getSQLState())) {

                pesan = "Nomor slot sudah terdaftar!";

            } else if ("23503".equals(sql.getSQLState())) {

                pesan = "Slot tidak dapat dihapus karena "
                        + "memiliki riwayat transaksi.";

            } else {

                pesan = "Operasi database gagal. "
                        + "Periksa koneksi dan data.";
            }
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

        label.setFont(
                new Font("SansSerif", Font.BOLD, ukuran));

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

        button.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        button.setPreferredSize(
                new Dimension(130, 38));

        button.setFocusPainted(false);

        button.setCursor(Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR));

        return button;
    }
}

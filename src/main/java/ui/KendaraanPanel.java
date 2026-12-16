
package ui;

import dao.*;
import model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;

import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class KendaraanPanel extends JPanel {

    private static final Color BG =
            Color.decode("#0B1120");

    private static final Color CARD =
            Color.decode("#151E30");

    private static final Color TEXT =
            Color.decode("#E2E8F0");

    private static final Color MUTED =
            Color.decode("#94A3B8");

    private final KendaraanDao kendaraanDao =
            new KendaraanDaoImpl();

    private final JenisKendaraanDao jenisDao =
            new JenisKendaraanDaoImpl();

    private final JTextField inputPlat =
            new JTextField();

    private final JComboBox<String> inputJenis =
            new JComboBox<>();

    private final JTextField inputCari =
            new JTextField();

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

    private final JLabel informasi =
            new JLabel("Siap digunakan.");

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "ID",
                            "Nomor Plat",
                            "Jenis Kendaraan"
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

    public KendaraanPanel() {

        setBackground(BG);

        setLayout(new BorderLayout(15, 15));

        setBorder(new EmptyBorder(22, 22, 22, 22));

        JPanel bagianAtas = new JPanel();

        bagianAtas.setOpaque(false);

        bagianAtas.setLayout(
                new BoxLayout(
                        bagianAtas,
                        BoxLayout.Y_AXIS));

        bagianAtas.add(
                label("Data Kendaraan", 28, TEXT));

        bagianAtas.add(
                label(
                        "Kelola seluruh kendaraan yang terdaftar",
                        13, MUTED));

        bagianAtas.add(
                Box.createVerticalStrut(18));

        bagianAtas.add(buatForm());

        bagianAtas.add(
                Box.createVerticalStrut(15));

        // PENCARIAN

        JPanel pencarian =
                new JPanel(new BorderLayout(10, 0));

        pencarian.setOpaque(false);

        pencarian.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        inputCari.putClientProperty(
                "JTextField.placeholderText",
                "Cari nomor plat atau jenis kendaraan...");

        inputCari.setPreferredSize(
                new Dimension(250, 38));

        pencarian.add(
                inputCari, BorderLayout.CENTER);

        pencarian.add(
                btnRefresh, BorderLayout.EAST);

        bagianAtas.add(pencarian);

        add(bagianAtas, BorderLayout.NORTH);

        // TABEL KENDARAAN

        tabel.setRowHeight(38);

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

        // PENCARIAN OTOMATIS

        inputCari.getDocument()
                .addDocumentListener(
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

    // FORM KENDARAAN

    private JPanel buatForm() {

        JPanel panel = new JPanel(
                new BorderLayout(10, 12));

        panel.setBackground(CARD);

        panel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        panel.setBorder(
                new EmptyBorder(16, 16, 16, 16));

        panel.add(
                label("Form Kendaraan", 19, TEXT),
                BorderLayout.NORTH);

        JPanel form = new JPanel(
                new GridLayout(2, 2, 12, 6));

        form.setOpaque(false);

        form.add(label("Nomor Plat", 13, MUTED));

        form.add(label("Jenis Kendaraan", 13, MUTED));

        inputPlat.putClientProperty(
                "JTextField.placeholderText",
                "Contoh: B 1234 ABC");

        inputPlat.setPreferredSize(
                new Dimension(220, 38));

        form.add(inputPlat);

        form.add(inputJenis);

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

    // MEMBACA DATA

    private record DataKendaraan(
            List<JenisKendaraan> jenis,
            List<Kendaraan> kendaraan
    ) {}

    public void muatData() {

        jalankan(

                () -> new DataKendaraan(
                        jenisDao.findAll(),
                        kendaraanDao.findAll()),

                data -> {

                    daftarJenis = data.jenis();

                    inputJenis.removeAllItems();

                    for (JenisKendaraan j : daftarJenis) {

                        if ("Motor".equals(j.getNamaJenis())
                                || "Mobil".equals(j.getNamaJenis())) {

                            inputJenis.addItem(
                                    j.getNamaJenis());
                        }
                    }

                    tableModel.setRowCount(0);

                    for (Kendaraan k : data.kendaraan()) {

                        tableModel.addRow(new Object[]{
                                k.getIdKendaraan(),
                                k.getNomorPlat(),
                                k.getNamaJenis()
                        });
                    }

                    bersihkanForm();

                    pesan(
                            "Total kendaraan: "
                                    + tableModel.getRowCount());
                }
        );
    }

    // CREATE

    private void tambahData() {

        try {

            Kendaraan kendaraan = buatObjek();

            jalankan(

                    () -> kendaraanDao.insert(kendaraan),

                    hasil -> {

                        pesan("Kendaraan berhasil ditambahkan.");

                        muatData();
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

            Kendaraan kendaraan = buatObjek();

            kendaraan.setIdKendaraan(idTerpilih);

            jalankan(

                    () -> kendaraanDao.update(kendaraan),

                    hasil -> {

                        if (hasil == 0) {

                            JOptionPane.showMessageDialog(
                                    this,
                                    "Kendaraan tidak ditemukan.");

                        } else {

                            pesan("Data berhasil diubah.");
                        }

                        muatData();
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

        int pilihan = JOptionPane.showConfirmDialog(

                this,

                "Hapus kendaraan "
                        + inputPlat.getText()
                        + "?",

                "Konfirmasi Hapus",

                JOptionPane.YES_NO_OPTION,

                JOptionPane.WARNING_MESSAGE
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        int id = idTerpilih;

        jalankan(

                () -> kendaraanDao.delete(id),

                hasil -> {

                    if (hasil == 0) {

                        JOptionPane.showMessageDialog(
                                this,
                                "Kendaraan tidak ditemukan.");

                    } else {

                        pesan("Kendaraan berhasil dihapus.");
                    }

                    muatData();
                }
        );
    }

    // VALIDASI DAN PEMBUATAN OBJEK

    private Kendaraan buatObjek() {

        String plat = inputPlat.getText()
                .trim()
                .toUpperCase(Locale.ROOT)
                .replaceAll("\\s+", "");

        if (plat.isBlank()
                || plat.length() > 20
                || !plat.matches("[A-Z0-9]+")) {

            throw new IllegalArgumentException(
                    "Nomor plat tidak valid!");
        }

        if (plat.matches("SIM[0-9A-F]{10}")) {

            throw new IllegalArgumentException(
                    "Format plat tersebut khusus simulasi!");
        }

        String jenis =
                (String) inputJenis.getSelectedItem();

        int idJenis = daftarJenis.stream()

                .filter(j ->
                        j.getNamaJenis().equals(jenis))

                .mapToInt(
                        JenisKendaraan::getIdJenis)

                .findFirst()

                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Jenis kendaraan tidak tersedia!"));

        return switch (jenis) {

            case "Motor" ->
                    new Motor(plat, idJenis);

            case "Mobil" ->
                    new Mobil(plat, idJenis);

            default ->
                    throw new IllegalArgumentException(
                            "Jenis kendaraan tidak valid!");
        };
    }

    // MEMILIH DATA DARI TABEL

    private void pilihData() {

        int row = tabel.getSelectedRow();

        if (row == -1) {

            idTerpilih = -1;

            inputPlat.setText("");

            if (inputJenis.getItemCount() > 0) {
                inputJenis.setSelectedIndex(0);
            }

            perbaruiTombol();

            return;
        }

        int modelRow =
                tabel.convertRowIndexToModel(row);

        idTerpilih = ((Number)
                tableModel.getValueAt(
                        modelRow, 0)).intValue();

        inputPlat.setText(
                tableModel.getValueAt(
                        modelRow, 1).toString());

        inputJenis.setSelectedItem(
                tableModel.getValueAt(
                        modelRow, 2).toString());

        perbaruiTombol();
    }

    // PENCARIAN DATA

    private void cariData() {

        String kata = inputCari.getText().trim();

        if (kata.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            String normal = kata.replaceAll("\\s+", "");

            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(normal),
                            1, 2));
        }
    }

    // MEMBERSIHKAN FORM

    private void bersihkanForm() {

        idTerpilih = -1;

        tabel.clearSelection();

        inputPlat.setText("");

        if (inputJenis.getItemCount() > 0) {
            inputJenis.setSelectedIndex(0);
        }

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
                        && inputJenis.getItemCount() > 0);

        btnUbah.setEnabled(
                !sibuk && idTerpilih != -1);

        btnHapus.setEnabled(
                !sibuk && idTerpilih != -1);

        btnBersihkan.setEnabled(!sibuk);

        btnRefresh.setEnabled(!sibuk);

        inputPlat.setEnabled(!sibuk);

        inputCari.setEnabled(!sibuk);

        tabel.setEnabled(!sibuk);

        inputJenis.setEnabled(
                !sibuk && idTerpilih == -1);
    }

    // PENANGANAN ERROR

    private void tampilkanError(Exception e) {

        String pesan = e.getMessage();

        if (e instanceof SQLException sql) {

            if ("23505".equals(sql.getSQLState())) {

                pesan = "Nomor plat sudah terdaftar!";

            } else if ("23503".equals(sql.getSQLState())) {

                pesan = "Kendaraan tidak dapat dihapus "
                        + "karena memiliki riwayat transaksi.";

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

        informasi.setForeground(
                Color.decode("#34D399"));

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

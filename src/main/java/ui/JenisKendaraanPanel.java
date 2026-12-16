
package ui;

import dao.JenisKendaraanDao;
import dao.JenisKendaraanDaoImpl;
import model.JenisKendaraan;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class JenisKendaraanPanel extends JPanel {

    private static final Color BG = Color.decode("#0B1120");
    private static final Color CARD = Color.decode("#151E30");
    private static final Color TEXT = Color.decode("#E2E8F0");
    private static final Color MUTED = Color.decode("#94A3B8");

    private final JenisKendaraanDao dao =
            new JenisKendaraanDaoImpl();

    private final JTextField inputNama =
            new JTextField();

    private final JButton btnTambah =
            new JButton("Tambah Jenis");

    private final JButton btnRefresh =
            new JButton("Refresh");

    private final JLabel informasi =
            new JLabel("Siap digunakan.");

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "ID",
                            "Jenis Kendaraan",
                            "Status Operasional"
                    }, 0) {

                @Override
                public boolean isCellEditable(
                        int row, int column) {
                    return false;
                }
            };

    private final JTable tabel =
            new JTable(tableModel);

    private boolean sibuk;

    public JenisKendaraanPanel() {

        setBackground(BG);
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(22, 22, 22, 22));

        JPanel atas = new JPanel();

        atas.setOpaque(false);

        atas.setLayout(new BoxLayout(
                atas, BoxLayout.Y_AXIS));

        atas.add(label(
                "Jenis Kendaraan", 28, TEXT));

        atas.add(label(
                "Kelola referensi jenis kendaraan",
                13, MUTED));

        atas.add(Box.createVerticalStrut(20));

        JPanel form = new JPanel(
                new BorderLayout(10, 12));

        form.setBackground(CARD);

        form.setBorder(
                new EmptyBorder(15, 15, 15, 15));

        form.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        form.add(
                label("Form Jenis Kendaraan", 19, TEXT),
                BorderLayout.NORTH);

        inputNama.putClientProperty(
                "JTextField.placeholderText",
                "Masukkan nama jenis kendaraan");

        inputNama.setPreferredSize(
                new Dimension(250, 38));

        form.add(inputNama, BorderLayout.CENTER);

        JPanel aksi = new JPanel(
                new GridLayout(1, 2, 8, 0));

        aksi.setOpaque(false);

        btnTambah.setBackground(
                Color.decode("#059669"));

        btnRefresh.setBackground(
                Color.decode("#2563EB"));

        aksi.add(btnTambah);
        aksi.add(btnRefresh);

        form.add(aksi, BorderLayout.EAST);

        form.add(
                label("Jenis baru hanya menjadi data referensi.",
                        12, MUTED),
                BorderLayout.SOUTH);

        atas.add(form);

        add(atas, BorderLayout.NORTH);

        tabel.setRowHeight(38);
        tabel.setBackground(CARD);
        tabel.setForeground(TEXT);
        tabel.setFillsViewportHeight(true);
        tabel.setAutoCreateRowSorter(true);

        tabel.getTableHeader().setBackground(
                Color.decode("#263449"));

        tabel.getTableHeader().setForeground(TEXT);

        JScrollPane scroll = new JScrollPane(tabel);

        scroll.getViewport().setBackground(CARD);

        add(scroll, BorderLayout.CENTER);

        informasi.setForeground(MUTED);

        add(informasi, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> tambahData());

        btnRefresh.addActionListener(e -> muatData());
    }

    public void muatData() {

        jalankan(dao::findAll, daftar -> {

            tableModel.setRowCount(0);

            for (JenisKendaraan jenis : daftar) {

                String nama = jenis.getNamaJenis();

                boolean dilayani =
                        "Motor".equals(nama)
                                || "Mobil".equals(nama);

                tableModel.addRow(new Object[]{
                        jenis.getIdJenis(),
                        nama,
                        dilayani
                                ? "Dilayani"
                                : "Belum Dilayani"
                });
            }

            informasi.setForeground(
                    Color.decode("#34D399"));

            informasi.setText(
                    "Total jenis kendaraan: "
                            + daftar.size());
        });
    }

    private void tambahData() {

        String nama = inputNama.getText().trim();

        if (nama.isEmpty() || nama.length() > 20) {

            JOptionPane.showMessageDialog(
                    this,
                    "Nama jenis wajib diisi, maksimal 20 karakter.");

            return;
        }

        jalankan(() -> {

            List<JenisKendaraan> daftar = dao.findAll();

            for (JenisKendaraan j : daftar) {

                if (j.getNamaJenis().equalsIgnoreCase(nama)) {

                    throw new IllegalArgumentException(
                            "Jenis kendaraan sudah terdaftar!");
                }
            }

            return dao.insert(
                    new JenisKendaraan(0, nama));

        }, hasil -> {

            inputNama.setText("");

            muatData();
        });
    }

    private <T> void jalankan(
            Callable<T> tugas,
            Consumer<T> sukses) {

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

                    String pesan =
                            sebab instanceof IllegalArgumentException
                                    ? sebab.getMessage()
                                    : "Gagal mengakses data jenis kendaraan.";

                    informasi.setText(pesan);

                    informasi.setForeground(
                            Color.decode("#F87171"));

                    JOptionPane.showMessageDialog(
                            JenisKendaraanPanel.this,
                            pesan);
                }
            }

        }.execute();
    }

    public boolean isSibuk() {
        return sibuk;
    }

    private void setSibuk(boolean value) {

        sibuk = value;

        inputNama.setEnabled(!value);
        btnTambah.setEnabled(!value);
        btnRefresh.setEnabled(!value);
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
}

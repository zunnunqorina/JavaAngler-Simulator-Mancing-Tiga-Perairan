package gui;

import db.TangkapanDAO;
import model.Ikan;
import model.Pemain;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;

public class PanelInventori extends JPanel {
    private static final String[] KOLOM = {"No", "Ikan", "Bintang", "Berat (kg)", "Panjang (cm)", "Harga"};

    private final FrameUtama frame;
    private final TangkapanDAO dao = new TangkapanDAO();

    private final DefaultTableModel model = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JLabel labelUang = new JLabel();
    private final JLabel labelTotal = new JLabel();
    private final JComboBox<String> pilihTampilan = new JComboBox<>(new String[]{"Keranjang", "Koleksi"});
    private final JButton btnJual = new JButton("Jual Terpilih");
    private final JButton btnJualSemua = new JButton("Jual Semua");
    private final JButton btnKoleksi = new JButton("Simpan ke Koleksi");
    private final JButton btnKembali = new JButton("Kembali");

    private ArrayList<Ikan> daftar = new ArrayList<>();

    public PanelInventori(FrameUtama frame) {
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));

        JLabel judul = new JLabel("Inventori");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 20f));
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT));
        kiri.add(judul);
        kiri.add(pilihTampilan);
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(kiri, BorderLayout.WEST);
        atas.add(labelUang, BorderLayout.EAST);

        tabel.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(btnJual);
        tombol.add(btnJualSemua);
        tombol.add(btnKoleksi);
        tombol.add(btnKembali);
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(labelTotal, BorderLayout.WEST);
        bawah.add(tombol, BorderLayout.EAST);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        pilihTampilan.addActionListener(e -> muatDaftar());
        btnJual.addActionListener(e -> jual(false));
        btnJualSemua.addActionListener(e -> jual(true));
        btnKoleksi.addActionListener(e -> simpanKoleksi());
        btnKembali.addActionListener(e -> frame.tampil("lokasi"));
    }

    public void perbarui() {
        muatDaftar();
    }

    private boolean modeKeranjang() {
        return pilihTampilan.getSelectedIndex() == 0;
    }

    private String statusAktif() {
        return modeKeranjang() ? TangkapanDAO.KERANJANG : TangkapanDAO.KOLEKSI;
    }

    private void aturTombol(boolean aktif) {
        boolean bisaJual = aktif && modeKeranjang();
        pilihTampilan.setEnabled(aktif);
        btnJual.setEnabled(bisaJual);
        btnJualSemua.setEnabled(bisaJual);
        btnKoleksi.setEnabled(bisaJual);
    }

    private void muatDaftar() {
        final String status = statusAktif();
        aturTombol(false);
        frame.getExecutor().submit(() -> {
            try {
                ArrayList<Ikan> hasil = dao.daftarByStatus(frame.getPemain(), status);
                SwingUtilities.invokeLater(() -> {
                    daftar = hasil;
                    if (status.equals(TangkapanDAO.KERANJANG)) {
                        frame.getPemain().getKeranjang().isiUlang(hasil);
                    }
                    isiTabel();
                    aturTombol(true);
                });
            } catch (SQLException e) {
                SwingUtilities.invokeLater(() -> gagal("Gagal memuat data", e, false));
            }
        });
    }

    private void isiTabel() {
        model.setRowCount(0);
        int no = 1;
        int total = 0;
        for (Ikan ikan : daftar) {
            model.addRow(new Object[]{
                no++,
                ikan.getNama(),
                "*".repeat(ikan.getBintang()),
                String.format("%.2f", ikan.getBerat()),
                String.format("%.1f", ikan.getPanjang()),
                FrameUtama.rupiah(ikan.getHargaJual())
            });
            total += ikan.getHargaJual();
        }
        labelTotal.setText("  " + daftar.size() + " ikan | Nilai: " + FrameUtama.rupiah(total));
        labelUang.setText("Uang: " + FrameUtama.rupiah(frame.getPemain().getUang()) + "  ");
    }

    private void jual(boolean semua) {
        ArrayList<Ikan> dipilih = semua ? new ArrayList<>(daftar) : ambilTerpilih();
        if (dipilih.isEmpty()) {
            JOptionPane.showMessageDialog(this, semua ? "Keranjang kosong." : "Pilih ikan yang mau dijual dulu.");
            return;
        }
        int total = 0;
        for (Ikan ikan : dipilih) {
            total += ikan.getHargaJual();
        }
        int jawab = JOptionPane.showConfirmDialog(this,
            "Jual " + dipilih.size() + " ikan seharga " + FrameUtama.rupiah(total) + "?",
            "Konfirmasi Jual", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }

        aturTombol(false);
        Pemain pemain = frame.getPemain();
        frame.getExecutor().submit(() -> {
            try {
                int diterima = dao.jual(pemain, dipilih);
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Terjual! Uang bertambah " + FrameUtama.rupiah(diterima));
                    muatDaftar();
                });
            } catch (SQLException e) {
                SwingUtilities.invokeLater(() -> gagal("Penjualan dibatalkan (rollback)", e, true));
            }
        });
    }

    private void simpanKoleksi() {
        ArrayList<Ikan> dipilih = ambilTerpilih();
        if (dipilih.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih ikan yang mau disimpan ke koleksi dulu.");
            return;
        }
        aturTombol(false);
        Pemain pemain = frame.getPemain();
        frame.getExecutor().submit(() -> {
            try {
                dao.pindahKoleksi(pemain, dipilih);
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, dipilih.size() + " ikan masuk koleksi.");
                    muatDaftar();
                });
            } catch (SQLException e) {
                SwingUtilities.invokeLater(() -> gagal("Gagal menyimpan ke koleksi", e, true));
            }
        });
    }

    private ArrayList<Ikan> ambilTerpilih() {
        ArrayList<Ikan> hasil = new ArrayList<>();
        for (int baris : tabel.getSelectedRows()) {
            if (baris < daftar.size()) {
                hasil.add(daftar.get(baris));
            }
        }
        return hasil;
    }

    private void gagal(String judul, SQLException e, boolean muatUlang) {
        JOptionPane.showMessageDialog(this, judul + ":\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        if (muatUlang) {
            muatDaftar();
        } else {
            aturTombol(true);
        }
    }
}

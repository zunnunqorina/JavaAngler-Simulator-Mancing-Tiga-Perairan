package gui;

import db.IkanDAO;
import model.Lokasi;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;

public class PanelPilihLokasi extends JPanel {
    private final FrameUtama frame;
    private final JPanel daftarTombol = new JPanel(new GridLayout(0, 1, 10, 10));

    public PanelPilihLokasi(FrameUtama frame) {
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));

        JLabel judul = new JLabel("Pilih Lokasi Memancing", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));

        JButton btnKembali = new JButton("Kembali");
        btnKembali.addActionListener(e -> frame.tampil("menu"));

        JPanel tengah = new JPanel(new FlowLayout());
        tengah.add(daftarTombol);

        add(judul, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(btnKembali, BorderLayout.SOUTH);
    }

    public void perbarui() {
        frame.getExecutor().submit(() -> {
            try {
                ArrayList<Lokasi> daftar = new IkanDAO().ambilSemuaLokasi();
                SwingUtilities.invokeLater(() -> isiTombol(daftar));
            } catch (SQLException e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                    "Gagal memuat lokasi:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
            }
        });
    }

    private void isiTombol(ArrayList<Lokasi> daftar) {
        daftarTombol.removeAll();
        for (Lokasi lokasi : daftar) {
            JButton tombol = new JButton(lokasi.getNama() + "  (" + lokasi.getDaftarJenis().size() + " jenis ikan)");
            tombol.addActionListener(e -> frame.mulaiMancing(lokasi));
            daftarTombol.add(tombol);
        }
        daftarTombol.revalidate();
        daftarTombol.repaint();
    }
}

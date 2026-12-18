package gui;

import db.IkanDAO;
import model.Lokasi;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;

public class PanelPilihLokasi extends JPanel {
    private final FrameUtama frame;
    private final JPanel daftarTombol = new JPanel(new GridLayout(1, 0, 16, 0));   // satu baris, tombol besar

    public PanelPilihLokasi(FrameUtama frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel judul = new JLabel("Pilih Lokasi Memancing", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));

        daftarTombol.setBorder(BorderFactory.createEmptyBorder(60, 40, 60, 40));

        JButton btnInventori = new JButton("Inventori");
        JButton btnMenu = new JButton("Menu");
        btnInventori.addActionListener(e -> frame.tampil("inventori"));
        btnMenu.addActionListener(e -> frame.tampil("menu"));
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        bawah.add(btnInventori);
        bawah.add(btnMenu);

        add(judul, BorderLayout.NORTH);
        add(daftarTombol, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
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
            JButton tombol = new JButton(lokasi.getNama());          // hanya nama lokasi
            tombol.setFont(tombol.getFont().deriveFont(Font.BOLD, 18f));
            tombol.addActionListener(e -> frame.mulaiMancing(lokasi));
            daftarTombol.add(tombol);
        }
        daftarTombol.revalidate();
        daftarTombol.repaint();
    }
}

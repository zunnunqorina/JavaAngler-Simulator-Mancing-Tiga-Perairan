package gui;

import db.JoranDAO;
import db.PemainDAO;
import model.Joran;
import model.Lokasi;
import model.Pemain;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;

public class PanelPilihJoran extends JPanel {
    private final FrameUtama frame;
    private final JLabel labelInfo = new JLabel(" ", SwingConstants.CENTER);
    private final JPanel daftarTombol = new JPanel(new GridLayout(1, 0, 16, 0));

    public PanelPilihJoran(FrameUtama frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel judul = new JLabel("Pilih Joran", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));
        labelInfo.setFont(labelInfo.getFont().deriveFont(Font.PLAIN, 14f));

        JPanel atas = new JPanel(new GridLayout(2, 1, 0, 4));
        atas.add(judul);
        atas.add(labelInfo);

        daftarTombol.setBorder(BorderFactory.createEmptyBorder(50, 32, 50, 32));

        JButton btnKembali = new JButton("Kembali");
        btnKembali.addActionListener(e -> frame.tampil("lokasi"));
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        bawah.add(btnKembali);

        add(atas, BorderLayout.NORTH);
        add(daftarTombol, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
    }

    public void perbarui() {
        Pemain pemain = frame.getPemain();
        Lokasi lokasi = frame.getLokasiTerpilih();
        String namaLokasi = lokasi != null ? lokasi.getNama() : "-";
        String infoUang = pemain != null ? FrameUtama.rupiah(pemain.getUang()) : "Rp 0";
        labelInfo.setText("Lokasi: " + namaLokasi + "  |  Uang: " + infoUang);

        frame.getExecutor().submit(() -> {
            try {
                ArrayList<Joran> daftar = new JoranDAO().getAll();
                SwingUtilities.invokeLater(() -> isiTombol(daftar));
            } catch (SQLException e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                        "Gagal memuat joran:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
            }
        });
    }

    private void isiTombol(ArrayList<Joran> daftar) {
        daftarTombol.removeAll();
        Pemain pemain = frame.getPemain();
        for (Joran joran : daftar) {
            boolean terbuka = pemain != null && pemain.isJoranTerbuka(joran);

            String statusHtml;
            if (terbuka) {
                statusHtml = "<font color='#2E7D32'><b>Terbuka</b></font>";
            } else {
                statusHtml = "<font color='#B00020'><b>Harga Unlock: "
                        + FrameUtama.rupiah(joran.getHarga()) + "</b></font>";
            }

            String teks = String.format(
                    "<html><center>"
                            + "<div style='font-size:16px;font-weight:bold;margin-bottom:8px;'>%s</div>"
                            + "<div style='font-size:11px;'>Level: %d<br>Kekuatan: %d<br>Ketahanan: %d<br>Hoki: %d</div>"
                            + "<div style='font-size:11px;margin-top:12px;'>%s</div>"
                            + "</center></html>",
                    joran.getNama(), joran.getLevel(), joran.getKekuatan(),
                    joran.getKetahanan(), joran.getHoki(), statusHtml);

            JButton tombol = new JButton(teks);
            tombol.addActionListener(e -> pilihAtauBeli(joran, terbuka));
            daftarTombol.add(tombol);
        }
        daftarTombol.revalidate();
        daftarTombol.repaint();
    }

    private void pilihAtauBeli(Joran joran, boolean terbuka) {
        Pemain pemain = frame.getPemain();
        if (pemain == null) {
            return;
        }
        if (!terbuka) {
            if (pemain.getUang() < joran.getHarga()) {
                JOptionPane.showMessageDialog(this,
                        "Uang tidak cukup untuk membuka " + joran.getNama() + ".\n"
                                + "Harga unlock: " + FrameUtama.rupiah(joran.getHarga()) + "\n"
                                + "Uang Anda: " + FrameUtama.rupiah(pemain.getUang()),
                        "Uang Tidak Cukup", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int jawab = JOptionPane.showConfirmDialog(this,
                    "Buka joran " + joran.getNama() + " seharga "
                            + FrameUtama.rupiah(joran.getHarga()) + "?",
                    "Konfirmasi Unlock Joran", JOptionPane.YES_NO_OPTION);
            if (jawab != JOptionPane.YES_OPTION) {
                return;
            }
        }

        aturTombol(false);
        frame.getExecutor().submit(() -> {
            try {
                PemainDAO dao = new PemainDAO();
                if (terbuka) {
                    dao.pilihJoran(pemain, joran);
                } else {
                    dao.beliDanPilihJoran(pemain, joran);
                }
                SwingUtilities.invokeLater(() -> {
                    aturTombol(true);
                    frame.tampil("umpan");
                });
            } catch (SQLException e) {
                SwingUtilities.invokeLater(() -> {
                    aturTombol(true);
                    JOptionPane.showMessageDialog(this,
                            "Gagal memproses joran:\n" + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    perbarui();
                });
            }
        });
    }

    private void aturTombol(boolean aktif) {
        for (Component c : daftarTombol.getComponents()) {
            c.setEnabled(aktif);
        }
    }
}

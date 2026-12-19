package gui;

import db.PemainDAO;
import db.UmpanDAO;
import model.Lokasi;
import model.Pemain;
import model.Umpan;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;

public class PanelPilihUmpan extends JPanel {
    private final FrameUtama frame;
    private final JLabel labelInfo = new JLabel(" ", SwingConstants.CENTER);
    private final JPanel daftarTombol = new JPanel(new GridLayout(1, 0, 16, 0));

    public PanelPilihUmpan(FrameUtama frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel judul = new JLabel("Pilih Umpan", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));
        labelInfo.setFont(labelInfo.getFont().deriveFont(Font.PLAIN, 14f));

        JPanel atas = new JPanel(new GridLayout(2, 1, 0, 4));
        atas.add(judul);
        atas.add(labelInfo);

        daftarTombol.setBorder(BorderFactory.createEmptyBorder(50, 32, 50, 32));

        JButton btnKembali = new JButton("Kembali");
        btnKembali.addActionListener(e -> frame.tampil("joran"));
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
        String namaJoran = (pemain != null && pemain.getJoran() != null)
                           ? pemain.getJoran().getNama() : "-";
        String infoUang = pemain != null ? FrameUtama.rupiah(pemain.getUang()) : "Rp 0";
        labelInfo.setText("Lokasi: " + namaLokasi + "  |  Joran: " + namaJoran + "  |  Uang: " + infoUang);

        frame.getExecutor().submit(() -> {
            try {
                ArrayList<Umpan> daftar = new UmpanDAO().getAll();
                SwingUtilities.invokeLater(() -> isiTombol(daftar));
            } catch (SQLException e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                    "Gagal memuat umpan:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
            }
        });
    }

    private void isiTombol(ArrayList<Umpan> daftar) {
        daftarTombol.removeAll();
        Pemain pemain = frame.getPemain();
        for (Umpan umpan : daftar) {
            boolean terbuka = pemain != null && pemain.isUmpanTerbuka(umpan);
            
            String statusHtml;
            if (terbuka) {
                statusHtml = "<font color='#2E7D32'><b>Terbuka</b></font>";
            } else {
                statusHtml = "<font color='#B00020'><b>Harga Unlock: "
                             + FrameUtama.rupiah(umpan.getHarga()) + "</b></font>";
            }

            String teks = String.format(
                "<html><center>"
                + "<div style='font-size:16px;font-weight:bold;margin-bottom:8px;'>%s</div>"
                + "<div style='font-size:11px;'>Kecepatan Gigit: x%.1f<br>Bonus Bintang: +%d</div>"
                + "<div style='font-size:11px;margin-top:12px;'>%s</div>"
                + "</center></html>",
                umpan.getNama(), umpan.getKecepatanGigit(), umpan.getBonusBintang(), statusHtml);

            JButton tombol = new JButton(teks);
            tombol.addActionListener(e -> pilihAtauBeli(umpan, terbuka));
            daftarTombol.add(tombol);
        }
        daftarTombol.revalidate();
        daftarTombol.repaint();
    }

    private void pilihAtauBeli(Umpan umpan, boolean terbuka) {
        Pemain pemain = frame.getPemain();
        if (pemain == null) {
            return;
        }
        if (!terbuka) {
            if (pemain.getUang() < umpan.getHarga()) {
                JOptionPane.showMessageDialog(this,
                    "Uang tidak cukup untuk membuka " + umpan.getNama() + ".\n"
                    + "Harga unlock: " + FrameUtama.rupiah(umpan.getHarga()) + "\n"
                    + "Uang Anda: " + FrameUtama.rupiah(pemain.getUang()),
                    "Uang Tidak Cukup", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int jawab = JOptionPane.showConfirmDialog(this,
                "Buka umpan " + umpan.getNama() + " seharga "
                + FrameUtama.rupiah(umpan.getHarga()) + "?",
                "Konfirmasi Unlock Umpan", JOptionPane.YES_NO_OPTION);
            if (jawab != JOptionPane.YES_OPTION) {
                return;
            }
        }

        aturTombol(false);
        frame.getExecutor().submit(() -> {
            try {
                PemainDAO dao = new PemainDAO();
                if (terbuka) {
                    dao.pilihUmpan(pemain, umpan);
                } else {
                    dao.beliDanPilihUmpan(pemain, umpan);
                }
                SwingUtilities.invokeLater(() -> {
                    aturTombol(true);
                    Lokasi lokasi = frame.getLokasiTerpilih();
                    if (lokasi != null) {
                        frame.mulaiMancing(lokasi);
                    } else {
                        frame.tampil("lokasi");
                    }
                });
            } catch (SQLException e) {
                SwingUtilities.invokeLater(() -> {
                    aturTombol(true);
                    JOptionPane.showMessageDialog(this,
                        "Gagal memproses umpan:\n" + e.getMessage(),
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

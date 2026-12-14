package gui;

import db.TangkapanDAO;
import model.Ikan;
import model.Lokasi;
import model.Pemain;
import model.PenuhException;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class PanelMancing extends JPanel {
    private final FrameUtama frame;
    private Lokasi lokasi;
    private final JLabel judul = new JLabel("", SwingConstants.CENTER);
    private final JTextArea info = new JTextArea();
    private final JButton btnTangkap = new JButton("Tangkap Ikan (uji)");

    public PanelMancing(FrameUtama frame) {
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));

        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));
        info.setEditable(false);
        info.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

        JButton btnInventori = new JButton("Inventori");
        JButton btnLokasi = new JButton("Ganti Lokasi");
        btnTangkap.addActionListener(e -> tangkap());
        btnInventori.addActionListener(e -> frame.tampil("inventori"));
        btnLokasi.addActionListener(e -> frame.tampil("lokasi"));

        JPanel bawah = new JPanel(new FlowLayout());
        bawah.add(btnTangkap);
        bawah.add(btnInventori);
        bawah.add(btnLokasi);

        add(judul, BorderLayout.NORTH);
        add(new JScrollPane(info), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
    }

    public void mulai(Lokasi lokasi) {
        this.lokasi = lokasi;
        judul.setText("Lokasi: " + lokasi.getNama());
        info.setText("Tekan \"Tangkap Ikan (uji)\".\n"
                   + "Mancing real-time (thread) dibuat bagian E.");
        btnTangkap.setEnabled(true);
    }

    private void tangkap() {
        Pemain pemain = frame.getPemain();
        if (pemain.getKeranjang().isPenuh()) {
            JOptionPane.showMessageDialog(this, "Keranjang penuh. Jual atau simpan ikan di Inventori dulu.");
            return;
        }
        Ikan ikan = lokasi.munculkanIkan(pemain.getJoran(), pemain.getUmpan());  // polimorfisme
        btnTangkap.setEnabled(false);
        frame.getExecutor().submit(() -> {
            try {
                new TangkapanDAO().simpan(ikan, pemain);
                SwingUtilities.invokeLater(() -> {
                    try {
                        pemain.getKeranjang().tambah(ikan);
                    } catch (PenuhException e) {
                        JOptionPane.showMessageDialog(this, e.getMessage());
                    }
                    tampilkan(ikan);
                    btnTangkap.setEnabled(true);
                });
            } catch (SQLException e) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Gagal menyimpan ikan:\n" + e.getMessage());
                    btnTangkap.setEnabled(true);
                });
            }
        });
    }

    private void tampilkan(Ikan ikan) {
        StringBuilder sb = new StringBuilder();
        sb.append("Ikan       : ").append(ikan.getNama()).append('\n');
        sb.append("Kelas      : ").append(ikan.getClass().getSimpleName()).append('\n');
        sb.append("Bintang    : ").append(ikan.getBintang()).append('\n');
        sb.append("Berat      : ").append(ikan.getBerat()).append(" kg\n");
        sb.append("Panjang    : ").append(ikan.getPanjang()).append(" cm\n");
        sb.append("Harga jual : ").append(FrameUtama.rupiah(ikan.getHargaJual())).append('\n');
        sb.append("Poin       : ").append(ikan.hitungPoin()).append('\n');
        sb.append("Pola tarik : ");
        for (int i = 0; i < 8; i++) {
            sb.append(ikan.kekuatanTarik()).append(' ');   // beda tiap perairan
        }
        sb.append("\n\nKeranjang  : ").append(frame.getPemain().getKeranjang().ukuran())
          .append('/').append(model.Keranjang.MAX_KERANJANG);
        info.setText(sb.toString());
    }
}

package gui;

import javax.swing.*;
import java.awt.*;

public class PanelMenu extends JPanel {
    private final FrameUtama frame;
    private final JLabel labelPemain = new JLabel("", SwingConstants.CENTER);

    public PanelMenu(FrameUtama frame) {
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));

        JLabel judul = new JLabel("javaAngler", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 32f));

        JPanel atas = new JPanel(new GridLayout(2, 1));
        atas.add(judul);
        atas.add(labelPemain);

        JButton btnLokasi = new JButton("Pilih Lokasi");
        JButton btnInventori = new JButton("Inventori");
        JButton btnKeluar = new JButton("Keluar");
        btnLokasi.addActionListener(e -> frame.tampil("lokasi"));
        btnInventori.addActionListener(e -> frame.tampil("inventori"));
        btnKeluar.addActionListener(e -> frame.keluar());

        JPanel tombol = new JPanel(new GridLayout(3, 1, 10, 10));
        tombol.add(btnLokasi);
        tombol.add(btnInventori);
        tombol.add(btnKeluar);

        JPanel tengah = new JPanel(new FlowLayout());
        tengah.add(tombol);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
    }

    public void perbarui() {
        labelPemain.setText(frame.getPemain().getNama() + " | Uang: "
                            + FrameUtama.rupiah(frame.getPemain().getUang()));
    }
}

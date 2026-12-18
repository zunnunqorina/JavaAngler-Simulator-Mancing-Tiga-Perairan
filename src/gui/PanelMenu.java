package gui;

import db.PemainDAO;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class PanelMenu extends JPanel {
    private static final Dimension UKURAN_TOMBOL = new Dimension(260, 44);
    
    private final FrameUtama frame;
    private final JLabel labelPemain = new JLabel(" ", SwingConstants.CENTER);
    private final JPanel tombol = new JPanel(new GridLayout(0, 1, 0, 12));

    private final JButton btnPlay = new JButton("Play");
    private final JButton btnLanjut = new JButton("Lanjut");
    private final JButton btnBaru = new JButton("New Game");
    private final JButton btnKeluar = new JButton("Exit");

    public PanelMenu(FrameUtama frame) {
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(40, 20, 40, 20));

        JLabel judul = new JLabel("javaAngler", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 36f));
        JPanel atas = new JPanel(new GridLayout(2, 1, 0, 6));
        atas.add(judul);
        atas.add(labelPemain);

        for (JButton b : new JButton[]{btnPlay, btnLanjut, btnBaru, btnKeluar}) {
            b.setPreferredSize(UKURAN_TOMBOL);
        }
        btnPlay.addActionListener(e -> frame.tampil("setup"));
        btnLanjut.addActionListener(e -> frame.tampil("lokasi"));
        btnBaru.addActionListener(e -> newGame());
        btnKeluar.addActionListener(e -> frame.keluar());

        JPanel tengah = new JPanel(new GridBagLayout());   // menaruh tombol di tengah layar
        tengah.add(tombol);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
    }

    /** Dipanggil FrameUtama tiap layar menu ditampilkan. */
    public void perbarui() {
        boolean adaSave = frame.getPemain() != null;
        tombol.removeAll();
        if (adaSave) {
            labelPemain.setText(frame.getPemain().getNama() + " | Uang: "
                                + FrameUtama.rupiah(frame.getPemain().getUang()));
            tombol.add(btnLanjut);
            tombol.add(btnBaru);
        } else {
            labelPemain.setText(" ");
            tombol.add(btnPlay);
        }
        tombol.add(btnKeluar);
        tombol.revalidate();
        tombol.repaint();
    }

    private void newGame() {
        int jawab = JOptionPane.showConfirmDialog(this,
            "Semua progres (pemain, ikan, uang) akan dihapus.\nMulai game baru?",
            "New Game", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        btnBaru.setEnabled(false);
        frame.getExecutor().submit(() -> {
            try {
                new PemainDAO().hapusSemua();
                SwingUtilities.invokeLater(() -> {
                    btnBaru.setEnabled(true);
                    frame.setPemain(null);
                    frame.tampil("setup");
                });
            } catch (SQLException e) {
                SwingUtilities.invokeLater(() -> {
                    btnBaru.setEnabled(true);
                    JOptionPane.showMessageDialog(this, "Gagal menghapus data:\n" + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        });
    }
}

package gui;

import db.TangkapanDAO;
import game.MancingListener;
import game.SesiMancing;
import model.Ikan;
import model.Keranjang;
import model.Lokasi;
import model.Pemain;
import model.PenuhException;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.sql.SQLException;

public class PanelMancing extends JPanel implements MancingListener {
    private final FrameUtama frame;
    private SesiMancing sesi;
    private boolean spasiTertahan = false;

    private final JLabel judul = new JLabel("", SwingConstants.CENTER);
    private final JLabel status = new JLabel(" ", SwingConstants.CENTER);
    private final JProgressBar barTarikan = new JProgressBar(0, 100);
    private final JProgressBar barBenang = new JProgressBar(0, 100);
    private final JTextArea info = new JTextArea();
    private final JButton btnLempar = new JButton("Lempar Kail");
    private final JButton btnInventori = new JButton("Inventori");
    private final JButton btnLokasi = new JButton("Ganti Lokasi");
    private final JButton btnTarik = new JButton("Tarik");

    public PanelMancing(FrameUtama frame) {
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));

        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));
        status.setFont(status.getFont().deriveFont(Font.BOLD, 15f));

        barTarikan.setStringPainted(true);
        barTarikan.setBorder(BorderFactory.createTitledBorder("Tarikan"));
        barBenang.setStringPainted(true);
        barBenang.setBorder(BorderFactory.createTitledBorder("Ketahanan benang"));

        info.setEditable(false);
        info.setFocusable(false);
        info.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

        // Tombol tidak boleh mengambil fokus, kalau tidak Spasi akan "menekan" tombol itu
        btnLempar.setFocusable(false);
        btnInventori.setFocusable(false);
        btnLokasi.setFocusable(false);
        btnTarik.setFocusable(false);
        btnTarik.setEnabled(false);
        btnTarik.addActionListener(e -> {
            if (sesi != null) {sesi.tarik(); }
        });
        btnLempar.addActionListener(e -> lempar());
        btnInventori.addActionListener(e -> pergi("inventori"));
        btnLokasi.addActionListener(e -> pergi("lokasi"));

        JPanel atas = new JPanel(new GridLayout(2, 1));
        atas.add(judul);
        atas.add(status);

        JPanel bar = new JPanel(new GridLayout(2, 1, 0, 5));
        bar.add(barTarikan);
        bar.add(barBenang);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        tombol.add(btnLempar);
        tombol.add(btnInventori);
        tombol.add(btnLokasi);
        tombol.add(btnTarik);

        // Susunan: status di atas, area hasil di tengah, bar dan tombol di bawah
        JPanel bawah = new JPanel(new BorderLayout(0, 8));
        bawah.add(bar, BorderLayout.NORTH);
        bawah.add(tombol, BorderLayout.SOUTH);

        setBorder(BorderFactory.createEmptyBorder(12, 40, 12, 40));
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(info), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        pasangKeyBinding();
    }

    private void pasangKeyBinding() {
        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, false), "spasiTekan");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, true), "spasiLepas");
        am.put("spasiTekan", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!spasiTertahan) {
                    spasiTertahan = true;
                    if (sesi != null) {
                        sesi.tarik();
                    }
                }
            }
        });
        am.put("spasiLepas", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                spasiTertahan = false;
            }
        });
    }

    // Dipanggil FrameUtama.mulaiMancing(lokasi) tiap pemain memilih lokasi.
    public void mulai(Lokasi lokasi) {
        if (sesi != null) {
            sesi.batal();
        }
        this.sesi = new SesiMancing(lokasi, frame.getPemain(), this);
        judul.setText("Lokasi: " + lokasi.getNama());
        resetTampilan();
    }

    private void resetTampilan() {
        status.setText("Tekan \"Lempar Kail\" untuk mulai.");
        barTarikan.setValue(0);
        barBenang.setValue(100);
        info.setText("");
        btnLempar.setEnabled(true);
        btnTarik.setEnabled(false);
        spasiTertahan = false;
    }

    private void lempar() {
        if (sesi == null) {
            return;
        }
        if (frame.getPemain().getKeranjang().isPenuh()) {
            JOptionPane.showMessageDialog(this,
                "Keranjang penuh. Jual atau simpan ikan di Inventori dulu.");
            return;
        }
        btnLempar.setEnabled(false);      
        info.setText("");
        sesi.lempar();
    }

    // Pindah layar
    private void pergi(String layar) {
        if (sesi != null) {
            sesi.batal();                
        }
        resetTampilan();
        frame.tampil(layar);
    }

    // ------------------------------------------------------------------
    // MancingListener (semua dipanggil di EDT)
    // ------------------------------------------------------------------

    @Override
    public void onMenunggu() {
        status.setText("Menunggu sambaran...");
        barTarikan.setValue(0);
        barBenang.setValue(100);
    }

    @Override
    public void onIkanMenyambar(Ikan ikan) {
        status.setText("IKAN MENYAMBAR! Tekan Spasi atau Tarik berulang kali!");
        btnTarik.setEnabled(true);
    }

    @Override
    public void onProgresTarikan(int persen) {
        barTarikan.setValue(persen);
    }

    @Override
    public void onProgresBenang(int persen) {
        barBenang.setValue(persen);
    }

    @Override
    public void onIkanLepas(Ikan ikan) {
        status.setText("Ikan lepas... coba lempar lagi.");
        btnLempar.setEnabled(true);
        btnTarik.setEnabled(false);
    }

    @Override
    public void onBenangPutus(Ikan ikan) {
        status.setText("Benang putus! Joranmu kurang kuat untuk ikan ini.");
        btnLempar.setEnabled(true);
        btnTarik.setEnabled(false);
    }

    @Override
    public void onIkanTertangkap(Ikan ikan) {
        btnTarik.setEnabled(false);
        status.setText("Tertangkap! Menyimpan...");
        Pemain pemain = frame.getPemain();
        // Akses database di thread terpisah (executor milik FrameUtama), hasilnya kembali lewat invokeLater
        frame.getExecutor().submit(() -> {
            try {
                new TangkapanDAO().simpan(ikan, pemain);
                SwingUtilities.invokeLater(() -> {
                    try {
                        pemain.getKeranjang().tambah(ikan);
                    } catch (PenuhException e) {
                        JOptionPane.showMessageDialog(this, e.getMessage());
                    }
                    status.setText("Tertangkap: " + ikan.getNama() + "!");
                    tampilkan(ikan);
                    btnLempar.setEnabled(true);
                });
            } catch (SQLException e) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Gagal menyimpan ikan:\n" + e.getMessage());
                    status.setText("Gagal menyimpan ikan.");
                    btnLempar.setEnabled(true);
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
        sb.append("Poin       : ").append(ikan.hitungPoin()).append('\n');   // polimorfisme
        sb.append("\nKeranjang  : ").append(frame.getPemain().getKeranjang().ukuran())
          .append('/').append(Keranjang.MAX_KERANJANG);
        info.setText(sb.toString());
    }
}
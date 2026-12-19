package gui;

import db.PemainDAO;
import model.Lokasi;
import model.Pemain;

import javax.swing.*;
import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class FrameUtama extends JFrame {
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private Pemain pemain;
    private Lokasi lokasiTerpilih;

    private final PanelMenu panelMenu;
    private final PanelPilihLokasi panelLokasi;
    private final PanelPilihJoran panelJoran;
    private final PanelPilihUmpan panelUmpan;
    private final PanelMancing panelMancing;
    private final PanelSetup panelSetup;
    private final PanelInventori panelInventori;

    public FrameUtama() {
        super("javaAngler");
        muatPemain();

        panelMenu = new PanelMenu(this);
        panelLokasi = new PanelPilihLokasi(this);
        panelJoran = new PanelPilihJoran(this);
        panelUmpan = new PanelPilihUmpan(this);
        panelMancing = new PanelMancing(this);
        panelSetup = new PanelSetup(this);
        panelInventori = new PanelInventori(this);

        isi.add(panelMenu, "menu");
        isi.add(panelLokasi, "lokasi");
        isi.add(panelJoran, "joran");
        isi.add(panelUmpan, "umpan");
        isi.add(panelMancing, "mancing");
        isi.add(panelSetup, "setup");
        isi.add(panelInventori, "inventori");
        add(isi);

        setSize(960, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                keluar();
            }
        });
        tampil("menu");
    }

    private void muatPemain() {
        try {
            PemainDAO dao = new PemainDAO();
            pemain = dao.ambilTerakhir();      // null = belum ada save, menu menampilkan Play
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Gagal terhubung ke database:\n" + e.getMessage()
                + "\n\nPastikan MySQL menyala dan sql/schema.sql sudah dijalankan.",
                "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    public void tampil(String nama) {
        if (nama.equals("menu")) panelMenu.perbarui();
        else if (nama.equals("lokasi")) panelLokasi.perbarui();
        else if (nama.equals("joran")) panelJoran.perbarui();
        else if (nama.equals("umpan")) panelUmpan.perbarui();
        else if (nama.equals("inventori")) panelInventori.perbarui();
        else if (nama.equals("setup")) panelSetup.perbarui();
        kartu.show(isi, nama);
    }

    public void pilihLokasi(Lokasi lokasi) {
        this.lokasiTerpilih = lokasi;
        tampil("joran");
    }

    public void mulaiMancing(Lokasi lokasi) {
        this.lokasiTerpilih = lokasi;
        panelMancing.mulai(lokasi);
        tampil("mancing");
    }

    public Lokasi getLokasiTerpilih() { return lokasiTerpilih; }
    public Pemain getPemain() { return pemain; }
    public void setPemain(Pemain pemain) { this.pemain = pemain; }
    public ExecutorService getExecutor() { return executor; }

    public void keluar() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(3, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        dispose();
        System.exit(0);
    }

    public static String rupiah(int nilai) {
        return "Rp " + String.format(Locale.GERMANY, "%,d", nilai);
    }
}

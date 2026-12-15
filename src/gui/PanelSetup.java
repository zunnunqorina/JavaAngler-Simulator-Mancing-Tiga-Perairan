package gui;

import db.JoranDAO;
import db.PemainDAO;
import db.UmpanDAO;
import model.Joran;
import model.Pemain;
import model.Umpan;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Enumeration;

/**
 * Setup awal pemain baru: isi nama, pilih joran, pilih umpan.
 */
public class PanelSetup extends JPanel {
    public static final int MAX_NAMA = 20;
    private static final String DATA = "data";
    
    private final FrameUtama frame;

    private final JTextField fieldNama = new JTextField(MAX_NAMA);
    private final JLabel labelHitung = new JLabel("0/" + MAX_NAMA);
    private final JPanel panelJoran = new JPanel(new GridLayout(0, 1, 0, 4));
    private final JPanel panelUmpan = new JPanel(new GridLayout(0, 1, 0, 4));
    private final JLabel labelError = new JLabel(" ");
    private final JButton btnMulai = new JButton("Mulai Bermain");
    private final JButton btnKembali = new JButton("Kembali");

    private ButtonGroup grupJoran = new ButtonGroup();
    private ButtonGroup grupUmpan = new ButtonGroup();

    public PanelSetup(FrameUtama frame) {
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel judul = new JLabel("Pemain Baru", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));

        // Nama: dibatasi 20 karakter 
        ((AbstractDocument) fieldNama.getDocument()).setDocumentFilter(new BatasPanjang(MAX_NAMA));
        fieldNama.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { perbaruiHitung(); }
            @Override public void removeUpdate(DocumentEvent e) { perbaruiHitung(); }
            @Override public void changedUpdate(DocumentEvent e) { perbaruiHitung(); }
        });
        fieldNama.addActionListener(e -> mulai());     // Enter = Mulai

        JPanel barisNama = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barisNama.setBorder(BorderFactory.createTitledBorder("Nama pemain"));
        barisNama.add(fieldNama);
        barisNama.add(labelHitung);

        panelJoran.setBorder(BorderFactory.createTitledBorder("Pilih joran"));
        panelUmpan.setBorder(BorderFactory.createTitledBorder("Pilih umpan"));

        labelError.setForeground(new Color(0xB00020));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(barisNama);
        form.add(Box.createVerticalStrut(8));
        form.add(panelJoran);
        form.add(Box.createVerticalStrut(8));
        form.add(panelUmpan);
        form.add(Box.createVerticalStrut(8));
        form.add(labelError);

        btnMulai.addActionListener(e -> mulai());
        btnKembali.addActionListener(e -> frame.tampil("menu"));
        JPanel bawah = new JPanel(new FlowLayout());
        bawah.add(btnMulai);
        bawah.add(btnKembali);

        add(judul, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
    }

    public void perbarui() {
        fieldNama.setText("");
        labelError.setText(" ");
        btnMulai.setEnabled(false);          // aktif lagi setelah data selesai dimuat
        frame.getExecutor().submit(() -> {
            try {
                ArrayList<Joran> joran = new JoranDAO().getAll();
                ArrayList<Umpan> umpan = new UmpanDAO().getAll();
                SwingUtilities.invokeLater(() -> isiPilihan(joran, umpan));
            } catch (SQLException e) {
                SwingUtilities.invokeLater(() ->
                    tampilError("Gagal memuat joran dan umpan: " + e.getMessage()));
            }
        });
    }

    private void isiPilihan(ArrayList<Joran> daftarJoran, ArrayList<Umpan> daftarUmpan) {
        panelJoran.removeAll();
        panelUmpan.removeAll();
        grupJoran = new ButtonGroup();       // grup baru: tidak ada yang terpilih
        grupUmpan = new ButtonGroup();

        for (Joran j : daftarJoran) {
            JRadioButton r = new JRadioButton(String.format(
                "%s  (Level %d | Kekuatan %d | Ketahanan %d | Hoki %d)",
                j.getNama(), j.getLevel(), j.getKekuatan(), j.getKetahanan(), j.getHoki()));
            r.putClientProperty(DATA, j);
            grupJoran.add(r);
            panelJoran.add(r);
        }
        for (Umpan u : daftarUmpan) {
            JRadioButton r = new JRadioButton(String.format(
                "%s  (Kecepatan gigit x%.1f | Bonus bintang +%d)",
                u.getNama(), u.getKecepatanGigit(), u.getBonusBintang()));
            r.putClientProperty(DATA, u);
            grupUmpan.add(r);
            panelUmpan.add(r);
        }
        panelJoran.revalidate();
        panelJoran.repaint();
        panelUmpan.revalidate();
        panelUmpan.repaint();
        btnMulai.setEnabled(!daftarJoran.isEmpty() && !daftarUmpan.isEmpty());
        if (daftarJoran.isEmpty() || daftarUmpan.isEmpty()) {
            tampilError("Data joran atau umpan kosong. Jalankan sql/schema.sql.");
        }
    }

    // ------------------------------------------------------------------
    // Validasi dan simpan
    // ------------------------------------------------------------------

    static String validasiNama(String teks) {
        String nama = teks == null ? "" : teks.trim();
        if (nama.isEmpty()) {
            return "Nama tidak boleh kosong.";
        }
        if (nama.length() > MAX_NAMA) {
            return "Nama maksimal " + MAX_NAMA + " karakter.";
        }
        return null;
    }

    private void mulai() {
        if (!btnMulai.isEnabled()) {
            return;                           // sedang menyimpan atau data belum dimuat
        }
        String galat = validasiNama(fieldNama.getText());
        if (galat != null) {
            tampilError(galat);
            fieldNama.requestFocusInWindow();
            return;
        }
        Joran joran = (Joran) pilihan(grupJoran);
        if (joran == null) {
            tampilError("Pilih salah satu joran.");
            return;
        }
        Umpan umpan = (Umpan) pilihan(grupUmpan);
        if (umpan == null) {
            tampilError("Pilih salah satu umpan.");
            return;
        }

        String nama = fieldNama.getText().trim();
        btnMulai.setEnabled(false);           // cegah klik ganda
        labelError.setForeground(Color.DARK_GRAY);
        labelError.setText("Menyimpan...");
        frame.getExecutor().submit(() -> {
            try {
                Pemain pemain = new Pemain(0, nama, 0, joran, umpan);
                new PemainDAO().simpan(pemain);    // mengisi id dari database
                SwingUtilities.invokeLater(() -> {
                    frame.setPemain(pemain);
                    frame.tampil("lokasi");
                });
            } catch (SQLException e) {
                SwingUtilities.invokeLater(() -> {
                    tampilError("Gagal menyimpan pemain: " + e.getMessage());
                    btnMulai.setEnabled(true);
                });
            }
        });
    }

    private Object pilihan(ButtonGroup grup) {
        Enumeration<AbstractButton> semua = grup.getElements();
        while (semua.hasMoreElements()) {
            AbstractButton b = semua.nextElement();
            if (b.isSelected()) {
                return b.getClientProperty(DATA);
            }
        }
        return null;
    }

    private void tampilError(String pesan) {
        labelError.setForeground(new Color(0xB00020));
        labelError.setText(pesan);
    }

    private void perbaruiHitung() {
        labelHitung.setText(fieldNama.getText().length() + "/" + MAX_NAMA);
    }

    /** Membatasi panjang teks, juga saat paste. */
    static class BatasPanjang extends DocumentFilter {
        private final int maks;

        BatasPanjang(int maks) {
            this.maks = maks;
        }

        @Override
        public void insertString(FilterBypass fb, int offset, String teks, AttributeSet attr)
                throws BadLocationException {
            if (teks == null) {
                return;
            }
            int sisa = maks - fb.getDocument().getLength();
            if (sisa <= 0) {
                return;
            }
            super.insertString(fb, offset, teks.length() > sisa ? teks.substring(0, sisa) : teks, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int panjang, String teks, AttributeSet attr)
                throws BadLocationException {
            if (teks == null) {
                teks = "";
            }
            int sisa = maks - (fb.getDocument().getLength() - panjang);
            if (teks.length() > sisa) {
                teks = teks.substring(0, Math.max(0, sisa));
            }
            super.replace(fb, offset, panjang, teks, attr);
        }
    }
}
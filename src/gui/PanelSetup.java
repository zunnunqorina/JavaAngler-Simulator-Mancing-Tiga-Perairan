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

/**
 * Setup awal pemain baru: buat nama lalu langsung pilih lokasi.
 */
public class PanelSetup extends JPanel {
    public static final int MAX_NAMA = 20;

    private final FrameUtama frame;

    private final JTextField fieldNama = new JTextField(MAX_NAMA);
    private final JLabel labelHitung = new JLabel("0/" + MAX_NAMA);
    private final JLabel labelError = new JLabel(" ", SwingConstants.CENTER);
    private final JButton btnMulai = new JButton("Lanjut");
    private final JButton btnKembali = new JButton("Kembali");

    public PanelSetup(FrameUtama frame) {
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 20));

        JLabel judul = new JLabel("Pemain Baru", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 24f));

        // Nama: dibatasi 20 karakter
        ((AbstractDocument) fieldNama.getDocument()).setDocumentFilter(new BatasPanjang(MAX_NAMA));
        fieldNama.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { perbaruiHitung(); }
            @Override public void removeUpdate(DocumentEvent e) { perbaruiHitung(); }
            @Override public void changedUpdate(DocumentEvent e) { perbaruiHitung(); }
        });
        fieldNama.addActionListener(e -> mulai());     // Enter = Lanjut

        JPanel barisNama = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        barisNama.setBorder(BorderFactory.createTitledBorder("Nama pemain"));
        barisNama.add(fieldNama);
        barisNama.add(labelHitung);

        labelError.setForeground(new Color(0xB00020));

        JPanel kotak = new JPanel(new GridBagLayout());
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        barisNama.setAlignmentX(Component.CENTER_ALIGNMENT);
        labelError.setAlignmentX(Component.CENTER_ALIGNMENT);
        form.add(barisNama);
        form.add(Box.createVerticalStrut(10));
        form.add(labelError);
        kotak.add(form);

        btnMulai.addActionListener(e -> mulai());
        btnKembali.addActionListener(e -> frame.tampil("menu"));
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        bawah.add(btnMulai);
        bawah.add(btnKembali);

        add(judul, BorderLayout.NORTH);
        add(kotak, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
    }

    public void perbarui() {
        fieldNama.setText("");
        labelError.setText(" ");
        btnMulai.setEnabled(true);
        SwingUtilities.invokeLater(fieldNama::requestFocusInWindow);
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
            return;                           // sedang menyimpan
        }
        String galat = validasiNama(fieldNama.getText());
        if (galat != null) {
            tampilError(galat);
            fieldNama.requestFocusInWindow();
            return;
        }

        String nama = fieldNama.getText().trim();
        btnMulai.setEnabled(false);           // cegah klik ganda
        labelError.setForeground(Color.DARK_GRAY);
        labelError.setText("Menyimpan...");
        frame.getExecutor().submit(() -> {
            try {
                Joran joranAwal = new JoranDAO().getDefault();
                Umpan umpanAwal = new UmpanDAO().getDefault();
                if (joranAwal == null || umpanAwal == null) {
                    SwingUtilities.invokeLater(() -> {
                        tampilError("Data joran atau umpan kosong. Jalankan sql/schema.sql.");
                        btnMulai.setEnabled(true);
                    });
                    return;
                }
                Pemain pemain = new Pemain(0, nama, 0, joranAwal, umpanAwal);
                new PemainDAO().simpan(pemain);    // mengisi id dari database & unlock item awal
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
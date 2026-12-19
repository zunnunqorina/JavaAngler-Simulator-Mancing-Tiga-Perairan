package gui;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class TombolIkan extends JButton {
    public static final int LEBAR = 384, TINGGI = 146;                 // ukuran gambar dasar
    private static final double TEKS_X = 210, TEKS_Y = 75, TEKS_LEBAR = 196;   // area teks pada gambar dasar
    private static final Color NAVY = new Color(0x1C2A38);
    private static final String DIR = "assets/tombol/hd/";

    private static BufferedImage normal, hover, ditekan, nonaktif;
    private static boolean sudahMuat = false;
    private static Font fontDasar = new Font(Font.SANS_SERIF, Font.BOLD, 12);

    private final double skala;

    public TombolIkan(String teks) {
        this(teks, 0.7);
    }

    public TombolIkan(String teks, double skala) {
        super(teks);
        this.skala = skala;
        muat();
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);                                       // agar hover terdeteksi
        setMargin(new Insets(0, 0, 0, 0));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static synchronized void muat() {
        if (sudahMuat) {
            return;
        }
        sudahMuat = true;
        normal = baca("normal");
        hover = baca("hover");
        ditekan = baca("pressed");
        nonaktif = baca("disabled");
        try {
            File ttf = new File("assets/font/FredokaOne-Regular.ttf");
            if (ttf.exists()) {
                fontDasar = Font.createFont(Font.TRUETYPE_FONT, ttf);
            }
        } catch (Exception e) {
            // pakai font bawaan
        }
    }

    private static BufferedImage baca(String keadaan) {
        try {
            return ImageIO.read(new File(DIR + "tombol_" + keadaan + ".png"));
        } catch (IOException e) {
            return null;                                                // tanpa gambar: dilukis cadangan di paintComponent
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension((int) Math.round(LEBAR * skala), (int) Math.round(TINGGI * skala));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        boolean aktif = isEnabled();
        boolean tekan = aktif && getModel().isArmed() && getModel().isPressed();
        boolean sorot = aktif && getModel().isRollover();
        BufferedImage img = !aktif ? nonaktif : tekan ? ditekan : sorot ? hover : normal;

        double s = Math.min(getWidth() / (double) LEBAR, getHeight() / (double) TINGGI);
        double ox = (getWidth() - LEBAR * s) / 2, oy = (getHeight() - TINGGI * s) / 2;
        if (img != null) {
            g.drawImage(img, (int) Math.round(ox), (int) Math.round(oy), (int) Math.round(LEBAR * s), (int) Math.round(TINGGI * s), null);
        } else {
            g.setColor(aktif ? new Color(0xEE8B2B) : Color.GRAY);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 40, 40);
        }

        String teks = getText();
        if (teks != null && !teks.isEmpty()) {
            float ukuran = (float) (30 * s);
            g.setFont(fontDasar.deriveFont(Font.PLAIN, ukuran));
            FontMetrics fm = g.getFontMetrics();
            double maks = TEKS_LEBAR * s;
            if (fm.stringWidth(teks) > maks) {                           // teks panjang: kecilkan agar muat di badan ikan
                ukuran *= (float) (maks / fm.stringWidth(teks));
                g.setFont(fontDasar.deriveFont(Font.PLAIN, ukuran));
                fm = g.getFontMetrics();
            }
            double cx = ox + TEKS_X * s;
            double cy = oy + TEKS_Y * s + (tekan ? 5 * s : 0);           // teks ikut turun saat ditekan
            int tx = (int) Math.round(cx - fm.stringWidth(teks) / 2.0);
            int ty = (int) Math.round(cy - fm.getHeight() / 2.0 + fm.getAscent());
            int r = Math.max(1, (int) Math.round(2.2 * s));
            g.setColor(aktif ? NAVY : new Color(0x55616E));
            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -r; dy <= r; dy++) {
                    if (dx != 0 || dy != 0) {
                        g.drawString(teks, tx + dx, ty + dy);
                    }
                }
            }
            g.setColor(aktif ? new Color(0xFFF7DC) : new Color(0xE6EAEE));
            g.drawString(teks, tx, ty);
        }
        g.dispose();
    }
}

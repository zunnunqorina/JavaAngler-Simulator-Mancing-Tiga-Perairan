package model;

import java.util.Random;

/**
 * Kelas induk semua ikan (abstract class).
 * Subclass: IkanSungai, IkanDanau, IkanLaut -> beda poin dan pola tarikan.
 */
public abstract class Ikan implements DapatDijual {
    private static final Random ACAK = new Random();

    private int idAkuarium;          // 0 = belum disimpan ke database
    private final JenisIkan jenis;
    private final double berat;      // kg
    private final double panjang;    // cm

    /** Ikan baru hasil tangkapan: berat dan panjang diacak dalam kisaran jenisnya. */
    protected Ikan(JenisIkan jenis) {
        this(0, jenis,
             acakDalam(jenis.getBeratMin(), jenis.getBeratMax()),
             acakDalam(jenis.getPanjangMin(), jenis.getPanjangMax()));
    }

    /** Ikan yang dibaca dari database (ukuran sudah tetap). */
    protected Ikan(int idAkuarium, JenisIkan jenis, double berat, double panjang) {
        this.idAkuarium = idAkuarium;
        this.jenis = jenis;
        this.berat = berat;
        this.panjang = panjang;
    }

    private static double acakDalam(double min, double max) {
        double hasil = min + ACAK.nextDouble() * (max - min);
        return Math.round(hasil * 100) / 100.0;
    }

    public int getIdAkuarium() { return idAkuarium; }
    public void setIdAkuarium(int idAkuarium) { this.idAkuarium = idAkuarium; }
    public JenisIkan getJenis() { return jenis; }
    public String getNama() { return jenis.getNamaIkan(); }
    public int getBintang() { return jenis.getBintang(); }
    public double getBerat() { return berat; }
    public double getPanjang() { return panjang; }

    /** harga = harga_dasar (per kg) x berat */
    @Override
    public int getHargaJual() {
        return (int) Math.round(jenis.getHargaDasar() * berat);
    }

    /** Kekuatan tarik dasar, sama untuk semua perairan. */
    protected int kekuatanDasar() {
        return getBintang() * 2;
    }

    /** Poin skor kalau ikan ini tertangkap (beda tiap perairan). */
    public abstract int hitungPoin();

    /** Kekuatan tarik saat ini; dipanggil tiap tick oleh ThreadTarikan (beda tiap perairan). */
    public abstract int kekuatanTarik();

    @Override
    public String toString() {
        return getNama() + " (" + berat + " kg)";
    }
}

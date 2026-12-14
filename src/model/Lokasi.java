package model;

import java.util.ArrayList;
import java.util.Random;

public class Lokasi {
    private static final Random ACAK = new Random();

    private final int id;
    private final String nama;
    private ArrayList<JenisIkan> daftarJenis = new ArrayList<>();

    public Lokasi(int id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public ArrayList<JenisIkan> getDaftarJenis() { return daftarJenis; }
    public void setDaftarJenis(ArrayList<JenisIkan> daftarJenis) { this.daftarJenis = daftarJenis; }

    public String getPathLatar() {
        return "assets/lokasi/" + nama.toLowerCase() + ".png";
    }

    public int getWaktuTungguMin() {
        if (nama.equals("Danau")) return 1500;
        if (nama.equals("Laut")) return 2000;
        return 1000;
    }

    /** Batas atas waktu tunggu sambaran (ms). */
    public int getWaktuTungguMax() {
        if (nama.equals("Danau")) return 3500;
        if (nama.equals("Laut")) return 4000;
        return 3000;
    }

    public Ikan munculkanIkan(Joran joran, Umpan umpan) {
        if (daftarJenis.isEmpty()) {
            throw new IllegalStateException("Lokasi " + nama + " belum punya jenis ikan");
        }
        int percobaan = 1 + joran.getHoki() / 2 + umpan.getBonusBintang();
        JenisIkan terbaik = null;
        for (int i = 0; i < percobaan; i++) {
            JenisIkan calon = pilihBerbobot();
            if (terbaik == null || calon.getBintang() > terbaik.getBintang()) {
                terbaik = calon;
            }
        }
        return buatIkan(terbaik);
    }

    private JenisIkan pilihBerbobot() {
        int total = 0;
        for (JenisIkan j : daftarJenis) {
            total += bobot(j);
        }
        int sisa = ACAK.nextInt(total);
        for (JenisIkan j : daftarJenis) {
            sisa -= bobot(j);
            if (sisa < 0) {
                return j;
            }
        }
        return daftarJenis.get(daftarJenis.size() - 1);
    }

    private int bobot(JenisIkan j) {
        return Math.max(1, 6 - j.getBintang());
    }

    public Ikan buatIkan(JenisIkan jenis) {
        if (nama.equals("Sungai")) return new IkanSungai(jenis);
        if (nama.equals("Danau")) return new IkanDanau(jenis);
        if (nama.equals("Laut")) return new IkanLaut(jenis);
        throw new IllegalArgumentException("Lokasi tidak dikenal: " + nama);
    }

    public Ikan buatIkan(int idAkuarium, JenisIkan jenis, double berat, double panjang) {
        if (nama.equals("Sungai")) return new IkanSungai(idAkuarium, jenis, berat, panjang);
        if (nama.equals("Danau")) return new IkanDanau(idAkuarium, jenis, berat, panjang);
        if (nama.equals("Laut")) return new IkanLaut(idAkuarium, jenis, berat, panjang);
        throw new IllegalArgumentException("Lokasi tidak dikenal: " + nama);
    }

    @Override
    public String toString() {
        return nama;
    }
}

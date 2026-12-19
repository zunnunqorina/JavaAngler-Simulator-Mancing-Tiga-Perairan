package model;

public class Joran {
    private final int id;
    private final String nama;
    private final int level, kekuatan, ketahanan, hoki, harga;

    public Joran(int id, String nama, int level, int kekuatan, int ketahanan, int hoki, int harga) {
        this.id = id;
        this.nama = nama;
        this.level = level;
        this.kekuatan = kekuatan;
        this.ketahanan = ketahanan;
        this.hoki = hoki;
        this.harga = harga;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public int getLevel() { return level; }
    public int getKekuatan() { return kekuatan; }
    public int getKetahanan() { return ketahanan; }
    public int getHoki() { return hoki; }
    public int getHarga() { return harga; }

    @Override
    public String toString() { return nama; }
}

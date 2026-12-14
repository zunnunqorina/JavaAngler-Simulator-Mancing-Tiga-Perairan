package model;

public class Joran {
    private final int id;
    private final String nama;
    private final int level, kekuatan, ketahanan, hoki;

    public Joran(int id, String nama, int level, int kekuatan, int ketahanan, int hoki) {
        this.id = id;
        this.nama = nama;
        this.level = level;
        this.kekuatan = kekuatan;
        this.ketahanan = ketahanan;
        this.hoki = hoki;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public int getLevel() { return level; }
    public int getKekuatan() { return kekuatan; }
    public int getKetahanan() { return ketahanan; }
    public int getHoki() { return hoki; }

    @Override
    public String toString() { return nama; }
}

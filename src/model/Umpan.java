package model;

public class Umpan {
    private final int id;
    private final String nama;
    private final double kecepatanGigit;
    private final int bonusBintang;
    private final int harga;

    public Umpan(int id, String nama, double kecepatanGigit, int bonusBintang, int harga) {
        this.id = id;
        this.nama = nama;
        this.kecepatanGigit = kecepatanGigit;
        this.bonusBintang = bonusBintang;
        this.harga = harga;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public double getKecepatanGigit() { return kecepatanGigit; }
    public int getBonusBintang() { return bonusBintang; }
    public int getHarga() { return harga; }

    @Override
    public String toString() { return nama; }
}

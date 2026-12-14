package model;

public class JenisIkan {
    private final int id;
    private final int idLokasi;
    private final String namaIkan;
    private final int bintang;
    private final double beratMin, beratMax;
    private final double panjangMin, panjangMax;
    private final int hargaDasar;   // rupiah per kg

    public JenisIkan(int id, int idLokasi, String namaIkan, int bintang,
                     double beratMin, double beratMax,
                     double panjangMin, double panjangMax, int hargaDasar) {
        this.id = id;
        this.idLokasi = idLokasi;
        this.namaIkan = namaIkan;
        this.bintang = bintang;
        this.beratMin = beratMin;
        this.beratMax = beratMax;
        this.panjangMin = panjangMin;
        this.panjangMax = panjangMax;
        this.hargaDasar = hargaDasar;
    }

    public int getId() { return id; }
    public int getIdLokasi() { return idLokasi; }
    public String getNamaIkan() { return namaIkan; }
    public int getBintang() { return bintang; }
    public double getBeratMin() { return beratMin; }
    public double getBeratMax() { return beratMax; }
    public double getPanjangMin() { return panjangMin; }
    public double getPanjangMax() { return panjangMax; }
    public int getHargaDasar() { return hargaDasar; }
}

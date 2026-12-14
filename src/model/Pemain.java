package model;

public class Pemain {
    private int id;
    private String nama;
    private int uang;
    private Joran joran;
    private Umpan umpan;
    private final Keranjang keranjang = new Keranjang();

    public Pemain(int id, String nama, int uang, Joran joran, Umpan umpan) {
        this.id = id;
        this.nama = nama;
        this.uang = uang;
        this.joran = joran;
        this.umpan = umpan;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public Joran getJoran() { return joran; }
    public Umpan getUmpan() { return umpan; }
    public void pilihJoran(Joran joran) { this.joran = joran; }
    public void pilihUmpan(Umpan umpan) { this.umpan = umpan; }
    public Keranjang getKeranjang() { return keranjang; }

    public synchronized int getUang() {
        return uang;
    }

    public synchronized void tambahUang(int jumlah) {
        uang += jumlah;
    }
}

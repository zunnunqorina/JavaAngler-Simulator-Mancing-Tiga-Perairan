package model;

import java.util.HashSet;
import java.util.Set;

public class Pemain {
    private int id;
    private String nama;
    private int uang;
    private Joran joran;
    private Umpan umpan;
    private final Keranjang keranjang = new Keranjang();
    private final Set<Integer> joranTerbuka = new HashSet<>();
    private final Set<Integer> umpanTerbuka = new HashSet<>();

    public Pemain(int id, String nama, int uang, Joran joran, Umpan umpan) {
        this.id = id;
        this.nama = nama;
        this.uang = uang;
        this.joran = joran;
        this.umpan = umpan;
        if (joran != null) joranTerbuka.add(joran.getId());
        if (umpan != null) umpanTerbuka.add(umpan.getId());
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public Joran getJoran() { return joran; }
    public Umpan getUmpan() { return umpan; }
    public void pilihJoran(Joran joran) {
        this.joran = joran;
        if (joran != null) joranTerbuka.add(joran.getId());
    }
    public void pilihUmpan(Umpan umpan) {
        this.umpan = umpan;
        if (umpan != null) umpanTerbuka.add(umpan.getId());
    }
    public Keranjang getKeranjang() { return keranjang; }

    public boolean isJoranTerbuka(Joran j) {
        return j != null && (j.getHarga() <= 0 || joranTerbuka.contains(j.getId()));
    }

    public boolean isUmpanTerbuka(Umpan u) {
        return u != null && (u.getHarga() <= 0 || umpanTerbuka.contains(u.getId()));
    }

    public void bukaJoran(int idJoran) { joranTerbuka.add(idJoran); }
    public void bukaUmpan(int idUmpan) { umpanTerbuka.add(idUmpan); }
    public void setJoranTerbuka(Set<Integer> ids) {
        joranTerbuka.clear();
        if (ids != null) joranTerbuka.addAll(ids);
    }
    public void setUmpanTerbuka(Set<Integer> ids) {
        umpanTerbuka.clear();
        if (ids != null) umpanTerbuka.addAll(ids);
    }

    public synchronized int getUang() {
        return uang;
    }

    public synchronized void tambahUang(int jumlah) {
        uang += jumlah;
    }

    public synchronized void kurangiUang(int jumlah) {
        uang -= jumlah;
    }
}

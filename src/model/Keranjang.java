package model;

import java.util.ArrayList;
import java.util.List;

public class Keranjang {
    public static final int MAX_KERANJANG = 5;

    private final ArrayList<Ikan> isi = new ArrayList<>();

    public void tambah(Ikan ikan) throws PenuhException {
        if (isPenuh()) {
            throw new PenuhException("Keranjang penuh (maks " + MAX_KERANJANG + " ikan)");
        }
        isi.add(ikan);
    }

    public Ikan buang(int index) {
        return isi.remove(index);
    }

    public boolean isPenuh() {
        return isi.size() >= MAX_KERANJANG;
    }

    public int ukuran() {
        return isi.size();
    }

    public ArrayList<Ikan> getIsi() {
        return new ArrayList<>(isi);
    }

    public void isiUlang(List<Ikan> daftar) {
        isi.clear();
        isi.addAll(daftar);
    }
}

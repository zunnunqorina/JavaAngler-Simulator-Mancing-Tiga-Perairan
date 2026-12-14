package model;

public class IkanSungai extends Ikan {

    public IkanSungai(JenisIkan jenis) {
        super(jenis);
    }

    public IkanSungai(int idAkuarium, JenisIkan jenis, double berat, double panjang) {
        super(idAkuarium, jenis, berat, panjang);
    }

    @Override
    public int hitungPoin() {
        return getBintang() * 10 + (int) getBerat();
    }

    @Override
    public int kekuatanTarik() {
        return kekuatanDasar();          // selalu sama
    }
}

package model;

/** Ikan danau: tarikan bergelombang (3 tick biasa, 3 tick lebih kuat, bergantian). */
public class IkanDanau extends Ikan {
    private int tarikanKe = 0;

    public IkanDanau(JenisIkan jenis) {
        super(jenis);
    }

    public IkanDanau(int idAkuarium, JenisIkan jenis, double berat, double panjang) {
        super(idAkuarium, jenis, berat, panjang);
    }

    @Override
    public int hitungPoin() {
        return getBintang() * 15 + (int) getBerat();
    }

    @Override
    public int kekuatanTarik() {
        int fase = (tarikanKe / 3) % 2;  // 0 = biasa, 1 = kuat
        tarikanKe++;
        return kekuatanDasar() + fase * 2;
    }
}

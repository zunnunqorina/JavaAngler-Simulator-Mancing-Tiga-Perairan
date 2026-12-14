package model;

import java.util.Random;

/** Ikan laut: paling kuat, kadang menyentak tiba-tiba. */
public class IkanLaut extends Ikan {
    private final Random acak = new Random();

    public IkanLaut(JenisIkan jenis) {
        super(jenis);
    }

    public IkanLaut(int idAkuarium, JenisIkan jenis, double berat, double panjang) {
        super(idAkuarium, jenis, berat, panjang);
    }

    @Override
    public int hitungPoin() {
        return getBintang() * 25 + (int) (getBerat() * 2);
    }

    @Override
    public int kekuatanTarik() {
        int kuat = kekuatanDasar() + 1;      // dasar lebih kuat dari sungai/danau
        if (acak.nextInt(100) < 15) {        // 15% peluang menyentak
            kuat += 3;
        }
        return kuat;
    }
}

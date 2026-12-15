package game;

import model.Ikan;

public interface MancingListener {

    /** menunggu sambaran. */
    void onMenunggu();

    /** Ikan menyambar, harus mulai menekan Spasi. */
    void onIkanMenyambar(Ikan ikan);

    /** Progres bar tarikan, 0-100. */
    void onProgresTarikan(int persen);

    /** Bar penuh: ikan tertangkap. */
    void onIkanTertangkap(Ikan ikan);

    /** Bar kosong: ikan lepas. */
    void onIkanLepas(Ikan ikan);

    /** Benang putus (hanya terjadi bila bintang ikan di atas level joran). */
    default void onBenangPutus(Ikan ikan) {
        onIkanLepas(ikan);
    }

    /** Sisa ketahanan benang, 0-100. */
    default void onProgresBenang(int persen) {
    }
}

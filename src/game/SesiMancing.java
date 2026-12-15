package game;

import model.Ikan;
import model.Joran;
import model.Lokasi;
import model.Pemain;
import model.Umpan;

import javax.swing.SwingUtilities;
import java.util.Random;

/**
 * Satu sesi mancing di satu lokasi: lempar -> menunggu -> sambar -> tarik -> hasil.
 */
public class SesiMancing {
    public static final int BAR_MAX = 100;
    public static final int BAR_AWAL = 30;
    public static final int PER_SPASI = 8;        // kenaikan bar tiap Spasi
    public static final int TICK_MS = 100;

    /** Benang berkurang tiap N tick. 1 = tiap tick */
    public static final int KURANG_BENANG_SETIAP_N_TICK = 1;

    private enum Status { IDLE, MENUNGGU, MENARIK }
    private enum Hasil { TERTANGKAP, LEPAS, PUTUS }

    private final Lokasi lokasi;
    private final Pemain pemain;
    private final MancingListener listener;
    private final Random acak = new Random();

    private Status status = Status.IDLE;
    private volatile int generasi = 0;    // naik tiap lempar() dan batal()
    private Ikan ikan;
    private int bar;
    private int benang;
    private int benangMaks;
    private int tickKe;
    private Thread threadMenunggu;
    private Thread threadTarikan;

    public SesiMancing(Lokasi lokasi, Pemain pemain, MancingListener listener) {
        this.lokasi = lokasi;
        this.pemain = pemain;
        this.listener = listener;
    }

    /** Lempar kail. Diabaikan bila sesi sedang berjalan */
    public synchronized void lempar() {
        if (status != Status.IDLE) {
            return;
        }
        Joran joran = pemain.getJoran();
        Umpan umpan = pemain.getUmpan();
        Ikan baru = lokasi.munculkanIkan(joran, umpan);   //IkanSungai/Danau/Laut
        int gen = ++generasi;
        ikan = baru;
        status = Status.MENUNGGU;
        threadMenunggu = new ThreadMenunggu(this, gen, hitungWaktuTunggu(umpan));
        threadMenunggu.start();
        kirim(gen, listener::onMenunggu);
    }

    /** tiap Spasi ditekan. */
    public synchronized void tarik() {
        if (status != Status.MENARIK) {
            return;
        }
        bar = Math.min(BAR_MAX, bar + PER_SPASI);
        if (bar >= BAR_MAX) {
            selesai(generasi, Hasil.TERTANGKAP);
        } else {
            laporProgres(generasi);
        }
    }

    /** Dipanggil saat pemain pulang atau pindah layar.*/
    public synchronized void batal() {
        generasi++;                       
        status = Status.IDLE;
        hentikanThread();
    }

    public synchronized boolean isBerjalan() {
        return status != Status.IDLE;
    }

    // Dipanggil oleh kedua thread 

    void ikanMenyambar(int gen) {
        synchronized (this) {
            if (gen != generasi || status != Status.MENUNGGU) {
                return;
            }
            status = Status.MENARIK;
            bar = BAR_AWAL;
            benangMaks = Math.max(1, pemain.getJoran().getKetahanan());
            benang = benangMaks;
            tickKe = 0;
            threadTarikan = new ThreadTarikan(this, gen);
            threadTarikan.start();
            final Ikan target = ikan;
            kirim(gen, () -> listener.onIkanMenyambar(target));
            laporProgres(gen);
        }
    }

    /** return true bila sesi masih berlanjut. */
    boolean tick(int gen) {
        synchronized (this) {
            if (gen != generasi || status != Status.MENARIK) {
                return false;
            }
            Joran joran = pemain.getJoran();
            int bintang = ikan.getBintang();

            // bar turun: max(1, kekuatan tarik ikan - kekuatan joran)
            bar -= Math.max(1, ikan.kekuatanTarik() - joran.getKekuatan());

            // benang hanya aus bila bintang ikan di atas level joran
            tickKe++;
            if (bintang > joran.getLevel() && tickKe % KURANG_BENANG_SETIAP_N_TICK == 0) {
                benang -= (bintang - joran.getLevel());
            }

            if (benang <= 0) {
                selesai(gen, Hasil.PUTUS);
                return false;
            }
            if (bar <= 0) {
                selesai(gen, Hasil.LEPAS);
                return false;
            }
            laporProgres(gen);
            return true;
        }
    }

    // Internal (synchronized)

    private void selesai(int gen, Hasil hasil) {
        status = Status.IDLE;
        hentikanThread();
        final Ikan target = ikan;
        laporProgres(gen);
        switch (hasil) {
            case TERTANGKAP:
                kirim(gen, () -> listener.onIkanTertangkap(target));
                break;
            case LEPAS:
                kirim(gen, () -> listener.onIkanLepas(target));
                break;
            default:
                kirim(gen, () -> listener.onBenangPutus(target));
                break;
        }
    }

    private void laporProgres(int gen) {
        final int persenBar = Math.max(0, Math.min(100, bar * 100 / BAR_MAX));
        final int persenBenang = Math.max(0, Math.min(100, benang * 100 / Math.max(1, benangMaks)));
        kirim(gen, () -> {
            listener.onProgresTarikan(persenBar);
            listener.onProgresBenang(persenBenang);
        });
    }

    private void hentikanThread() {
        if (threadMenunggu != null) {
            threadMenunggu.interrupt();
            threadMenunggu = null;
        }
        if (threadTarikan != null) {
            threadTarikan.interrupt();
            threadTarikan = null;
        }
    }

    /** Waktu tunggu acak di tiap lokasi(umpan bagus = lebih cepat). */
    private long hitungWaktuTunggu(Umpan umpan) {
        int min = lokasi.getWaktuTungguMin();
        int max = Math.max(min, lokasi.getWaktuTungguMax());
        double dasar = min + acak.nextInt(max - min + 1);
        return (long) (dasar / Math.max(0.1, umpan.getKecepatanGigit()));
    }

    private void kirim(int gen, Runnable aksi) {
        SwingUtilities.invokeLater(() -> {
            if (gen == generasi) {
                aksi.run();
            }
        });
    }
}
package game;

/**
 * Thread 1: memberi tahu sesi jika ikan menyambar.
 * Berhenti bila di-interrupt (sesi dibatalkan).
 */
public class ThreadMenunggu extends Thread {
    private final SesiMancing sesi;
    private final int generasi;
    private final long lamaMs;

    ThreadMenunggu(SesiMancing sesi, int generasi, long lamaMs) {
        super("thread-menunggu");
        setDaemon(true);                 // tidak menahan aplikasi saat ditutup
        this.sesi = sesi;
        this.generasi = generasi;
        this.lamaMs = lamaMs;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(lamaMs);
            sesi.ikanMenyambar(generasi);
        } catch (InterruptedException e) {
            // sesi dibatalkan
        }
    }
} 

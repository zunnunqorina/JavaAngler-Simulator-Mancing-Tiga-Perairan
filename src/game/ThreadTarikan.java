package game;

/**
 * Thread 2: untuk menurunkan bar tarikan dan mengurangi ketahanan benang.
 */
public class ThreadTarikan extends Thread {
    private final SesiMancing sesi;
    private final int generasi;

    ThreadTarikan(SesiMancing sesi, int generasi) {
        super("thread-tarikan");
        setDaemon(true);
        this.sesi = sesi;       
        this.generasi = generasi;
    }

    @Override
    public void run() {
        try {
            while (!isInterrupted()) {
                Thread.sleep(SesiMancing.TICK_MS);
                if (!sesi.tick(generasi)) {
                    break;               // sesi sudah selesai
                }
            }
        } catch (InterruptedException e) {
            // sesi dibatalkan
        }
    }
}
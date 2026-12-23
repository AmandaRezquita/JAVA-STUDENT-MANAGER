import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

public final class DbTask {
    private static final long DEMO_DELAY_MS = 900;

    private static final ExecutorService DB_THREAD = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "db-thread");
        t.setDaemon(true);
        return t;
    });

    @FunctionalInterface
    public interface Job<T> {
        T run() throws Exception;
    }

    private DbTask() { }

    public static <T> void run(Job<T> job, Consumer<T> onSuccess, Consumer<Exception> onError) {
        DB_THREAD.execute(() -> {
            try {
                Thread.sleep(DEMO_DELAY_MS);
                T result = job.run();
                SwingUtilities.invokeLater(() -> onSuccess.accept(result));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> onError.accept(e));
            }
        });
    }
}

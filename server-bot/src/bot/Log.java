package bot;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Writes to bot.log next to the jar (rolled over at 5 MB) and to the console. */
public final class Log {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static File file;

    private Log() {}

    static void init(File dir) {
        file = new File(dir, "bot.log");
        if (file.length() > 5_000_000) {
            File old = new File(dir, "bot.old.log");
            old.delete();
            file.renameTo(old);
        }
    }

    public static void info(String msg) { write("INFO", msg); }

    public static void warn(String msg) { write("WARN", msg); }

    private static synchronized void write(String level, String msg) {
        String line = "[" + LocalDateTime.now().format(TIME) + "] [" + level + "] " + msg;
        System.out.println(line);
        if (file == null) return;
        try (PrintWriter w = new PrintWriter(new FileWriter(file, true))) {
            w.println(line);
        } catch (IOException ignored) {
        }
    }
}

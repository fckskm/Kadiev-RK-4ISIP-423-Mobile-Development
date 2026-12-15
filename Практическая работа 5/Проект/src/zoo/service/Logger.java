package zoo.service;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/** Журнал действий: хранит записи в массиве и дописывает их в файл log.txt. */
public class Logger {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String fileName;
    private String[] records = new String[16];
    private int count;

    public Logger(String fileName) {
        this.fileName = fileName;
    }

    public void log(String message) {
        String line = LocalDateTime.now().format(FORMAT) + "  " + message;
        if (count == records.length) {
            records = Arrays.copyOf(records, records.length * 2);
        }
        records[count++] = line;
        // Ошибка записи в журнал не должна ронять программу
        try (PrintWriter out = new PrintWriter(new FileWriter(fileName, true))) {
            out.println(line);
        } catch (IOException e) {
            System.err.println("Не удалось записать в журнал: " + e.getMessage());
        }
    }

    public int size() {
        return count;
    }

    /** Последние n записей журнала. */
    public String[] last(int n) {
        int from = Math.max(0, count - n);
        return Arrays.copyOfRange(records, from, count);
    }
}

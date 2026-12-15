package zoo;

import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.Scanner;
import zoo.service.DemoData;
import zoo.service.Logger;
import zoo.service.Zoo;
import zoo.ui.ConsoleUi;

/** Точка входа: только запуск приложения. */
public class Main {
    public static void main(String[] args) {
        try {
            System.setOut(new PrintStream(System.out, true, "UTF-8"));
            System.setErr(new PrintStream(System.err, true, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
            // UTF-8 поддерживается всегда; оставляем стандартную кодировку
        }
        Logger logger = new Logger("log.txt");
        Zoo zoo = new Zoo(logger);
        DemoData.fill(zoo);
        logger.log("Программа запущена, загружены демонстрационные данные");
        ConsoleUi ui = new ConsoleUi(zoo, new Scanner(System.in, "UTF-8"));
        ui.run();
    }
}

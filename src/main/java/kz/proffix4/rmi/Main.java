package kz.proffix4.rmi;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Главная точка входа для кнопки Run / F6 в NetBeans.
 * Режимы работы:
 *   без аргументов – демонстрация (запуск сервера -> запросы клиента -> остановка);
 *   --server       – запуск только сервера;
 *   --client       – запуск только клиента.
 */
public class Main {

    public static void main(String[] args) {
        // Включаем UTF-8 для корректного вывода кириллицы в консоли NetBeans на JDK 17
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        if (args.length > 0 && "--server".equalsIgnoreCase(args[0])) {
            RmiServer.main(new String[0]);
            return;
        }
        if (args.length > 0 && "--client".equalsIgnoreCase(args[0])) {
            RmiClient.main(new String[0]);
            return;
        }

        // Синхронно поднимаем сервер, сразу делаем клиентские вызовы и чисто освобождаем ресурсы
        System.out.println("Запуск демонстрации Java RMI (порт " + IRemoteService.PORT + ")...");
        try (RmiServer server = RmiServer.start(IRemoteService.PORT)) {
            RmiClient.runDemo(RmiClient.HOST, IRemoteService.PORT, true);
            server.awaitStop();
            System.out.println("RMI-сервер корректно остановлен.");
        } catch (Exception e) {
            System.err.println("Ошибка RMI: " + e.getMessage());
        }
    }
}

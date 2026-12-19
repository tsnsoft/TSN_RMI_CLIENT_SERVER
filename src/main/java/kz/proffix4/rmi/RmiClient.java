package kz.proffix4.rmi;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Клиент Java RMI: подключается к реестру, получает ссылку на удалённый объект и вызывает его методы.
 */
public class RmiClient {

    /** Адрес сервера по умолчанию. */
    public static final String HOST = "localhost";

    /**
     * Выполняет серию демонстрационных удалённых вызовов к серверу RMI.
     */
    public static void runDemo(String host, int port, boolean stopServerAfter) throws Exception {
        // Получаем доступ к реестру RMI на указанном хосте и порту
        Registry registry = LocateRegistry.getRegistry(host, port);
        // Находим удалённый объект (заглушку) по имени службы
        IRemoteService service = (IRemoteService) registry.lookup(IRemoteService.SERVICE_NAME);

        // Вызываем удалённый метод getData, передавая сериализуемые объекты Person
        System.out.println(service.getData(new Person("John", 23)));
        System.out.println(service.getData(new Person("Jan", 18)));
        System.out.println(service.getData(new Person("Hans", 24)));
        System.out.println(service.getData(new Person("Bill", 31)));

        // При необходимости отправляем серверу команду остановки
        if (stopServerAfter) {
            service.stopServer();
        }
    }

    /**
     * Отдельный запуск только клиента (Run File в NetBeans).
     */
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        String host = (args.length > 0) ? args[0] : HOST;
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : IRemoteService.PORT;
        try {
            runDemo(host, port, true);
        } catch (Exception e) {
            System.err.println("Ошибка RMI-клиента: " + e.getMessage());
        }
    }
}

package kz.proffix4.rmi;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.ServerSocket;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import org.junit.jupiter.api.Test;

/**
 * Интеграционный тест JUnit 5: проверяет реальный обмен данными между RMI-сервером и клиентом.
 */
class RmiTest {

    @Test
    void exchangesPersonOverRealRmiRegistry() throws Exception {
        // Выделяем свободный TCP-порт, чтобы тест не конфликтовал с запущенными службами
        int port;
        try (ServerSocket s = new ServerSocket(0)) {
            port = s.getLocalPort();
        }
        // Запускаем сервер, вызываем удалённый метод и проверяем корректную остановку
        try (RmiServer server = RmiServer.start(port)) {
            Registry registry = LocateRegistry.getRegistry("localhost", port);
            IRemoteService service = (IRemoteService) registry.lookup(IRemoteService.SERVICE_NAME);

            String response = service.getData(new Person("John", 23));
            assertTrue(response.startsWith("Hello, John (age=23) from "));

            service.stopServer();
            server.awaitStop();
        }
    }
}

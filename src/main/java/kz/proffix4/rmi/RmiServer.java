package kz.proffix4.rmi;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.rmi.AlreadyBoundException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.ServerNotActiveException;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.CountDownLatch;

/**
 * Реализация и запуск RMI-сервера.
 * Реализует AutoCloseable, чтобы корректно освобождать порт без System.exit(0).
 */
public class RmiServer implements IRemoteService, AutoCloseable {

    // Защёлка для ожидания команды остановки сервера от клиента
    private final CountDownLatch stopLatch = new CountDownLatch(1);
    private Registry registry;

    /**
     * Удалённый метод: формирует ответ с данными персоны и IP-адресом клиента.
     */
    @Override
    public String getData(Person person) {
        String host;
        try {
            host = UnicastRemoteObject.getClientHost();
        } catch (ServerNotActiveException e) {
            host = "local";
        }
        return "Hello, " + person + " from " + host;
    }

    /**
     * Удалённый метод остановки сервера: снимает блокировку ожидания в awaitStop().
     */
    @Override
    public void stopServer() {
        stopLatch.countDown();
    }

    /**
     * Создаёт реестр RMI на указанном порту, экспортирует объект и регистрирует его под именем SERVICE_NAME.
     */
    public static RmiServer start(int port) throws RemoteException, AlreadyBoundException {
        RmiServer server = new RmiServer();
        server.registry = LocateRegistry.createRegistry(port);
        IRemoteService stub = (IRemoteService) UnicastRemoteObject.exportObject(server, 0);
        server.registry.bind(SERVICE_NAME, stub);
        return server;
    }

    /**
     * Приостанавливает текущий поток, пока клиент не вызовет stopServer().
     */
    public void awaitStop() throws InterruptedException {
        stopLatch.await();
    }

    /**
     * Снимает объект и реестр с экспорта, чтобы JVM завершилась чисто.
     */
    @Override
    public void close() {
        if (registry != null) {
            try {
                registry.unbind(SERVICE_NAME);
            } catch (RemoteException | NotBoundException ignored) {
            }
            try {
                UnicastRemoteObject.unexportObject(this, true);
            } catch (RemoteException ignored) {
            }
            try {
                UnicastRemoteObject.unexportObject(registry, true);
            } catch (RemoteException ignored) {
            }
        }
    }

    /**
     * Отдельный запуск только сервера (Run File в NetBeans).
     */
    public static void main(String[] args) {
        // Включаем UTF-8 для кириллицы в консоли NetBeans на JDK 17
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        int port = (args.length > 0) ? Integer.parseInt(args[0]) : PORT;
        System.out.println("Запуск RMI-сервера на порту " + port + "...");
        try (RmiServer server = RmiServer.start(port)) {
            System.out.println("Сервер готов. Ожидание клиента...");
            server.awaitStop();
            System.out.println("RMI-сервер остановлен.");
        } catch (Exception e) {
            System.err.println("Ошибка RMI-сервера: " + e.getMessage());
        }
    }
}

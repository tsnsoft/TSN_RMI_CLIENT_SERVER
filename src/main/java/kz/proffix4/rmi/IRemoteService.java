package kz.proffix4.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Удалённый интерфейс RMI: описывает методы, которые клиент может вызывать на сервере.
 */
public interface IRemoteService extends Remote {

    /** Уникальное имя удалённого объекта в реестре RMI. */
    String SERVICE_NAME = "egov/person";
    /** TCP-порт реестра RMI. */
    int PORT = 1101;

    /** Принимает объект Person от клиента и возвращает строку-приветствие. */
    String getData(Person data) throws RemoteException;

    /** Команда корректной остановки RMI-сервера. */
    void stopServer() throws RemoteException;
}

# TSN_RMI_CLIENT_SERVER

Простой клиент-серверный учебный проект на **Java RMI** (**Apache Maven**, **JDK 17 / 21 / 25 LTS**, **JUnit 5**).

> Прежняя версия проекта (NetBeans Ant) сохранена в теге [`v1-ant`](../../tree/v1-ant).

## Скриншот

![Запуск клиент-серверного примера Java RMI](screenshot.png)

## Структура проекта (`kz.proffix4.rmi`)

- `Person.java` – сериализуемая модель для передачи по сети.
- `IRemoteService.java` – удалённый интерфейс (`SERVICE_NAME = "egov/person"`, `PORT = 1101`).
- `RmiServer.java` – сервер RMI (`AutoCloseable` + `CountDownLatch`, корректное завершение без `System.exit`).
- `RmiClient.java` – клиент RMI.
- `Main.java` – единая точка входа для **Run / F6** (демо-цикл, либо режимы `--server` и `--client`).

## Запуск

В **Apache NetBeans** откройте проект через `pom.xml` и нажмите **Run (F6)**, либо используйте команды:

```bash
mvn clean test
mvn exec:java
# Раздельный запуск сервера и клиента:
mvn exec:java -Dexec.args="--server"
mvn exec:java -Dexec.args="--client"
```

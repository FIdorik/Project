# Демонстрация контрольной работы №3

Зайцев Федор Сергеевич, ЭПБО-02-25.
В работу включены тестирование (практическая №4) и контейнеризация (№5).

## Подготовка

Откройте Docker Desktop. Дождитесь сообщения о работающем Docker Engine.
В Docker Desktop должны использоваться Linux-контейнеры.
Откройте Git Bash и перейдите в каталог проекта:

```bash
cd /d/Project/submission/elevator-simulator
docker version
```

В `docker version` должны присутствовать разделы Client и Server.
Если есть ошибка соединения с сервером, контейнеры пока недоступны.
После первоначальной установки Windows может потребоваться перезагрузка.

## 1. Показать приложение

Первый раз соберите образ (нужен интернет для загрузки зависимостей):

```bash
docker build --progress=plain -t elevator-demo .
```

Сборка запускает модульные и интеграционные тесты. После сборки выполните:

```bash
docker run --rm elevator-demo
```

Ожидаемая последняя строка:

```text
Completed: 3 | ticks: 8 | average wait: 3.00
```

На этом компьютере также сохранён демонстрационный контейнер
`elevator-control3-demo`. Чтобы повторно показать его запуск и вывод:

```bash
docker start -a elevator-control3-demo
```

Его можно открыть в разделе Containers Docker Desktop и показать вкладку Logs.
После завершения расчёта статус Exited (0) является нормальным: программа
выполнила сценарий и успешно завершилась.

Пояснение: лифты обслужили три вызова за восемь тактов. Среднее ожидание
посадки составило три такта. В строках поездок указаны номер лифта, этажи,
ожидание и продолжительность поездки. Лифты выполняют шаги в разных потоках,
а общий координатор синхронизирует переход к следующему такту.

## 2. Передать свой сценарий

Откройте `examples/scenario.json`: 5 этажей, 2 лифта, вызовы 1→5 и 3→2.
В Git Bash используйте команду с отключённым преобразованием путей MSYS:

```bash
MSYS_NO_PATHCONV=1 docker run --rm \
  --mount "type=bind,source=$(pwd -W)/examples,target=/data,readonly" \
  elevator-demo /data/scenario.json
```

Ожидаемый результат: `Completed: 2 | ticks: 6 | average wait: 2.00`.
Папка examples подключается к /data только для чтения. Путь JSON передаётся
как аргумент приложения. Чтобы изменить сценарий, отредактируйте JSON на
компьютере и повторите эту команду; пересборка образа не требуется.

## 3. Показать справку и ошибку

```bash
docker run --rm elevator-demo --help
MSYS_NO_PATHCONV=1 docker run --rm elevator-demo /missing.json
echo $?
```

Последняя команда должна вывести `2`: приложение корректно сообщает
об отсутствующем файле. Это ожидаемая ошибка ввода, а не сбой Docker.

## 4. Показать тесты внутри контейнера

```bash
docker build --target tests -t elevator-tests .
docker run --rm elevator-tests
```

В журнале должны быть: 169 модульных тестов и 7 интеграционных,
Failures: 0, Errors: 0, Skipped: 0, BUILD SUCCESS.
Интеграционные тесты запускают реальный JAR в отдельном процессе JVM.

Покажите `Dockerfile`: Maven и JDK используются на стадии build;
в runtime переносятся только JAR и среда JRE. Файлы target с компьютера
исключены из контекста сборки через .dockerignore.

## Полная проверка одной командой

Из Git Bash:

```bash
MSYS_NO_PATHCONV=1 sh verify-docker.sh
```

Либо из PowerShell:

```powershell
powershell -ExecutionPolicy Bypass -File verify-docker.ps1
```

Скрипт сохраняет фактические журналы в evidence.

## Запуск без Docker

Если установлена Java 17 или новее:

```bash
java -version
java -jar target/elevator-simulator-1.0.0.jar
java -jar target/elevator-simulator-1.0.0.jar examples/scenario.json
```

Для пересборки нужен Maven 3.9.x: `mvn clean verify`.
Java 8 не подходит. Консольное приложение завершается после расчёта сценария;
отдельное графическое окно и веб-сервер в этом прототипе не предусмотрены.

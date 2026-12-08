# NBank API и UI тесты

Проект проверяет контракт `preprod_version`. Все тестовые методы используют
`@TestVersion({"preprod_version"})`; это точное имя Docker-тега, а не адрес среды.
Тесты создают пользователей и выполняют банковские операции, поэтому запускайте их
на выделенном тестовом стенде.

## Запуск

Нужны JDK 21, Maven 3.9+ и Docker с Compose. Команды выполняются из корня проекта:

```bash
docker pull selenium/standalone-chromium:156.0.8078.108-20261124
docker compose -f infra/docker_compose/docker-compose.yaml up -d --wait --wait-timeout 180
mvn -B -ntp clean test
```

Compose использует backend и frontend с тегом `preprod_version`.
Аннотация версии сама по себе не проверяет фактически запущенный Docker-образ.

Только API или UI:

```bash
mvn -B -ntp -Dtest='iteration2.api.*Test' test
mvn -B -ntp -Dtest='iteration2.ui.*Test' test
```

## Проверка стиля

Checkstyle проверяет Java-код в `src/main/java` и `src/test/java`.
Правила находятся в `config/checkstyle/checkstyle.xml`: отступы в 4 пробела,
длина строки до 100 символов (кроме `package` и `import`), пробелы, фигурные
скобки, отсутствие табуляции, пробелов в конце строк и неиспользуемых импортов.

Запустить только проверку стиля, без сборки и запуска автотестов:

```bash
mvn -B -ntp checkstyle:check
```

Checkstyle также привязан к фазе `verify`, после упаковки проекта (`package`):

```bash
mvn -B -ntp clean verify
```

Эта команда компилирует проект, запускает тесты, собирает JAR и затем проверяет
стиль. Для API/UI-тестов нужен стенд из инструкции выше. При нарушении правил
Checkstyle сборка завершается с ошибкой. Проверка не исправляет код автоматически.

## Настройки CI/CD

В CI выполняйте те же команды на выделенном агенте с Docker. Сохраняйте
`target/surefire-reports/` как JUnit XML-отчёты и `build/reports/tests/` как
UI-артефакты. Сборка должна завершаться с ошибкой при ненулевом коде Maven;
`testFailureIgnore` и автоматические повторы падающих тестов не включены.
Параллельное исполнение включено с лимитом в 5 потоков.
Класс `TransferWithFraudCheckTest` помечен `@Execution(ExecutionMode.SAME_THREAD)`:
его тесты и подготовка/очистка выполняются последовательно в одном потоке,
поскольку используют общий порт WireMock. Остальные тесты могут выполняться
параллельно друг с другом и с этим классом.

Приоритет настроек: JVM `-D` → переменная окружения →
`src/main/resources/config.properties`.

| JVM-параметр | Переменная окружения | Значение по умолчанию |
| --- | --- | --- |
| `server` | `SERVER` | `http://localhost:4111` |
| `apiVersion` | `API_VERSION` | `/api/v1/` |
| `testVersion` | `TEST_VERSION` | `preprod_version` |
| `db.url` | `DB_URL` | `jdbc:postgresql://localhost:5432/nbank` |
| `db.username` | `DB_USERNAME` | `postgres` |
| `db.password` | `DB_PASSWORD` | `postgres` |
| `uiRemote` | `UI_REMOTE` | `http://localhost:4444/wd/hub` |
| `uiBaseUrl` | `UI_BASE_URL` | `http://frontend` |

`UI_BASE_URL` должен быть доступен **из браузерного контейнера**. Если Maven
работает в контейнере CI-агента, `localhost` указывает на этот контейнер: подключите
агент к сети стенда и передайте адреса API, БД и Selenoid в переменных окружения.
Backend должен видеть WireMock, запущенный внутри JVM тестов на порту 8080:
задайте `FRAUD_DETECTION_SERVICE_URL=http://<адрес-агента>:8080` при запуске Compose.
Для Maven на Docker-хосте используется `http://host.docker.internal:8080`.

Все пользователи, созданные через `AdminSteps`, регистрируются для очистки после
каждого теста; удаляются только пользователи этого теста. Очистка выполняется и
после падения проверки. При принудительном завершении JVM очистка не гарантируется,
поэтому CI нужен отдельный стенд/БД для запуска. Для одновременных сборок нужны
отдельные сети, порты и тома; текущий Compose рассчитан на один запуск на хосте.
Несовпадение `testVersion` или отсутствие аннотации вызывает ошибку вместо
незаметного пропуска тестов.

## Проверка миграции

На 2026-12-07 команда `mvn -B -ntp clean test` на JDK 21 завершилась успешно:
36 сценариев, 32 прошли, 4 известных дефекта пропущены, ошибок нет. Все 6 UI-тестов
и все 21 обычный API-сценарий прошли; также прошли 5 активных fraud-сценариев.
Диагностика с `-Dgroups=known-defect -DrunKnownDefects=true` выполнила ровно
4 сценария и воспроизвела 4 падения. Проверка с `testVersion=incorrect_image`
завершилась ошибкой до выполнения тела теста. Проверка Compose прошла.

## Известные дефекты fraud в preprod_version

Четыре сценария были отключены ещё до миграции. Диагностический прогон подтвердил,
что они по-прежнему падают на закреплённом образе. Ожидания сохранены; тесты имеют
тег `known-defect` и включаются через `-DrunKnownDefects=true`.
В обычном отчёте они видны как четыре пропущенных теста с причиной.

| Сценарий | Ожидание | Фактический результат |
| --- | --- | --- |
| `decision=REVIEW_REQUIRED` | `requiresManualReview=true` | `false` |
| `decision=VERIFICATION_REQUIRED` | `requiresVerification=true` | `false` |
| `additionalVerificationRequired=true` | `VERIFICATION_REQUIRED` | `APPROVED` |
| Задержка fraud-сервиса 20 с | Переход на ручную проверку | `APPROVED` |

Отдельный диагностический запуск, который сейчас должен завершаться с ошибкой:

```bash
mvn -B -ntp -Dtest=iteration2.api.TransferWithFraudCheckTest \
  -Dgroups=known-defect -DrunKnownDefects=true test
```

Все fraud-сценарии вместе с обычными API/UI-тестами:

```bash
mvn -B -ntp -DrunKnownDefects=true test
```

Зелёный основной прогон не означает, что эти четыре дефекта устранены. После
исправления backend нужно прогнать диагностику и убрать условия
`@EnabledIfSystemProperty` и тег `known-defect` с исправленных сценариев.

## Что изменилось в контракте

- Депозит отправляет `{accountId, amount}` и возвращает
  `{id, accountNumber, balance, depositAmount, transactionId}`.
- GET/PUT профиля возвращают `{id, username, name, role}` без обёртки `customer`.
- История запрашивается через `/accounts/{accountId}/transactions`, отдельно от
  счетов; у транзакции есть `status` и `fraudCheckRequired`.
- Ошибки возвращаются как JSON `{message: ...}`.
- Модели `*MockImage` заменены актуальными моделями fraud-перевода;
  депозит использует одну общую модель запроса.

При согласованном изменении контракта обновляются DTO и затронутые проверки.
Если бизнес-поведение не менялось, ожидания сохраняются, а расхождение оформляется
как дефект приложения. Старые версии тестов остаются в истории Git; отдельная
матрица совместимости нужна только при поддержке нескольких версий продукта.

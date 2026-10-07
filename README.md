# backend-quartz-starter

Spring-библиотека для удобной работы с **Quartz Scheduler**. Предоставляет DSL для программируемого планирования, декларативные аннотации для задания, автоматическую настройку persistent-хранилища Quartz с C3P0-пулом соединений и REST API для управления шедулерами.

## Основная концепция

Библиотека закрывает четыре типичные боли Quartz:

1. **Сложность создания заданий и триггеров** — вместо многострочных builder-цепочек достаточно одного `ScheduleRequest`.
2. **Ручная регистрация и поддержка bean'ов** — аннотация `@CztCronJob` автоматически сканирует, регистрирует и планирует задания при старте приложения.
3. **Настройка persistent-хранилища** — `QuartzConfig` автоматически создаёт DataSource на основе `quartz.properties`, настраивает C3P0-пул, транзакции и Spring-интеграцию.
4. **Управление заданиями в рантайме** — REST API (`@EnableCztQuartzSchedulerManagement`) позволяет просматривать, создавать, обновлять, запускать и останавливать триггеры без перезапуска приложения.

## Быстрый старт

Добавьте `@EnableCztQuartzScheduler` на конфигурационный класс — этого достаточно для планирования:

```java
@EnableCztQuartzScheduler
@Configuration
public class AppConfig { }
```

Чтобы дополнительно включить управление шедулерами через REST API, добавьте `@EnableCztQuartzSchedulerManagement`:

```java
@EnableCztQuartzScheduler
@EnableCztQuartzSchedulerManagement
@Configuration
public class AppConfig { }
```

Подключите `quartz.properties` в classpath с конфигурацией DataSource (driver, URL, user, password, maxConnections) и стандартных параметров Quartz (job store, thread pool, clustering).

---

## 1. Программируемое планирование — ScheduleRequest DSL

`ScheduleRequest` — builder-объект, инкапсулирующий всю конфигурацию задания и триггера. Передайте его в `ScheduleExecutor` — и библиотека создаст job, trigger и запланирует запуск.

### Пример

```java
@Autowired
private ScheduleExecutor<ScheduleRequest> executor;

ScheduleRequest request = ScheduleRequest.builder()
        .jobClass(MyJob.class)
        .jobIdentity("my-job")
        .triggerIdentity("my-trigger")
        .description("Ежедневная выгрузка отчётов")
        .durable(true)
        .collisionStrategy(CollisionStrategyType.REPLACE_AND_RESCHEDULE_IF_EXISTS)
        .jobDataCustomizer(map -> map.put("param", "value"))
        .trigger(CronTriggerDefinition.of("0 0 12 * * ?", "Europe/Moscow"))
        .build();

ScheduleResult result = executor.schedule(request);
```

### Что под капотом

`DefaultCztQuartzScheduleExecutor` на основе `ScheduleRequest`:
- создаёт `JobDetail` (с описанием, JobDataMap, флагами durability и recovery);
- создаёт `Trigger` (Cron / Once / Repeat) с применением кастомизаторов;
- обрабатывает коллизии через `CollisionStrategy` (SKIP, FAIL, REMOVE, REPLACE_AND_RESCHEDULE_IF_EXISTS и др.);
- вызывает `SchedulerInterceptor` до и после операций.

### Кастомизация

```java
ScheduleRequest request = ScheduleRequest.builder()
        .jobCustomizer(builder -> builder.withDescription("custom"))
        .triggerCustomizer(builder -> builder.forJob("my-job"))
        .build();
```

### Типы триггеров

| Тип | Класс | Описание |
|-----|-------|----------|
| Cron | `CronTriggerDefinition` | Cron-расписание с поддержкой timezone |
| Однократный | `OnceTriggerDefinition` | Запуск в конкретный момент времени |
| Повторяющийся | `RepeatTriggerDefinition` | Интервал + количество повторений |

---

## 2. Декларативное планирование — @CztCronJob

Аннотация `@CztCronJob` превращает Spring-bean в планируемую задачу. Библиотека автоматически сканирует marked-классы, регистрирует их в job-реестре и планирует при старте приложения.

### Пример

```java
import com.ocrv.helper.quartz.annotations.CztCronJob;
import com.ocrv.helper.quartz.annotations.Execute;

@CztCronJob(
        name = "daily-report",
        group = "reports",
        cron = "0 0 12 * * ?",
        zoneId = "Europe/Moscow",
        description = "Ежедневная выгрузка отчётов",
        collisionStrategy = CollisionStrategyType.REPLACE_AND_RESCHEDULE_IF_EXISTS,
)
public class DailyReportJob {

    @Execute
    public void execute(JobExecutionContext context) {
        // логика задания
    }
}
```

### Аргументы аннотации

| Аргумент | Обязательный | Описание |
|----------|:-----------:|----------|
| `name` | ✅ | Идентификатор задания и триггера |
| `group` | ✅ | Группа Quartz для изоляции |
| `cron` | ✅ | Cron-выражение |
| `description` | ✅ | Описание задания |
| `zoneId` | | Часовой пояс (по умолчанию — системный) |
| `collisionStrategy` | | Стратегия обработки коллизий |
| `enabled` | | Вкл/выкл регистрацию задания |

### Как это работает

1. `QuartzBeanPostProcessor` сканирует контекст на bean'ы с `@CztCronJob`.
2. `CztQuartzJobRegistrar` создаёт `ScheduleRequest` из атрибутов аннотации и планирует задание через `DefaultCztQuartzScheduleExecutor`.
3. Все аннотированные задания автоматически планируются при старте приложения.

---

## 3. Автоматическая настройка Quartz + БД

`QuartzConfig` полностью автоматизирует конфигурацию Quartz при наличии `quartz.properties` в classpath.

### quartz.properties

```properties
# Job Store
org.quartz.jobStore.class=org.quartz.impl.jdbcjobstore.JobStoreTX
org.quartz.jobStore.driverDelegateClass=org.quartz.impl.jdbcjobstore.StdJDBCDelegate
org.quartz.jobStore.isClustered=true
org.quartz.jobStore.clusterCheckinInterval=10000

# Thread Pool
org.quartz.threadPool.class=org.quartz.simpl.SimpleThreadPool
org.quartz.threadPool.threadCount=10

# DataSource (используется Quartz)
org.quartz.dataSource.quartzDataSource.driver=com.mysql.cj.jdbc.Driver
org.quartz.dataSource.quartzDataSource.URL=jdbc:mysql://localhost:3306/quartz
org.quartz.dataSource.quartzDataSource.user=root
org.quartz.dataSource.quartzDataSource.password=secret
org.quartz.dataSource.quartzDataSource.maxConnections=10
```

### Что настраивается автоматически

- **C3P0 DataSource** — создаётся приватный пул соединений Quartz на основе параметров из `quartz.properties`. Пул отдаётся как `QuartzDataSourceHolder`, а не как `DataSource` — см. раздел «DataSource и метрики».
- **SchedulerFactoryBean** — конфигурируется с DataSource, транзакциями (PlatformTransactionManager), Spring-интеграцией (AutowiringSpringBeanJobFactory), глобальными слушателями и флагами shutdown.
- **Spring-интеграция** — `@Autowired` работает внутри `Job.execute()`.
- **Логирование** — при старте выводится информация о планировщике (имя, ID, job store, thread pool, кластеризация, версия).

### DataSource и метрики

Бин `quartzDataSource` намеренно объявлен с типом `QuartzDataSourceHolder`, а не `DataSource`:

- `DataSourceAutoConfiguration.PooledDataSourceConfiguration` помечен `@ConditionalOnMissingBean({DataSource.class, XADataSource.class})`. Бин `DataSource` из пользовательской конфигурации подавляет автоконфигурацию пула — приложение оставалось без основного DataSource из `spring.datasource.*` (Hikari не создавался вовсе).
- `DataSourcePoolMetricsAutoConfiguration` привязывает к `MeterRegistry` каждый бин `DataSource` в контексте, из-за чего приватный пул Quartz попадал в `/actuator/prometheus`.

Таким образом Quartz остаётся на собственном C3P0-пуле, а приложение получает штатный Hikari из `spring.datasource.*` со стандартными метриками `hikaricp_*` и `jdbc_connections_*`. Метрик для пула Quartz в реестре нет.

Пула Quartz нет в контексте как `DataSource`. Если к нему нужен доступ, инжектируйте держатель:

```java
@Autowired
@Qualifier("quartzDataSource")
private QuartzDataSourceHolder quartzDataSource;

try (var connection = quartzDataSource.getDataSource().getConnection()) {
    // ...
}
```

> **Миграция с версий до 2.0.10:** код вида
> `@Qualifier("quartzDataSource") DataSource quartzDataSource` заменяется на
> `QuartzDataSourceHolder quartzDataSource` + `quartzDataSource.getDataSource()`.

### Схема БД

Для persistent-режима создайте таблицы Quartz в вашей БД. Скрипты доступны в дистрибутиве Quartz:

```
quartz-*.jar/org/quartz/impl/jdbcjobstore/tables_*.sql
```

Выберите `.sql`-файл, соответствующий вашей СУБД (например, `tables_mysql_innodb.sql` для MySQL).

---

## 4. Управление шедулерами через REST API

Аннотация `@EnableCztQuartzSchedulerManagement` подключает готовый REST-контроллер (`InboundManagementController`) для управления заданиями и триггерами в рантайме. Все эндпоинты доступны по базовому пути `/v1/scheduling/management`.

### Аннотации интеграции

| Аннотация | Что импортирует | Назначение |
|-----------|-----------------|------------|
| `@EnableCztQuartzScheduler` | `QuartzConfig` | Автоматическая настройка Quartz, DataSource и планирования |
| `@EnableCztQuartzSchedulerManagement` | `InboundManagementController`, `QuartzManagementConfig` | REST API для управления шедулерами |

`QuartzManagementConfig` регистрирует `DescriableSchedulerManager` (адаптер над `Scheduler`) и `DefaultSMRestClient` — слой между REST-контроллером и Quartz. Управление можно включать независимо от планирования: `@EnableCztQuartzSchedulerManagement` работает и без `@EnableCztQuartzScheduler`, если в контексте есть bean `Scheduler`.

### Эндпоинты

| Метод | Путь | Описание |
|-------|------|----------|
| GET | `/job?id=` | Задание с текущим JobDataMap |
| GET | `/job/definition?id=` | Определение задания (класс и типы job data) |
| GET | `/job/definitions` | Список зарегистрированных заданий |
| GET | `/trigger?id=` | Триггер по идентификатору |
| GET | `/triggers` | Поиск триггеров с фильтрами: `id`, `description`, `group`, `name`, `cronExpression`, `nextFireTimeFrom`, `nextFireTimeTo` |
| GET | `/triggers/groups` | Список групп триггеров |
| POST | `/trigger` | Создание триггера (опционально `startAt`, `endAt`) |
| PUT | `/trigger` | Обновление триггера (опционально `startAt`, `endAt`) |
| PUT | `/trigger/start?id=` | Запуск (resume) триггера |
| PUT | `/trigger/stop?id=` | Остановка (pause) триггера |
| GET | `/info` | Информация об адаптере и шедулере |

### Примеры

Создание триггера:

```http
POST /v1/scheduling/management/trigger?startAt=2026-09-07T12:00:00
Content-Type: application/json

{
  "id": "my-trigger",
  "jobId": "my-job",
  "cronExpression": "0 0 12 * * ?",
  "description": "Ежедневная выгрузка отчётов",
  "jobData": {
    "param": { "type": "string", "value": "value" }
  }
}
```

Остановка триггера:

```http
PUT /v1/scheduling/management/trigger/stop?id=my-trigger
```

Ответ операций изменения (`TriggerModifiedResult`):

```json
{
  "id": "my-trigger",
  "success": true,
  "message": "Trigger successfully stopped"
}
```

### Обработка ошибок

`SchedulerManagementAdvice` маппит контролируемые исключения в корректные HTTP-статусы: `JobNotFound` / `TriggerNotFound` → `404`, остальные ошибки планировщика → `500` (`RemoteSchedulerOperation`).

### Управление удалёнными шедулерами

Модуль `czt-qrtz-management-api` содержит клиентскую часть для управления внешними приложениями с подключённым management-API:

- `SMRestClient` — контракт REST-адаптера (v1);
- `SMRestClientHelper` — построение URL эндпоинтов по `baseUrl`;
- `OutboundManagementAdapter` — outbound-адаптер с указанием `adapterId` удалённого шедулера.

Это позволяет одному сервису (например, панели администрирования) управлять триггерами нескольких приложений.

### Состав модулей

| Модуль | Назначение |
|--------|------------|
| `czt-qrtz-core` | Ядро: DSL `ScheduleRequest`, исполнители, стратегии коллизий |
| `czt-qrtz` | Spring-интеграция: `QuartzConfig`, аннотации `@EnableCztQuartzScheduler` / `@EnableCztQuartzSchedulerManagement`, `@CztCronJob` |
| `czt-qrtz-management-api` | API управления: модели, DTO, REST-контракты, клиентские хелперы |
| `czt-qrtz-management` | Реализация: REST-контроллер, адаптеры над Quartz, обработка ошибок |

---

## Стратегии обработки коллизий

| Тип | Поведение |
|-----|----------|
| `FAIL` | Бросает `JobCollisionException` |
| `SKIP` | Пропускает планирование, если задание уже существует |
| `REMOVE` | Удаляет существующее задание, создаёт новое |
| `SKIP_AND_REPLACE_JOB_DATA` | Пропускает, но обновляет JobDataMap |
| `REPLACE_AND_RESCHEDULE_IF_EXISTS` | Перепланирует существующий триггер новыми параметрами (по умолчанию) |
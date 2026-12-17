# ContextGate — Шлюз управления контекстом запросов к GenAI

Прототип информационной системы по теме диссертации:  
«Оптимизация контекста применения генеративного ИИ при разработке ПО в рамках закрытой экосистемы компании»

---

## Что делает система

Шлюз встаёт между разработчиком и AI-моделью (Ollama, Claude, Codex). Каждый запрос автоматически обогащается корпоративным контекстом (стандарты кодирования, внутренние библиотеки), проверяется на секреты и записывается в аудит-журнал. Накопленные метрики позволяют выявлять паттерны задач и создавать специализированные скиллы.

---

## Что нужно установить

### Вариант A — Docker Compose с mock-сервером (рекомендуется для быстрого старта)

| Инструмент | Версия | Где взять |
|-----------|--------|-----------|
| Docker Engine | 24+ | `apt install docker.io` или [docs.docker.com](https://docs.docker.com/engine/install/) |
| Docker Compose | v2 (plugin) | входит в Docker Desktop; на Linux: `apt install docker-compose-plugin` |

Ollama **не нужна** — вместо неё запускается WireMock-заглушка.

### Вариант B — Docker Compose с реальной Ollama

Всё то же, что в варианте A, плюс:

| Инструмент | Версия | Где взять |
|-----------|--------|-----------|
| Ollama | latest | `curl -fsSL https://ollama.com/install.sh \| sh` |

После установки загрузить модель:

```bash
ollama pull mistral:7b
```

### Вариант C — запуск напрямую (без Docker)

| Инструмент | Версия | Где взять |
|-----------|--------|-----------|
| JDK | 21 | `apt install openjdk-21-jdk` или [adoptium.net](https://adoptium.net/) |
| PostgreSQL | 15+ | `apt install postgresql-15` |
| Ollama | latest | `curl -fsSL https://ollama.com/install.sh \| sh` |

Gradle-обёртка (`./gradlew`) входит в репозиторий — отдельно устанавливать не нужно.

> **Корпоративная сеть:** сборка (`./gradlew bootJar`) требует доступа к `artifactory.tcsbank.ru`. Если запускаете вне корпоративной сети — соберите JAR внутри периметра и перенесите на целевую машину.

---

## Быстрый старт — Вариант A (Docker + mock)

```bash
# 1. Собрать JAR (нужен доступ к Artifactory)
./gradlew bootJar

# 2. Запустить: приложение + PostgreSQL + mock-сервер вместо Ollama
docker compose -f docker-compose.yml -f docker-compose.mock.yml up -d

# 3. Дождаться готовности (~15 секунд)
docker compose -f docker-compose.yml -f docker-compose.mock.yml logs -f app
```

> Файл `.env` уже есть в репозитории с настройками для учебного стенда (`DB_PASSWORD=contextgate2026`). При необходимости отредактируйте его перед запуском.

Признак успешного запуска в логе:
```
Started ContextGateApplication in X.XXX seconds
```

---

## Быстрый старт — Вариант B (Docker + реальная Ollama)

```bash
# Убедиться, что Ollama запущена и слушает на localhost
ollama serve &
ollama pull mistral:7b

# Собрать JAR
./gradlew bootJar

# Запустить
docker compose up -d
```

> Файл `.env` уже настроен: `OLLAMA_URL=http://host.docker.internal:11434`. При необходимости отредактируйте его.

---

## Быстрый старт — Вариант C (без Docker)

```bash
# 1. Создать БД
sudo -u postgres psql -c "CREATE USER contextgate_user WITH PASSWORD 'your_password';"
sudo -u postgres psql -c "CREATE DATABASE contextgate_db OWNER contextgate_user;"

# 2. Создать файл с секретами (НЕ коммитить)
cat > application-secret.yml << 'EOF'
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/contextgate_db
    username: contextgate_user
    password: your_password
ollama:
  url: http://127.0.0.1:11434
EOF

# 3. Собрать и запустить
./gradlew bootJar
java -jar build/libs/infsys.jar \
  --spring.config.additional-location=./application-secret.yml
```

---

## Проверка работы

```bash
# Health check
curl http://localhost:8888/actuator/health

# Запрос от разработчика
curl -X POST http://localhost:8080/api/v1/query \
  -u dev1:dev-pass-change-me \
  -H "Content-Type: application/json" \
  -d '{"query": "как написать kotlin data class", "userId": "dev1"}'

# Создать шаблон контекста
curl -X POST http://localhost:8080/admin/api/v1/templates \
  -u admin1:admin-pass-change-me \
  -H "Content-Type: application/json" \
  -d '{"name": "my-standard", "content": "Правило: ...", "tags": "kotlin,spring"}'

# Список активных шаблонов
curl http://localhost:8080/admin/api/v1/templates -u admin1:admin-pass-change-me

# Аудит-журнал
curl "http://localhost:8080/admin/api/v1/audit?dateFrom=2026-01-01T00:00:00&dateTo=2026-12-31T23:59:59" \
  -u analyst1:analyst-pass-change-me
```

Тестовые пользователи (только для учебного стенда, заданы в `SecurityConfig`):

| Логин | Пароль | Роль |
|-------|--------|------|
| `dev1` | `dev-pass-change-me` | DEVELOPER |
| `admin1` | `admin-pass-change-me` | KNOWLEDGE_ADMIN |
| `analyst1` | `analyst-pass-change-me` | SECURITY_ANALYST |

Пароли задаются переменными окружения `DEV_PASS`, `ADMIN_PASS`, `ANALYST_PASS`; значения выше — дефолтные из `SecurityConfig`.

Подробные примеры запросов с проверкой фильтрации, управлением шаблонами и сценариями доступа — в файле [`requests.http`](requests.http) (JetBrains HTTP Client / VS Code REST Client).

---

## Сборка и тесты

```bash
# Только сборка JAR
./gradlew bootJar

# Запуск unit-тестов
./gradlew test

# Оба шага
./gradlew build
```

---

## Стек

| Компонент | Версия |
|-----------|--------|
| Kotlin | 1.9.23 |
| Spring Boot | 3.2.6 |
| JVM | 21 |
| Spring Data JDBC | 3.2.x |
| Liquibase | 4.x |
| PostgreSQL JDBC | 42.7.x |
| OkHttp | 4.12.0 |
| Spring Security | 6.2.x |

Полный перечень зависимостей: `build.gradle.kts`.

---

## Документация

| Файл | Содержание |
|------|-----------|
| `docs/01-Заявка.md` | Привязка к диссертации, граница системы |
| `docs/02-Проблемы.md` | Карточки П-1…П-6 |
| `docs/03-Предметная_область.md` | Роли, словарь, процессы «как есть» |
| `docs/04-Ниша_и_рынок.md` | Сегмент, источники, формула трёх рамок |
| `docs/05-Процесс_разработки.md` | Таблица 25 процессов ГОСТ Р 56939-2024 |
| `docs/06-Задачи_и_схемы.md` | Задачи З-1…З-6, схемы данных |
| `docs/07-Архитектура.md` | 3 варианта, выбранный, интерфейсы |
| `docs/08-Платформа_и_среда.md` | Стек, зависимости, среда разработки |
| `docs/09-ТЗ.md` | Техническое задание (10 разделов ГОСТ 34.602-2020) |
| `docs/10-План_разработки.md` | Этапы, КЭ, дефекты |
| `docs/11-План_тестирования.md` | Модель угроз У-1…У-6, сценарии И-Ф-*, И-Н-* |
| `docs/12-Развертывание.md` | Паспорт стенда Astra Linux SE, инструкция, Docker |
| `docs/13-Трассировка.md` | П → З → Т → И, КЭ |

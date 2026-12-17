-- Начальные данные для учебного стенда (синтетические)

INSERT INTO context_gate.context_template (name, content, tags, created_by, version, active)
VALUES
(
    'default',
    'Вы — ИИ-ассистент разработчика в корпоративной среде. Используйте стандарты кодирования компании. Не включайте секреты (пароли, токены, ключи) в предложения.',
    'default',
    'system',
    1,
    TRUE
),
(
    'kotlin-standards',
    'Корпоративные стандарты Kotlin:
1. Используйте data class вместо POJO.
2. Предпочитайте val над var.
3. Используйте sealed class для состояний.
4. Аннотируйте @Transactional явно на сервисных методах.
5. Не используйте !! оператор — обрабатывайте null явно.
6. Пакеты называть в нижнем регистре: ru.sirius.kii.servicename',
    'kotlin,jvm,spring',
    'system',
    1,
    TRUE
),
(
    'spring-security',
    'Требования безопасности Spring Boot:
1. Не хранить пароли в plain text — использовать BCryptPasswordEncoder.
2. CSRF отключать только для stateless REST API.
3. Все эндпоинты требуют аутентификации кроме /actuator/health.
4. Роли: DEVELOPER (только /api/v1/**), KNOWLEDGE_ADMIN и SECURITY_ANALYST (/admin/api/**).
5. Не логировать токены и пароли на DEBUG уровне.',
    'spring,security,authentication',
    'system',
    1,
    TRUE
),
(
    'postgresql-guidelines',
    'Правила работы с PostgreSQL:
1. Использовать Spring Data JDBC NamedParameterJdbcTemplate — не строковую конкатенацию.
2. Индексы создавать через Liquibase-миграции.
3. BigSerial для первичных ключей.
4. Временные метки: TIMESTAMP WITHOUT TIME ZONE, хранить UTC.
5. Пароль БД передавать через переменную окружения DB_PASSWORD.',
    'postgresql,jdbc,database',
    'system',
    1,
    TRUE
);

INSERT INTO context_gate.app_user (login, role, department, active)
VALUES
    ('dev1', 'DEVELOPER', 'Backend Team', TRUE),
    ('admin1', 'KNOWLEDGE_ADMIN', 'Architecture', TRUE),
    ('analyst1', 'SECURITY_ANALYST', 'InfoSec', TRUE);

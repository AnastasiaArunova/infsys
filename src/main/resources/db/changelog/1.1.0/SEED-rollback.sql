DELETE FROM context_gate.app_user
WHERE login IN ('dev1', 'admin1', 'analyst1');

DELETE FROM context_gate.context_template
WHERE name IN ('default', 'kotlin-standards', 'spring-security', 'postgresql-guidelines')
  AND created_by = 'system';

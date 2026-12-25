-- Eliminar registro fallido de Flyway (columnas en lowercase con comillas dobles)
DELETE FROM "flyway_schema_history" WHERE "installed_rank" = 1;
COMMIT;
EXIT;

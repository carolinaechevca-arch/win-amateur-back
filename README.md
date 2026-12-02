# Win Amateur Backend

Backend de Win Amateur construido con Java 25, Spring Boot y PostgreSQL.

## Requisitos

- Java 25
- PostgreSQL con la base `win_amateur` y el esquema `iam`

## Configuración local

1. Copia `.env.example` como `.env`.
2. Ajusta las credenciales de PostgreSQL.
3. Genera un secreto de firma aleatorio de al menos 32 bytes para `WIN_AMATEUR_TOKEN_SIGNING_SECRET`.

El archivo `.env` es local y está excluido por `.gitignore`.

## Ejecutar

```bash
./gradlew bootRun
```

El servicio queda disponible en `http://localhost:8080`. La salud se consulta en
`GET /actuator/health`.

## Verificar

```bash
./gradlew test
```

Para validar que las entidades coincidan con el esquema sin modificar la base de datos:

```bash
./gradlew bootRun --args=--spring.jpa.hibernate.ddl-auto=validate
```

## API pública

- `POST /api/v1/accounts`: registra una cuenta.
- `POST /api/v1/auth/login`: inicia sesión y entrega tokens de acceso y renovación.
- `GET /api/v1/catalog/document-types`: consulta los tipos de documento admitidos.

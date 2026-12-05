# Win Amateur Backend

Backend de Win Amateur construido con Java 25, Spring Boot y PostgreSQL.

## Arquitectura hexagonal

El módulo `com.win_amateur_back.iam` tiene tres capas. Las dependencias apuntan de `infrastructure` a `application` y de `application` a `domain`.

| Capa | Responsabilidad |
| --- | --- |
| `domain` | Modelos, reglas, resultados y errores de negocio. |
| `application` | Casos de uso, puertos de entrada y salida, y factorías para objetos construidos por los casos de uso. |
| `infrastructure` | HTTP en `in.http`, JPA en `out.persistence`, JWT y HMAC en `out.security`, y Mailpit en `out.mail`. `config` conecta los puertos con sus adaptadores. |

Cada capa ubica sus constantes en `util`. Los builders de Lombok de los adaptadores se quedan en sus mappers. Los casos de uso delegan sus builders a `application.factory`.

En activación, registro y login, el controlador usa un mapper HTTP y llama directamente al puerto de entrada. El caso de uso de activación coordina los puertos de salida. El adaptador JPA guarda o consume el código, y el adaptador de Mailpit envía el mensaje después de guardar el código. La cadena JWT se configura aparte en `SecurityConfiguration`.

Si trabajas en el espacio completo de WinAmateur, la guía `../PRACTICAS_DESARROLLO.local.md` incluye las convenciones y la lista de verificación previa a los cambios.

## Requisitos

- Java 25
- PostgreSQL con la base `win_amateur` y el esquema `iam`

## Configuración local

1. Copia `.env.example` como `.env`.
2. Ajusta las credenciales de PostgreSQL.
3. Genera un secreto de firma aleatorio de al menos 32 bytes para `WIN_AMATEUR_TOKEN_SIGNING_SECRET`.

Mantén `.env` fuera del seguimiento de Git. La regla de `.gitignore` aplica a archivos sin versionar.

## Ejecutar

Para iniciar contra PostgreSQL local y generar las tablas de `iam` desde las entidades JPA, usa el perfil `local`. La base y el esquema deben existir, y el usuario de conexión necesita permiso para crear tablas en `iam`.

```bash
./gradlew bootRun --args='--spring.profiles.active=local'
```

El servicio queda disponible en `http://localhost:8080`. La salud se consulta en
`GET /actuator/health`.

El perfil `local` activa `spring.jpa.hibernate.ddl-auto=update` en [application.yaml](src/main/resources/application.yaml). Para arrancar con la configuración base, usa `./gradlew bootRun`.

## Docker Compose

Con el motor Docker activo y `.env` configurado, ejecuta desde el directorio del backend:

```bash
docker compose up --build -d
```

Si tienes instalado Compose como binario independiente, usa `docker-compose` en los comandos. El backend queda en `http://127.0.0.1:8080` y la [bandeja de Mailpit](http://127.0.0.1:8025) queda en el puerto `8025`. El backend envía correo a `mailpit:1025` en la red de Compose.

Compose usa el perfil `local` y se conecta a la base PostgreSQL `win_amateur` del host mediante `host.docker.internal`. La base y el esquema `iam` deben existir. Si el PostgreSQL está en otra dirección, ajusta `WIN_AMATEUR_DOCKER_DB_URL`.

Para probar el envío de códigos en esta sesión de terminal, configura una clave local y levanta los servicios:

```bash
export WIN_AMATEUR_ACTIVATION_ENABLED=true
export WIN_AMATEUR_ACTIVATION_HMAC_SECRET="$(openssl rand -hex 32)"
docker compose up --build -d
```

Si ya tienes el backend escuchando en `8080`, puedes usar `WIN_AMATEUR_BACKEND_PORT=8081 docker compose up --build -d`. Para cambiar el puerto de la bandeja, usa `WIN_AMATEUR_MAILPIT_UI_PORT`. Para detener los servicios, ejecuta `docker compose down`.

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
- `POST /api/v1/auth/refresh`: recibe `{"refreshToken":"…"}` y devuelve `200` con los tokens nuevos en `data`.
- `GET /api/v1/catalog/document-types`: consulta los tipos de documento admitidos.
- `POST /api/v1/auth/activations`: solicita o reenvía el código por correo.
- `POST /api/v1/auth/activations/confirm`: confirma el código y activa la cuenta.

## Activación local con Mailpit

La activación está deshabilitada por defecto. Para habilitarla, el esquema `iam` debe tener las tablas `persons`, `user_accounts`, `user_credentials` y `activation_tokens` del modelo acordado.

1. Instala Mailpit con `brew install mailpit` en macOS o usa el [binario oficial](https://mailpit.axllent.org/docs/install/).
2. Inícialo con `mailpit --smtp 127.0.0.1:1025 --listen 127.0.0.1:8025 --allowed-hosts 127.0.0.1,localhost`.
3. En `.env`, fija `WIN_AMATEUR_ACTIVATION_ENABLED=true` y `WIN_AMATEUR_ACTIVATION_HMAC_SECRET` con una clave aleatoria propia, distinta de la del JWT. `openssl rand -hex 32` genera una clave adecuada. Si cambias el puerto SMTP de Mailpit, ajusta `WIN_AMATEUR_MAILPIT_PORT`.
4. Inicia el backend y registra una cuenta. El correo de prueba queda en la [bandeja de Mailpit](http://127.0.0.1:8025).

El backend envía el código a Mailpit desde la interfaz local. La solicitud de reenvío acepta `email` y devuelve `202` con `data.status=ACTIVATION_EMAIL_REQUESTED`, incluso si la cuenta no puede recibir un código. La confirmación acepta `email` y `code` como texto y devuelve `200` con `data.status=ACCOUNT_ACTIVATED`. Un código inválido, vencido, consumido o agotado devuelve `400 INVALID_ACTIVATION_CODE`.

El código tiene seis dígitos y, por defecto, dura diez minutos. Se permiten cinco intentos por código y hasta cinco envíos por hora por cuenta, separados por un minuto. Los parámetros viven en `win-amateur.iam.activation`.

La prueba de integración de activación usa `WIN_AMATEUR_ACTIVATION_IT=true`. Se habilita con una base PostgreSQL local y desechable llamada `win_amateur_activation_it`, con el esquema `iam`. La suite habitual usa `./gradlew test`.

## Cerrar sesión

`POST /api/v1/auth/logout` recibe `Authorization: Bearer <accessToken>` y devuelve `204`. Revoca la sesión de ese token sin afectar otras sesiones. El JWT anterior a esta implementación se puede reemplazar al renovar con un refresh token vigente o al iniciar sesión.

Cada renovación reemplaza el refresh token y conserva el vencimiento original de la sesión. Reutilizar un refresh token firmado que ya se rotó revoca su sesión. El cliente debe guardar los tokens devueltos y enviar una sola renovación a la vez.

Las pruebas HTTP de sesión usan `WIN_AMATEUR_SESSION_IT=true` y una base PostgreSQL local desechable llamada `win_amateur_session_it` con el esquema `iam`.

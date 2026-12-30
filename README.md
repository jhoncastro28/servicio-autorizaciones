# Servicio de autorizaciones

Recibe solicitudes de servicios de salud, aplica las reglas de cobertura y guarda la decisión.

## Requisitos

- Java 21 (JDK)
- Docker en ejecución

No hace falta instalar Maven: el proyecto incluye su wrapper. En Windows usa `.\mvnw.cmd` en lugar de `./mvnw`.

## Instalar

1. Copia `.env.example` como `.env` y define un valor para cada variable. Git ignora ese archivo.
   `CLAVE_DIAGNOSTICO` debe tener 32 bytes en base64. Puedes generarla así:

   ```bash
   openssl rand -base64 32
   ```

   ```powershell
   $b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
   ```

2. Inicia PostgreSQL:

   ```bash
   docker compose up -d --wait
   ```

## Ejecutar

```bash
./mvnw spring-boot:run
```

El servicio queda en `http://localhost:8080`. Al iniciar crea las tablas y carga los datos de ejemplo. Para no cargarlos, define `DATOS_EJEMPLO=false`.

## Probar

```bash
./mvnw test
```

Las pruebas crean su propio PostgreSQL y lo eliminan al terminar: solo necesitan Docker, no el archivo `.env`.

## Endpoints

| Operación | Descripción |
|---|---|
| `POST /v1/autorizaciones` | Evalúa una solicitud y guarda el resultado |
| `GET /v1/autorizaciones/{id}` | Detalle de una autorización |
| `GET /v1/afiliados/{idAfiliado}/autorizaciones` | Historial, de la fecha más reciente a la más antigua |

Todas las peticiones llevan el encabezado `Authorization: Bearer <token>`:

| Perfil | Variable | Permisos |
|---|---|---|
| CLINICA | `TOKEN_CLINICA` | Crea y consulta, con diagnóstico |
| ASESOR | `TOKEN_ASESOR` | Solo consulta, sin diagnóstico |

El historial acepta `pagina` (de 0 a 10.000) y `tamano` (de 1 a 100; por defecto, 20).

Para crear una autorización también es obligatorio el encabezado `Idempotency-Key`. Repetir la misma clave con el mismo cuerpo devuelve la autorización original; con otro cuerpo responde 409.

Cuerpo de ejemplo:

```json
{
  "idAfiliado": "AF-14",
  "codigoServicio": "CIR-CAT",
  "fechaServicio": "2026-12-30",
  "diagnostico": "H25.1"
}
```

## Agenda de Prestadores

Por defecto el servicio usa `AgendaSimulada`, que atiende en el puerto 9090 y responde lento cerca del 5 % de las veces. Para usar otra Agenda, define `AGENDA_SIMULADA=false` y `AGENDA_URL`.

La prueba de contrato es `ContratoAgendaTest`:

```bash
./mvnw test -Dtest=ContratoAgendaTest
```

## Rendimiento del historial

Medición del 2026-12-30 en un portátil con Intel Core i3-1005G1 y 8 GB de RAM, donde corrían el servicio, PostgreSQL y k6:

- **Filas:** 5.400.011 autorizaciones, 5.000 de ellas de un solo afiliado.
- **Carga:** 50 peticiones por segundo durante 40 segundos, después de 40 segundos de calentamiento.
- **Errores:** ninguno.

| Consulta | Mediana | p95 | p99 | Meta p95 |
|---|---|---|---|---|
| Afiliado común, 20 filas por página | 11 ms | **21 ms** | 56 ms | 300 ms |
| Afiliado con 5.000 autorizaciones, 100 filas por página | 17 ms | **34 ms** | 59 ms | 300 ms |

Recién iniciado, el servicio no cumple la meta: con solo 10 segundos de calentamiento, el p95 fue de 486 ms y 374 ms.

### Repetir la medición

Usa una base aparte para no mezclar los datos. Los comandos sirven en Bash y PowerShell, salvo donde se indica.

1. Crea la base:

   ```bash
   docker compose exec postgres sh -c 'createdb -U $POSTGRES_USER autorizaciones_carga'
   ```

2. Inicia el servicio con esa base y déjalo en ejecución:

   ```bash
   # Bash
   DB_URL=jdbc:postgresql://localhost:5432/autorizaciones_carga ./mvnw spring-boot:run
   ```

   ```powershell
   # PowerShell
   $env:DB_URL = 'jdbc:postgresql://localhost:5432/autorizaciones_carga'; .\mvnw.cmd spring-boot:run
   ```

3. En otra terminal, genera los datos. Tarda unos 4 minutos y ocupa más de 1 GB:

   ```bash
   docker compose cp carga/generar_autorizaciones.sql postgres:/tmp/generar.sql
   docker compose exec postgres sh -c 'psql -U $POSTGRES_USER -d autorizaciones_carga -f /tmp/generar.sql'
   ```

4. Mide. El comando falla si no se cumple la meta:

   ```bash
   docker run --rm --env-file .env --add-host host.docker.internal:host-gateway -v "${PWD}/carga:/carga" grafana/k6 run /carga/historial.js
   ```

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

El historial acepta `pagina` (desde 0) y `tamano` (de 1 a 100; por defecto, 20).

Cuerpo de ejemplo para crear una autorización:

```json
{
  "idAfiliado": "AF-14",
  "codigoServicio": "CIR-CAT",
  "fechaServicio": "2026-12-30",
  "diagnostico": "H25.1"
}
```

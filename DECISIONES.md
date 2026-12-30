# Registro de decisiones — DS-BE-20261228-f2nn
Inicio: 2026-12-30 16:51 · Fin de la Parte 1: pendiente · Fin: pendiente

## Supuestos
| # | Supuesto | Por qué lo asumí | Qué cambiaría si es falso |
|---|---|---|---|

## Decisiones
### D-01 Capas por paquete
- **Tema:** arquitectura
- **Contexto:** producto agrega o ajusta reglas casi todos los meses y el equipo de soporte mantendrá el servicio.
- **Alternativas consideradas:**
  - Hexagonal completa: aísla mejor el dominio, pero agrega interfaces y conversiones para solo 3 entidades.
  - Controller-Service-Repository: es la más rápida, pero las reglas tienden a acumularse en un solo servicio.
- **Decisión:** separar en `api`, `aplicacion`, `dominio` e `infraestructura`.
- **Por qué:** mantiene las reglas aisladas y el código fácil de recorrer, sin una estructura mayor que el problema.
- **Consecuencias y trade-offs:** gano claridad; la separación depende de la disciplina del equipo.
- **Dónde se ve:** paquetes de `com.amparosalud.autorizaciones`.

### D-02 PostgreSQL con Docker
- **Tema:** stack
- **Contexto:** el servicio empieza con 5,4 millones de autorizaciones y el historial debe responder en menos de 300 ms.
- **Alternativas consideradas:**
  - H2 en archivo: no requiere instalación, pero no es un motor de producción.
  - H2 en memoria: es la más simple, pero pierde los datos al reiniciar y consume mucha RAM con ese volumen.
- **Decisión:** PostgreSQL en un contenedor de Docker.
- **Por qué:** simula un escenario más realista y tengo conocimientos en Docker, un ambiente en el que me siento cómodo.
- **Consecuencias y trade-offs:** las mediciones son más representativas; quien ejecute el proyecto necesita Docker.
- **Dónde se ve:** `compose.yaml` y `application.properties`.

### D-03 Esquema versionado con Flyway
- **Tema:** datos
- **Contexto:** los datos se conservan entre reinicios y otro equipo mantendrá la base.
- **Alternativas consideradas:**
  - `schema.sql`: es más simple, pero no registra qué cambios se aplicaron.
  - Hibernate automático: evita escribir SQL, pero da menos control sobre tipos e índices.
- **Decisión:** migraciones SQL numeradas con Flyway.
- **Por qué:** se sabe qué estructura tiene cada base y cómo llegó ahí; los tipos y los índices quedan a la vista.
- **Consecuencias y trade-offs:** agrego una dependencia y cada corrección a algo ya aplicado necesita otra migración.
- **Dónde se ve:** `src/main/resources/db/migration`.

### D-04 Maven Wrapper
- **Tema:** operación
- **Contexto:** el proyecto debe instalarse, ejecutarse y probarse con comandos simples en cualquier equipo.
- **Alternativas consideradas:**
  - Maven instalado: deja el repositorio más limpio, pero cada persona debe instalarlo y las versiones pueden diferir.
  - Gradle: compila más rápido en proyectos grandes, pero aquí la diferencia casi no se notaría.
  - Compilar dentro de Docker: no exige Java, pero es más lento y complica las pruebas con contenedores.
- **Decisión:** usar el wrapper `mvnw`.
- **Por qué:** es lo más práctico para este ejercicio y para quien lo evalúa: no hay que instalar Maven.
- **Consecuencias y trade-offs:** agrego tres archivos al repositorio y la primera ejecución necesita internet.
- **Dónde se ve:** `mvnw`, `mvnw.cmd` y `.mvn/wrapper`.

## Lo que dejé fuera y por qué

## Si tuviera más tiempo

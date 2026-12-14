# Semana 6: cobertura de pruebas y quality gate de SonarCloud

## Objetivos

Requisitos de avance de la semana:

4. Usar una herramienta para determinar el porcentaje de cubrimiento inicial de las pruebas unitarias desarrolladas la semana anterior, para las capas de frontend y backend.
5. Desarrollar pruebas unitarias para alcanzar al menos el 90 % de cubrimiento en cada una de las capas (frontend y backend).
6. Ejecutar nuevamente la herramienta, para demostrar que se cumple con al menos el 90 % de cubrimiento.
7. Validar que todas las pruebas funcionan correctamente para las capas frontend y backend.

Objetivo adicional: dejar en verde el quality gate de SonarCloud en `master`.

### Por qué falla el quality gate en `master` y no falló en el PR #12

SonarCloud evalúa el "código nuevo" de forma distinta según lo que analiza:

| | PR #12 (`fix/snyk-dependencias`) | `master` después del merge |
|---|---|---|
| Qué cuenta como código nuevo | Solo el diff del PR | Todo lo modificado desde el inicio del período de código nuevo |
| Contenido | Versión de Spring Boot, una línea de `UserService` y documentación | Código desde el 25 de octubre (semana 5, rol admin, JWT...) |
| Issues | 0: pasa | 14: falla (Security C, Reliability C, se exige A) |

El PR no introdujo problemas. El gate de `master` falla por issues acumulados en PRs anteriores.

## Ramas

| Rama | Fases |
|---|---|
| `feature/cobertura-pruebas` | 1, 2 y 4 |
| `fix/sonar-quality-gate` | 3 |

Antes de crear las ramas hay que actualizar el `master` local:

```bash
git checkout master
git pull origin master
```

## Fase 1: medir la cobertura inicial (punto 4)

Esta fase va primero. Las correcciones de Sonar (Fase 3) agregan pruebas; si se hicieran antes, la medición inicial no reflejaría las pruebas de la semana anterior.

### 1.1 Agregar JaCoCo al `pom.xml`

Configurar `jacoco-maven-plugin` con los goals `prepare-agent` y `report`. Hoy el proyecto no tiene herramienta de cobertura. JaCoCo es el estándar en Java y genera un reporte HTML que sirve como evidencia.

### 1.2 Definir las capas frontend y backend

El proyecto no tiene JavaScript. El frontend son vistas Thymeleaf renderizadas por los controladores web. JaCoCo mide código Java, no archivos HTML, así que la cobertura del frontend se mide sobre el código Java que construye las vistas.

| Capa | Clases |
|---|---|
| **Frontend** (capa web/vista) | `HomeController`, `EventController`, `AuthController`, `ProfileController`, `AdminController`, `EventCommunityController`, `EventInteractionController`, `ViewAttributes`, `MediaResponses` |
| **Backend** | Paquetes `service`, `config` (JWT y seguridad), `exception`, `model`, y los controladores `*ApiController` |

Esta división debe confirmarse con el profesor.

### 1.3 Ejecutar la medición inicial

```bash
./mvnw clean verify
```

- Docker debe estar encendido. Sin Docker, los tests de MySQL con Testcontainers se omiten y la cobertura baja.
- Se generan tres reportes: `target/site/jacoco/` (total), `target/site/jacoco-frontend/` y `target/site/jacoco-backend/`. La separación por capa se hace con `includes`/`excludes` en el `pom.xml`, sin mover clases.
- Guardar la evidencia en `docs/evidencia/cobertura/antes/`, con capturas por capa.

### 1.4 Resultado de la medición inicial (2026-12-13)

Ejecución: `./mvnw clean verify` con Docker encendido. Porcentajes truncados como los muestra JaCoCo. 156 pruebas, 0 fallidas, 0 errores, 0 omitidas. JaCoCo 0.8.16.

| Capa | Instrucciones | Ramas | Líneas sin cubrir | Métodos sin cubrir | Clases |
|---|---|---|---|---|---|
| Frontend | 92 % (44 de 575 sin cubrir) | 68 % (12 de 38 sin cubrir) | 5 de 100 | 0 de 29 | 9 |
| Backend | 94 % (183 de 3.654 sin cubrir) | 68 % (99 de 316 sin cubrir) | 14 de 597 | 5 de 236 | 52 |

Lectura: las pruebas de la semana 5 ejecutan casi todo el código (instrucciones > 90 %), pero dejan sin recorrer un tercio de las decisiones (`if`/`else`, validaciones, casos de error). Las ramas son la brecha principal.

**Clases con menor cobertura, frontend** (ordenadas por ramas sin cubrir):

| Clase | Instrucciones | Ramas | Ramas sin cubrir |
|---|---|---|---|
| `EventCommunityController` | 75 % | 12 % | 7 |
| `MediaResponses` | 96 % | 70 % | 3 |
| `EventInteractionController` | 76 % | 75 % | 1 |
| `EventController` | 98 % | 83 % | 1 |

El resto de las clases de frontend (`HomeController`, `AuthController`, `ProfileController`, `AdminController`, `ViewAttributes`) tiene 100 %.

**Clases con menor cobertura, backend** (ordenadas por ramas sin cubrir):

| Clase | Paquete | Instrucciones | Ramas | Ramas sin cubrir |
|---|---|---|---|---|
| `MediaValidator` | service | 87 % | 68 % | 49 |
| `EventShareService` | service | 87 % | 40 % | 13 |
| `EventPublicationForm` | model | 93 % | 60 % | 8 |
| `EventService` | service | 100 % | 79 % | 7 |
| `EventInteractionService` | service | 94 % | 64 % | 5 |
| `RegistrationForm` | model | 95 % | 66 % | 4 |
| `ProfileForm` | model | 93 % | 50 % | 3 |
| `JWTAuthorizationFilter` | config | 99 % | 70 % | 3 |
| `GamerEventsApplication` | raíz | 37 % | n/a | 0 (solo `main`, candidata a exclusión) |

Por paquete en el backend: `service` es el más débil (92 % de instrucciones, 68 % de ramas, 76 de las 99 ramas sin cubrir), seguido de `model` (65 % de ramas) y `config` (75 % de ramas). `exception` tiene 100 %.

## Fase 2: alcanzar al menos 90 % por capa (puntos 5 y 6)

### 2.1 Analizar el reporte inicial

Listar las clases, métodos y ramas sin cubrir. Las pruebas nuevas se escriben según estos datos.

### 2.2 Pruebas unitarias de backend

Pruebas con JUnit 5 y Mockito. Las pruebas actuales son casi todas de integración (`@SpringBootTest`); las unitarias cubren las ramas de error de forma más rápida y directa.

Candidatos:

- `EventShareService`: validación de `PUBLIC_BASE_URL` (esquema, host, usuario, query, fragmento, path).
- `MediaValidator`: archivo vacío, tipo no permitido, límites de tamaño de imagen y video.
- `ApiExceptionHandler`: cada tipo de excepción y su formato `ApiError`.
- `JWTAuthorizationFilter`: token ausente, expirado, mal formado y con firma inválida.
- Servicios de eventos, interacciones, publicación y usuarios: casos de error y de borde.

### 2.3 Pruebas unitarias de frontend

Pruebas con `@WebMvcTest` y MockMvc. Verifican:

- la vista devuelta y los atributos del modelo;
- las redirecciones;
- los errores de validación de formularios;
- lo que se muestra según el rol (`isAdmin`).

### 2.4 Umbral mínimo en el build

Agregar el goal `jacoco:check` con un mínimo de 0.90. Si la cobertura baja de 90 %, el build falla, y así el umbral queda garantizado.

### 2.5 Exclusiones justificadas

Se excluyen de la medición solo las clases sin lógica:

- `GamerEventsApplication` (método `main`);
- `package-info`;
- records sin lógica propia, si corresponde.

Cada exclusión queda documentada en este archivo con su motivo.

### 2.6 Medición final

```bash
./mvnw clean verify
```

Guardar la evidencia en `docs/evidencia/cobertura/despues/`, con capturas por capa.

## Fase 3: corregir el quality gate de SonarCloud

Issues de seguridad y confiabilidad en el código nuevo de `master` (consultados en la API pública de SonarCloud):

| Issue | Veredicto | Acción |
|---|---|---|
| `EventShareService.java:33`: regex `/+$` con backtracking (java:S8786) | Real, menor | Prueba primero; reemplazar la regex por una comprobación con `endsWith("/")`, ya que el path solo puede ser `""` o `"/"` |
| `MediaValidator.java:19`: record `Validated` con `byte[]` (java:S6218) | Real | Prueba primero; sobrescribir `equals`, `hashCode` y `toString` usando `Arrays` |
| `application.properties:16-17`: límite de subida de 20 MB y 21 MB (java:S5693) | Necesario por diseño: los videos mp4 admiten hasta 20 MB | Marcar como "Accept" en SonarCloud, citando el límite que aplica `MediaValidator` |
| `SecurityConfig.java:57`: CSRF desactivado (java:S4502) | Falso positivo: es la cadena `/api/**`, sin estado, con JWT y sin cookies | Marcar como "False positive" en SonarCloud y agregar un comentario en el código |
| 9 templates sin `<title>` (Web:PageWithoutTitleCheck) | Falso positivo: el `<title>` viene de `fragments :: head(...)` | Marcar como "False positive" en SonarCloud |

Nota: los issues de CSRF y de límite de subida son issues normales, no Security Hotspots (el proyecto tiene 0 hotspots); por eso se marcan como "False positive" o "Accept" y no como "Safe".

Templates afectados: `admin`, `community`, `error`, `event-detail`, `event-new`, `events`, `login`, `profile`, `register`.

Resultado esperado: Security A y Reliability A; el quality gate de `master` pasa después del merge.

## Fase 4: validación final (punto 7)

- Ejecutar `./mvnw clean verify` con Docker encendido: todas las pruebas en verde y `jacoco:check` aprobado.
- Capturar el resumen de Surefire (pruebas ejecutadas, fallidas y omitidas).
- Capturar el reporte final de JaCoCo por capa.
- Revisar el quality gate de `master` en SonarCloud después de los merges.

## Decisiones pendientes

1. **Definición de capas.** Confirmar con el profesor que frontend = capa web/vista (controladores que renderizan Thymeleaf) y backend = el resto.
2. **Cobertura en SonarCloud.** SonarCloud usa análisis automático y no importa la cobertura de JaCoCo (por eso el PR #12 mostró 0.0 %). Para verla allí se necesita un workflow de GitHub Actions. Con la cobertura importada, el gate podría exigir un mínimo de cobertura en código nuevo. Recomendación: usar el reporte HTML de JaCoCo como evidencia y dejar la integración con SonarCloud como opcional.

## Estado

- [x] Fase 0: `master` local actualizado
- [x] Fase 1.1: JaCoCo en `pom.xml` (0.8.16, reportes total, frontend y backend)
- [ ] Fase 1.2: capas definidas y confirmadas
- [x] Fase 1.3: medición inicial (ver 1.4); evidencia `antes/` a cargo del usuario
- [ ] Fase 2.1: análisis del reporte inicial
- [ ] Fase 2.2: pruebas de backend
- [ ] Fase 2.3: pruebas de frontend
- [ ] Fase 2.4: `jacoco:check` con mínimo 0.90
- [ ] Fase 2.5: exclusiones documentadas
- [ ] Fase 2.6: medición final y evidencia `despues/`
- [x] Fase 3 (código): regex de `EventShareService` y record de `MediaValidator` corregidos con pruebas; comentario de CSRF en `SecurityConfig`; suite completa 163/163
- [ ] Fase 3 (SonarCloud): marcar CSRF y los 9 templates como False positive y el límite de subida como Accept (requiere permiso Administer Issues)
- [ ] Fase 4: validación final

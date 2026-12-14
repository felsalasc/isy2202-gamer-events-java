# Medición final de cobertura — Semana 8

Ejecución local del 14 de diciembre de 2026, finalizada a las 13:50:19 (America/Santiago).

## Versión y ejecución

- Commit: `db1e4d52b94582d3edc627dde521b9a4af349855`, versión de `origin/master` con las siete pruebas descritas en el informe.
- La configuración de JaCoCo se incorporó en `a1bfe6f` y las siete pruebas y correcciones en `4d4f21d`; ambos cambios forman parte de la versión medida. Esta carpeta registra su verificación final.
- Rama local: `codex/semana8-cobertura-final`.
- Java 17.0.20.1, Spring Boot 4.0.10, JaCoCo 0.8.16 y Docker 29.4.1.
- Comando en PowerShell, con `JAVA_HOME` apuntando al JDK 17 local:

```powershell
./mvnw.cmd '-Dmaven.repo.local=.tools/m2' -U -B -ntp clean verify
```

Las opciones adicionales seleccionan la caché local, reintentan las descargas de Maven y simplifican su salida. La compilación y las pruebas utilizan la configuración del proyecto sin cambios en el código ni en los filtros de cobertura.

## Resultado

`BUILD SUCCESS`, código de salida **0**. Se ejecutaron **163 pruebas en 24 suites**, con **0 fallos, 0 errores y 0 omisiones**, incluidas las pruebas de integración con MySQL 8.4 mediante Testcontainers.

| Capa | Instrucciones iniciales | Instrucciones finales | Ramas iniciales | Ramas finales |
| --- | ---: | ---: | ---: | ---: |
| Frontend, capa web Java | 92% | **92%** (531/575; 92,35%) | 68% | **68%** (26/38; 68,42%) |
| Backend | 94% | **95%** (3538/3708; 95,42%) | 68% | **70%** (230/326; 70,55%) |
| Total | 94% | **95%** (4069/4283; 95,00%) | 68% | **70%** (256/364; 70,33%) |

Los porcentajes enteros siguen el truncamiento del reporte HTML de JaCoCo. Los decimales se calculan a partir de los contadores XML. Los valores iniciales provienen de la medición documentada en `docs/semana-6-cobertura-y-sonar.md` y en el informe compartido por el compañero; esta ejecución corresponde únicamente a la medición final.

Ambas capas superan el 90% de cobertura de instrucciones. La cobertura del frontend se mantuvo y la del backend mejoró. Las ramas quedan por debajo del 90%; este resultado no representa un 90% de cobertura de ramas.

Se conserva la definición del proyecto: frontend corresponde a los nueve controladores y auxiliares Java que preparan las vistas Thymeleaf; backend comprende las otras 52 clases medidas. JaCoCo no instrumenta HTML ni CSS y esta medición no sustituye una revisión visual de las páginas.

## Evidencia

- `01-ejecucion-final.txt`: extracto final del registro, con el resumen de pruebas, los tres reportes y `BUILD SUCCESS`.
- `02-resumen-jacoco-total.png`, `03-resumen-jacoco-frontend.png` y `04-resumen-jacoco-backend.png`: figuras elaboradas a partir de los contadores XML originales e incorporadas al informe como figuras 16 a 18. Cada imagen identifica su fuente y declara que es un resumen gráfico, no una captura del navegador.
- `cobertura-final.csv`: contadores finales de instrucciones, ramas, líneas, métodos y clases.
- `resultado-final.json`: versión, comando, entorno y resultados de esta ejecución.
- `pruebas-finales.csv`: nombre de cada una de las 24 suites, número de pruebas, fallos, errores, omisiones y duración; extraído de los XML de Surefire de la ejecución final.
- `reportes/jacoco/`, `reportes/jacoco-frontend/` y `reportes/jacoco-backend/`: copias de los archivos `jacoco.xml` y `jacoco.csv` originales de los tres reportes. Los contadores respaldan los porcentajes y permiten revisar la cobertura por paquete y clase.

Los reportes HTML pueden regenerarse desde la raíz del proyecto con Java 17 y Docker activo:

```powershell
./mvnw.cmd clean verify
```

En macOS o Linux, utilizar `./mvnw clean verify`. Al terminar, abrir `target/site/jacoco/index.html`, `target/site/jacoco-frontend/index.html` y `target/site/jacoco-backend/index.html`. Los datos de una nueva ejecución deben comprobarse en sus propios reportes.

En el equipo donde se realizó la medición también se conservan los HTML, `jacoco.exec`, los XML completos de Surefire y el registro de Maven en `dist/semana8-cobertura-final/`, además del paquete `dist/semana8-cobertura-final.zip`. La carpeta `dist/` está excluida de Git; la evidencia versionada es la que se enumera arriba.

Las capturas originales del navegador quedan pendientes. Para obtenerlas, abrir los tres reportes HTML y capturar sus tablas con el título y la fila Total. Las figuras incluidas en esta carpeta son resúmenes de los datos reales y están identificadas como tales.

## Incidencias de la ejecución

El primer intento completó las 163 pruebas sin fallos, pero Maven Central cortó la conexión al descargar una dependencia del empaquetado. Se repitió `clean verify` con `-U`; el segundo intento, cuyos resultados se presentan aquí, terminó correctamente. El primer registro se conserva en `.tools/semana8-clean-verify-intento1.log`.

El registro final contiene el mensaje de Surefire `Surefire is going to kill self fork JVM` al agotarse el plazo de cierre de la JVM después de las pruebas. Se conserva el mensaje en la evidencia: los XML de Surefire indican cero fallos, errores y omisiones, y Maven completó posteriormente el empaquetado y los tres reportes con código de salida 0. El aviso de cierre sigue presente.

Esta etapa mide y conserva los resultados de la versión existente. No incorpora pruebas nuevas ni cambia el código de la aplicación.

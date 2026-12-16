# SUSALUD – Plataforma de Analítica de Salud Privada

Aplicación web que muestra indicadores de atenciones de salud privada a partir de datos abiertos de SUSALUD. Un CSV de más de 400,000 registros se procesa con **Apache Spark (PySpark)**, los resultados se guardan como **colecciones de resumen en MongoDB Atlas** y una aplicación **Spring Boot** los consulta para mostrar KPIs y gráficos con carga rápida.

**Demo en vivo:** https://susalud-analitica.onrender.com/

<img width="1917" height="967" alt="image" src="https://github.com/user-attachments/assets/8ca0d21c-077d-43ca-ae7a-24d9e958b2b8" />


## Fuente de datos

- **Origen:** https://www.datosabiertos.gob.pe/dataset/registro-de-datos-de-atenciones-de-la-cobertura-prestacional-de-salud-del-sector-privado
- **Archivo utilizado:** `PCM_BD_atenciones_tedef_2026_octubre.csv`
- **Volumen:** 407,371 registros y 39 columnas (separador `;`)

## Arquitectura

```mermaid
flowchart LR
    A[CSV datos abiertos<br/>407,371 registros] --> B[PySpark<br/>limpieza y agregación]
    B --> C[CSV de resumen]
    C --> D[(MongoDB Atlas<br/>susalud_db)]
    D --> E[Spring Boot<br/>API y vistas]
    E --> F[Gráficos y KPIs<br/>Render + Docker]
```

La idea clave: en lugar de calcular los indicadores en cada consulta sobre 400,000 registros, Spark los **precalcula una sola vez** y la aplicación solo lee colecciones pequeñas, por lo que carga rápido en el despliegue.

## Procesamiento con Apache Spark

El procesamiento se hizo en Python con PySpark (Spark 4.3.0, modo local) en el notebook [`procesamiento.ipynb`](procesamiento.ipynb).

1. **Lectura** del CSV completo (407,371 registros, 39 columnas).
2. **Selección** de 6 campos de trabajo: fecha de nacimiento, fecha de atención, diagnóstico, sexo, ubigeo y tipo de profesional.
3. **Validación de calidad:** conteo de nulos y vacíos por columna (sin nulos en los 6 campos).
4. **Transformaciones:** conversión de fechas (`yyyyMMdd`), cálculo de la edad a la fecha de atención y normalización del diagnóstico (CIE-10) con `upper` y `trim`.
5. **Filtro de edades válidas (0–120):** se conservan 407,205 registros (99.96 %) y se excluyen 166.
6. **Agregaciones:**
   - Atenciones por rango de edad (niños, adolescentes, jóvenes, adultos jóvenes, adultos y adultos mayores).
   - Atenciones por diagnóstico principal.
   - Atenciones por departamento, obtenido del ubigeo de la IPRESS (dos primeros dígitos).
   - Atenciones por mes (`yyyy-MM`).
   - Top 5 de diagnósticos por departamento, con una función de ventana (`row_number`).
   - Atenciones por tipo de profesional.
7. **Control de calidad:** los totales de diagnósticos, departamentos, periodos y profesionales suman 407,371; el de rangos de edad suma 407,205 por el filtro de edades.
8. **Exportación** de cada resultado a CSV y generación de gráficos de apoyo con Matplotlib.

### Principales hallazgos

- El grupo de **30 a 44 años** concentra más atenciones (110,649).
- El diagnóstico más frecuente es **K02.1** (caries de la dentina), con 15,667 atenciones.
- **Lima** reúne 314,132 atenciones, el mayor volumen entre los departamentos.
- **Agosto de 2026** es el mes con más atenciones registradas (205,437).

### Limitaciones

- La fuente no identifica especialidades médicas directamente, por eso se usan tipos de profesional y diagnósticos por departamento como indicadores complementarios.
- Los resultados representan las atenciones registradas en el dataset, no necesariamente todas las atenciones médicas del Perú.

## Base de datos en MongoDB

<img width="1482" height="643" alt="image" src="https://github.com/user-attachments/assets/2960b3a3-fa54-4c3d-8ba7-19aa37473b68" />


### Colecciones utilizadas

La aplicación consume estas colecciones de `susalud_db`:

| Colección | Uso y campos leídos |
|---|---|
| `resumen_edad` | `rango_edad`, `total_atenciones` |
| `resumen_departamento` | `departamento`, `total_atenciones` |
| `tipos_profesionales` | `tipo_profesional`, `total_atenciones` |
| `resumen_diagnosticos` | `diagnostico`, `total_atenciones` |
| `diagnosticos_departamento` | `departamento`, `diagnostico`, `total_atenciones`, `posicion` |
| `diagnosticos_mes_departamento` | `departamento`, `diagnostico`, `periodo` (`YYYY-MM`), `total_atenciones`; incluye `Todos` para el total general |
| `resumen_mes` | `periodo` (`YYYY-MM`), `total_atenciones` |
| `atenciones_octubre` | Registros fuente para KPI, detalles, pacientes, IPRESS y montos |

`atenciones_octubre` usa `VFECPRES_ATE`, `VUBIGEOIPRESS_ATE`,
`VCODIPRESS_FAC`, `VNUMDOCIDEN_ATE`, `VSEXOPAC_ATE`,
`VTOTGASTCUBSIGV_ATE` y `VTOTLIQIAFAS_ATE`, entre otros campos compartidos.
Los nombres visibles de las IPRESS se resuelven con el cruce código-alias de
`src/main/resources/data/clinicas-alias.csv`; los filtros conservan el código
original de `VCODIPRESS_FAC`.
`resumen_edad` no incluye sexo; el análisis por edad muestra el total observado
en vez de repartirlo artificialmente entre hombres y mujeres.

## Vistas del aplicativo

### Panel general y KPIs
<img width="1758" height="860" alt="image" src="https://github.com/user-attachments/assets/07b811a8-9740-4218-b017-6aee2a9e6140" />


### Análisis de Atenciones
<img width="1917" height="881" alt="image" src="https://github.com/user-attachments/assets/115115c2-b6d6-4ca3-b471-80613f34d690" />

### Diagnósticos por departamento y periodo
<img width="1917" height="877" alt="image" src="https://github.com/user-attachments/assets/59cd3ca0-b091-4c05-b69f-d9331538cd9c" />

### Análisis Demográfico
<img width="1917" height="890" alt="image" src="https://github.com/user-attachments/assets/30f67989-f25c-437e-a485-bd8678afa5c1" />

### Análisis Geográfico
<img width="1698" height="862" alt="image" src="https://github.com/user-attachments/assets/a0fb325a-7702-4b3a-931a-0f095241c30e" />

### Análisis Financiero
<img width="1917" height="871" alt="image" src="https://github.com/user-attachments/assets/05a7a1ad-614e-4b94-9a79-eb8db258ca3f" />

### Reportes
<img width="1915" height="866" alt="image" src="https://github.com/user-attachments/assets/9f1d8d71-0729-4140-ad59-51e094860c4b" />
<img width="1917" height="967" alt="image" src="https://github.com/user-attachments/assets/825ee3f8-169d-46f6-ac8b-cbde73343a20" />


## Tecnologías

Java · Spring Boot · MongoDB Atlas · Apache Spark (PySpark) · Python · Docker · Render

## Ejecutar

```
mvn spring-boot:run
```

Luego abre http://localhost:8089

### Conexión a MongoDB Atlas

El modo predeterminado es `REAL` y la URI configurada para Spring debe apuntar a
`susalud_db`. Puedes definir `MONGODB_URI` en el entorno para sobreescribir la
configuración local; evita guardar credenciales en el repositorio.

En PowerShell:

    $env:MONGODB_URI = "mongodb+srv://<usuario>:<clave>@<cluster>/susalud_db?retryWrites=true&w=majority"
    mvn spring-boot:run

La cuenta de MongoDB debe tener acceso de lectura a la base, y la IP de ejecución
debe estar permitida en la configuración de red de Atlas.

Para usar datos simulados, cambia `susalud.modo` a `DEMO` en
`src/main/resources/application.properties`.

## Desplegar en Render

1. Crea un **Web Service** desde el repositorio y selecciona **Docker** como entorno.
2. Deja `Dockerfile` como ruta del archivo Docker.
3. En las variables de entorno del servicio, configura `MONGODB_URI` con la URI
   de Atlas apuntando a `susalud_db`.

La imagen activa el perfil `prod`; `application.properties` local no se copia al
contexto Docker ni al JAR de producción. La aplicación escucha en la variable
`PORT` de Render (con `10000` como valor predeterminado).

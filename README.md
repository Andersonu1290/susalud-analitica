# SUSALUD – Plataforma de Analítica de Salud Privada

Ejecutar: `mvn spring-boot:run` → http://localhost:8089

## Conexión a MongoDB Atlas
El modo predeterminado es `REAL` y la URI configurada para Spring debe apuntar a
`susalud_db`. Puedes definir `MONGODB_URI` en el entorno para sobreescribir la
configuración local; evita guardar credenciales en el repositorio.

En PowerShell:

    $env:MONGODB_URI = "mongodb+srv://<usuario>:<clave>@<cluster>/susalud_db?retryWrites=true&w=majority"
    mvn spring-boot:run

La cuenta de MongoDB debe tener acceso de lectura a la base, y la IP de ejecución
debe estar permitida en la configuración de red de Atlas.

## Desplegar en Render
1. Crea un **Web Service** desde el repositorio y selecciona **Docker** como entorno.
2. Deja `Dockerfile` como ruta del archivo Docker.
3. En las variables de entorno del servicio, configura `MONGODB_URI` con la URI
   de Atlas apuntando a `susalud_db`.

La imagen activa el perfil `prod`; `application.properties` local no se copia al
contexto Docker ni al JAR de producción. La aplicación escucha en la variable
`PORT` de Render (con `10000` como valor predeterminado).

## Colecciones utilizadas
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

Para usar datos simulados, cambia `susalud.modo` a `DEMO` en
`src/main/resources/application.properties`.

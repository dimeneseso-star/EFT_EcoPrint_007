# EcoPrint · DSY1102 · Sección 007

Aplicación de escritorio (JavaFX + MySQL) para registrar, consultar, editar y eliminar
órdenes de impresión (documentos y afiches) de un centro de impresión ficticio.

Integrantes: Javier Quiñelen, Diego Meneses

## Cómo ejecutarla

1. Abrir la carpeta con `pom.xml` en IntelliJ IDEA (JDK 21) y dejar que Maven sincronice.
2. Iniciar MySQL/MariaDB (en XAMPP, solo el módulo MySQL; Apache solo si usas phpMyAdmin).
3. Ejecutar en este orden:
   - `sql/01_crear_bd.sql` (crea la base `ecoprint` y las tablas; borra las anteriores)
   - `sql/02_datos_prueba.sql` (clientes y órdenes ficticias)
4. Revisar usuario, clave y puerto en `config/DatabaseConnection.java`
   (por defecto: `root`, sin clave, puerto 3306).
5. Probar la conexión ejecutando `cl.duocuc.ecoprint.config.TestConexion`.
6. Ejecutar `cl.duocuc.ecoprint.Launcher` (o `mvn javafx:run`).

Si aparece `No suitable driver`, recarga Maven; si persiste, agrega
`requires com.mysql.cj;` en `module-info.java`.

## Arquitectura

```
model/        Cliente, OrdenImpresion (abstracta), Documento, Afiche, Estado, Resumible
exception/    ValidacionException (reglas de negocio), PersistenciaException (BD)
config/       DatabaseConnection (parámetros centralizados, abrir/cerrar), TestConexion
dao/          ClienteDAO, OrdenDAO (interfaces) + implementaciones MySQL (sin JOIN)
repository/   EcoPrintRepository: único punto de acceso del controlador; reglas R2
controller/   MainController, OrdenFormController, ClienteFormController
view/         Vistas (carga de FXML, CSS y diálogos) + recursos FXML/CSS
```

- **Sin JOIN:** `OrdenMySqlDAO` lee la fila común, los datos de `documento`/`afiche` y el
  cliente con consultas separadas y los une en Java.
- **Base de datos normalizada:** `cliente`, `orden_impresion` (atributos comunes),
  `documento` y `afiche` (subtipos, misma clave que la orden). Ver `docs/MER.png`.
- **Repository:** recibe los DAO por su interfaz; los controladores solo hablan con él.
- **R2:** máximo 5 órdenes por cliente; al editar solo se revisa si cambia el cliente y no
  se cuenta la orden editada.
- **I2:** filas de la tabla con color distinto según el estado.

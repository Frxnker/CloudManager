# CloudManager

CloudManager es una aplicación de escritorio desarrollada en Java con interfaz gráfica Swing para gestionar archivos y carpetas de usuario. Está diseñada para funcionar con una base de datos MySQL y conserva copias de seguridad locales para restaurar datos si el contenedor de la base de datos se detiene.

## Características

- Registro y login de usuarios.
- Gestión de archivos y carpetas por usuario.
- Soporte para favoritos y papelera.
- Guardado de información en MySQL.
- Respaldo local en `backups/` para recuperación cuando MySQL no esté disponible.
- Interfaz de usuario con estilo personalizado y mensajes de alerta consistentes.

## Estructura del proyecto

- `src/` - Código fuente Java.
  - `com.cloudmanager` - Clase principal y arranque.
  - `com.cloudmanager.dao` - Acceso a datos y respaldo.
  - `com.cloudmanager.gui` - Interfaz gráfica.
  - `com.cloudmanager.model` - Modelos de datos.
  - `com.cloudmanager.ui` - Tema y estilos.
- `bin/` - Clases compiladas.
- `backups/` - Copias de seguridad de usuario.
- `BD/CloudManager.sql` - Script o copia de la base de datos.
- `config.properties` - Configuración de tema y ajustes.
- `storage/` - Archivos de ejemplo o utilidades adicionales.

## Requisitos

- Java JDK 21 o superior.
- MySQL instalado y ejecutándose.
- Base de datos `programacion` creada.

## Configuración de la base de datos

El proyecto usa los datos de conexión definidos en `src/com/cloudmanager/dao/DBConexion.java`:

- URL: `jdbc:mysql://localhost:3307/programacion`
- Usuario: `daw1b`
- Contraseña: `Daw1B$`

Asegúrate de que MySQL esté corriendo en el puerto `3307` y que la base de datos `programacion` exista.

## Compilación

Desde la raíz del proyecto ejecuta:

```bash
javac -d bin src/com/cloudmanager/*.java src/com/cloudmanager/dao/*.java src/com/cloudmanager/gui/*.java src/com/cloudmanager/model/*.java src/com/cloudmanager/ui/*.java
```

## Ejecución

Después de compilar, ejecuta la aplicación con:

```bash
java -cp bin com.cloudmanager.Main
```

## Backup local

- El programa guarda respaldos de usuario en `backups/`.
- Al arrancar, intenta restaurar datos desde estos backups si la conexión a MySQL no está disponible.

## Mejores prácticas

- Levanta el contenedor o servicio MySQL antes de iniciar la aplicación.
- Si recibes un error de conexión, revisa que la base de datos esté activa y los credenciales sean correctos.
- Usa `backups/` como respaldo de emergencia cuando el contenedor se detenga.

## Notas

- La interfaz está construida con Swing y el estilo visual se maneja desde `src/com/cloudmanager/ui/Theme.java`.
- Los diálogos de alerta se muestran con componentes personalizados para mantener una estética uniforme.

---

### Autor

CloudManager desarrollado como proyecto de curso de programación y computación en la nube.

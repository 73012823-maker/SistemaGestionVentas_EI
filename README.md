# Sistema de Gestión de Ventas

## 1. Descripción del proyecto

El Sistema de Gestión de Ventas es una aplicación de escritorio desarrollada en Java que permite administrar clientes, productos y ventas mediante una interfaz gráfica.

El proyecto aplica los principios de Programación Orientada a Objetos (POO), el uso de colecciones y la conexión a una base de datos mediante JDBC.

## 2. Funcionalidades

- Registro, consulta, búsqueda, edición y eliminación de clientes.
- Registro y consulta de productos físicos y digitales.
- Edición y eliminación de productos.
- Registro de ventas con varios productos.
- Cálculo automático de importes y descuentos.
- Validación y actualización del stock.
- Consulta del historial de ventas.
- Visualización del detalle de cada venta.
- Panel principal con indicadores del sistema.

## 3. Tecnologías utilizadas

- Java (proyecto configurado para Java 17 o superior; se recomienda JDK 21).
- IntelliJ IDEA.
- Maven.
- Java Swing para la interfaz gráfica.
- JDBC para la conexión con la base de datos.
- MySQL Connector/J 9.3.0.
- MySQL Server o MariaDB.

## 4. Requisitos para ejecutar el proyecto

Antes de ejecutar el sistema, se debe contar con:

1. JDK 17 o superior (recomendado JDK 21).
2. IntelliJ IDEA u otro entorno compatible con proyectos Maven.
3. Maven (se puede utilizar el Maven integrado en IntelliJ IDEA).
4. Un servidor de base de datos MySQL o MariaDB compatible.
5. El servidor de base de datos iniciado y accesible desde el equipo.

**Importante:** MySQL Workbench no es obligatorio. Es una herramienta opcional para administrar visualmente las bases de datos.

## 5. Opciones para utilizar la base de datos

El proyecto permite trabajar con dos alternativas de servidor:

### Alternativa A: MySQL Server

Se puede instalar MySQL Server y utilizar MySQL Workbench para administrar la base de datos.

Configuración predeterminada:

- Servidor: localhost
- Puerto: 3306
- Base de datos: sistema_ventas

### Alternativa B: XAMPP

También se puede utilizar el servidor de base de datos incluido en XAMPP.

En las versiones actuales, XAMPP suele incluir MariaDB. Este servidor es compatible con muchas operaciones de MySQL, aunque se recomienda probar las funcionalidades del proyecto con la versión instalada.

Pasos:

1. Abrir el panel de control de XAMPP.
2. Iniciar el servicio MySQL.
3. Verificar el puerto configurado para el servidor.
4. Crear o importar la base de datos `sistema_ventas` mediante phpMyAdmin o una herramienta compatible.
5. Configurar la conexión del proyecto con el puerto correspondiente.

Por ejemplo, si el servidor utiliza el puerto 3307, la URL de conexión debe ajustarse:

`jdbc:mysql://localhost:3307/sistema_ventas`

Si utiliza el puerto 3306, se mantiene la configuración predeterminada.

**Nota:** No se deben iniciar simultáneamente dos servidores de base de datos que intenten utilizar el mismo puerto.

## 6. Configuración de la base de datos

El proyecto incluye el script SQL en la siguiente ubicación:

`database/sistema_ventas.sql`

Para configurar la base de datos por primera vez:

1. Iniciar el servidor MySQL o MariaDB.
2. Abrir MySQL Workbench, phpMyAdmin u otra herramienta de administración.
3. Ejecutar el script SQL para crear la base de datos y sus tablas.
4. Verificar que exista la base de datos `sistema_ventas`.

**Importante:** Si la base de datos ya existe y contiene información, no se debe ejecutar nuevamente un script que pueda recrear, eliminar o sobrescribir tablas o registros. Se debe conservar la base existente.

## 7. Configuración de la conexión

La conexión a la base de datos se configura en:

`src/main/java/com/gestionventas/config/Conexion.java`

Se deben verificar los siguientes datos:

- Dirección del servidor.
- Puerto.
- Nombre de la base de datos.
- Usuario.
- Contraseña.

Ejemplo de URL de conexión para el puerto 3306:

`jdbc:mysql://localhost:3306/sistema_ventas?useSSL=false&serverTimezone=America/Lima`

Si se utiliza otro puerto, se debe modificar el número correspondiente.

Cada usuario debe configurar sus propias credenciales. No se deben publicar contraseñas personales en GitHub.

## 8. Cómo clonar y ejecutar el proyecto desde GitHub

1. Ingresar al repositorio de GitHub.
2. Seleccionar la opción **Code**.
3. Copiar la dirección HTTPS del repositorio.
4. Abrir IntelliJ IDEA.
5. Seleccionar **Get from VCS**.
6. Pegar la dirección del repositorio.
7. Seleccionar la carpeta donde se guardará el proyecto.
8. Esperar a que IntelliJ IDEA cargue las dependencias de Maven.
9. Verificar la configuración de la conexión a la base de datos.
10. Iniciar el servidor MySQL o MariaDB.
11. Ejecutar la clase `Main.java`.

## 9. Estructura del proyecto

```text
SistemaGestionVentas
│
├── database
│   └── sistema_ventas.sql
│
├── src
│   └── main
│       └── java
│           └── com
│               └── gestionventas
│                   ├── config
│                   │   └── Conexion.java
│                   ├── dao
│                   ├── modelo
│                   ├── servicio
│                   ├── vista
│                   └── Main.java
│
├── pom.xml
└── README.md
```

## 10. Conceptos de Programación Orientada a Objetos aplicados

El proyecto incorpora los siguientes conceptos:

- **Clases y objetos:** representación de clientes, productos y ventas.
- **Herencia:** utilización de clases base y clases derivadas.
- **Encapsulamiento:** protección y control del acceso a los atributos.
- **Polimorfismo:** comportamiento especializado de los tipos de productos.
- **Abstracción:** definición de clases abstractas para representar entidades generales.
- **Colecciones:** utilización de estructuras como `List` y `ArrayList` para gestionar información.
- **Procesamiento de datos:** operaciones de búsqueda, recorrido, filtrado y ordenamiento.

## 11. Persistencia de datos

La aplicación utiliza JDBC para comunicarse con la base de datos.

Se aplican operaciones SQL para:

- Registrar información.
- Consultar registros.
- Actualizar datos.
- Eliminar registros.
- Registrar ventas y sus respectivos detalles.

También se utilizan consultas parametrizadas mediante `PreparedStatement` y transacciones para mantener la consistencia de las operaciones de venta.

## 12. Consideraciones importantes

- El servidor de base de datos debe estar iniciado antes de ejecutar la aplicación.
- El puerto configurado en el proyecto debe coincidir con el puerto del servidor.
- Cada usuario debe utilizar sus propias credenciales.
- No es obligatorio instalar MySQL Workbench.
- Se puede utilizar XAMPP, verificando la compatibilidad de MariaDB y la configuración de conexión.
- El proyecto necesita acceso a la base de datos para utilizar sus funcionalidades de persistencia.
- La primera ejecución requiere configurar la base de datos.

## 13. Autoría

Evaluacion Integral - Programación Orientada a Objetos.

## Integrantes

- Sebastian Borda Ojeda
- Adrian Basurco Castro
- Ammy Illescas Carbajal
- Jorge Adrian Illescas Carbajal
- Rodrigo Sifuentes Alza

## Repositorio GitHub:
https://github.com/73012823-maker/SistemaGestionVentas_EI.git

## Curso: 
Programación Orientada a Objetos.

## Video de exposición:
https://youtu.be/gUejOE4jUjA

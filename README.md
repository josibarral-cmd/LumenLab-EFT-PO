# LumenLab — Sistema de Gestión de Órdenes de Fabricación (EFT)

Aplicación de escritorio desarrollada en **Java 21**, **JavaFX (patrón MVC)** y **MySQL (JDBC / DAO / Repository)** para la administración integral de órdenes de impresión 3D y corte láser.

## Integrantes
* **Integrante 1:** jose ibarra luan
* **Integrante 2:** [vicente coffre]

## Arquitectura y Entregables
* **Modelo (POO):** Jerarquía abstracta `Orden` con subclases `OrdenImpresion3D` y `OrdenCorteLaser`, aplicando herencia, encapsulamiento y polimorfismo.
* **Persistencia (JDBC):** Conexión a base de datos MySQL mediante patrón DAO (`OrdenDAO`, `OrganizacionDAO`) con consultas parametrizadas (`PreparedStatement`) y capa `OrdenRepository`.
* **Vista y Controlador (JavaFX):** Interfaces gráficas en FXML con hojas de estilo CSS y filtrado dinámico en tiempo real.
* **Base de Datos:** Script de creación y datos de prueba en `sql/lumenlab_mysql.sql` y Modelo Entidad-Relación en `MER.png`.

## Requisitos de Ejecución
* JDK 21 y Apache NetBeans con soporte Maven.
* Servidor MySQL / MariaDB (XAMPP) activo en el puerto `3307`.
* Scene Builder (opcional para visualizar vistas `.fxml`).

## Instrucciones de Instalación y Prueba
1. Clonar o descargar el repositorio en una carpeta local.
2. En XAMPP, iniciar los servicios **Apache** y **MySQL** y abrir `http://localhost/phpmyadmin`.
3. Importar el script `sql/lumenlab_mysql.sql` para generar la base de datos `lumenlab` y sus tablas `organizacion` y `orden`.
4. Verificar las credenciales de conexión en `src/main/java/cl/duoc/lumenlab/datos/ConexionBD.java` (usuario `root`, puerto `3306`).
5. Abrir el proyecto en NetBeans (**File -> Open Project**) y ejecutar con Maven (`javafx:run`).

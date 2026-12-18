# LumenLab — Proyecto de práctica EFT (NO es una entrega para el examen)

Aplicación didáctica de escritorio para organizar trabajos de impresión 3D y corte láser. **No presenta un caso aprobado por docente, no tiene historial de Git real y no debe entregarse como trabajo propio.** La pauta de la EFT prohíbe la IA para el encargo evaluado.

## Requisitos
- JDK 21; Apache NetBeans con Maven; acceso a internet la primera vez para descargar JavaFX y el conector.
- XAMPP (MySQL/MariaDB) u otro servidor MySQL compatible.
- Scene Builder es opcional para estudiar/editar los FXML incluidos; la EFT sí evalúa diseñar vistas FXML.

## Cómo probarlo en Windows
1. Extrae el ZIP en una carpeta (no abras el archivo ZIP como proyecto).
2. En XAMPP inicia **MySQL** y **Apache**. Abre `http://localhost/phpmyadmin`.
3. Importa `sql/lumenlab_mysql.sql` desde la página principal de phpMyAdmin. **ATENCIÓN: elimina una base llamada `lumenlab` si existe.**
4. Comprueba que hay una base `lumenlab` con dos tablas: `organizacion` y `orden`.
5. Revisa `src/main/java/cl/duoc/lumenlab/datos/ConexionBD.java`: puerto `3306`, usuario `root` y contraseña vacía son los valores de ejemplo; ajústalos a tu instalación.
6. En NetBeans, **File → Open Project**, selecciona esta carpeta (contiene `pom.xml`).
7. Usa internet para que Maven descargue las dependencias. Luego ejecuta `mvn clean javafx:run` (o configura el objetivo `javafx:run` en NetBeans).
8. Crea una orden 3D `ORD-0001` asociada a **Centro Educativo Nube**. Prueba también una orden de corte láser `ORD-0002`.
9. En phpMyAdmin comprueba `SELECT * FROM lumenlab.orden;` y vuelve a abrir la aplicación para verificar que persistió.

## Qué practicar
- **RF1:** abre el formulario secundario. Puedes usar una organización existente o registrar una ficticia en el mismo formulario.
- **RF2:** comprueba código, tipo, organización, estado y costo en la tabla.
- **RF3:** escribe código o nombre de organización; filtra en tiempo real.
- **RF4:** selecciona y edita; el código es inmutable.
- **RF5:** selecciona, confirma y elimina.
- **RF6:** alterna el tipo para habilitar sus propios campos.
- **RF7:** cambia una regla de color en `estilos.css`.
- **RF8:** comprueba la persistencia en la base, sin JSON.
- **R1 de práctica:** el estado solo puede avanzar al siguiente; al llegar a Finalizada no se puede editar ni eliminar.
- **I3 de práctica:** combina búsqueda con selector de tipo.

## Prueba de modelo sin interfaz
Puedes compilar el paquete `modelo` con JDK 21 sin Maven ni JavaFX, usando el script `scripts/comprobar_modelo.sh` en Bash o ejecutando las clases con NetBeans. Este ejercicio valida el polimorfismo y las reglas de rango.

## Qué NO cubre este ejemplo
- No reproduce un caso aprobado por el docente ni la variante que te tocó a ti: para eso necesitas la aprobación y el sorteo oficiales.
- No tiene commits reales de dos integrantes. **No se deben fabricar commits para aparentar colaboración.**
- No he ejecutado el proyecto con un servidor XAMPP/JavaFX real en este entorno; deberás verificar el flujo de punta a punta en tu equipo.
- El alta de organización y orden usa dos transacciones independientes; una mejora de nivel avanzado sería hacer ambas inserciones atómicas.

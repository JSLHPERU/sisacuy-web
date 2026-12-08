# SISACUY - Sistema Integral de Administración Zootécnica y Comercial de Cuyes

Aplicación web empresarial desarrollada en **Java EE (Servlets 3.0, JSF 2.2, BootFaces, Bootstrap 5.3)** y **MySQL** para la **Granja de Cuyes LERIHUIRA** (Tayacaja, Huancavelica), como Proyecto Final de la asignatura **Desarrollo Web Integrado — Universidad Tecnológica del Perú (UTP)**.

## Autor
* **Julio Simeón Lázaro Huamán** (Código U23328600)

## Stack Tecnológico
* **Backend:** Java 8+, Servlets 3.0 (API REST JSON), JSF 2.2 (Mojarra 2.2.20), JDBC Singleton
* **Frontend:** HTML5, Bootstrap 5.3, BootFaces 1.5, Bootstrap Icons
* **Base de Datos:** MySQL (`sisacuy_db`) con seguridad de contraseñas mediante **BCrypt**
* **Reportes y Pruebas:** Apache POI (Excel `REP001`), JUnit 5 (TDD), Javadoc
* **Servidor y Build:** Apache Tomcat 7.0.107, Apache Maven 3.9

## Módulos Implementados
1. **Autenticación Inteligente (`login.xhtml`):** Validación BCrypt y detección automática de rol (`Administrador`, `Operario`, `Veterinario`).
2. **Control de Galpones y Pozas (`dashboard_pozas.html` / `.xhtml`):** Monitoreo de aforo en tiempo real, pesaje manual en balanza, traslado entre pozas y exportación Excel (`REP001`).
3. **Empadre y Genética (`empadre.html`):** Validación automática de consanguinidad y cálculo de fecha probable de parto (+67 días).
4. **Sanidad y Mermas (`sanidad.html`):** Aislamiento en enfermería, altas médicas, bajas por mortalidad y bitácora clínica.
5. **Registro Táctil de Partos (`campo_movil.html`):** Interfaz móvil de galpón para camadas y proyección de destete (+14 días).
6. **Gestión Comercial y Saca (`ventas_saca.html`):** Selección de ejemplares aptos ($\ge 900\text{ g}$), liquidación y descuento automático de inventario.
7. **Seguridad y Continuidad Operativa (`backup.html`):** Generación de respaldo `.sql` (DDL + DML) y restauración completa de base de datos.

## Credenciales de Prueba (Contraseña: `123456`)
* **Administrador:** `U23328600`
* **Operario de Galpón:** `operario1`
* **Veterinario:** `vet1`
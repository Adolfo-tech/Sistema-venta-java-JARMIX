# Sistema de Punto de Venta (POS) - JARMIX

![Java](https://img.shields.io/badge/Java-17%2B%20%2F%2021%20LTS-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![SQL Server](https://img.shields.io/badge/SQL%20Server-2019%20%2F%202022-CC2927?style=for-the-badge&logo=microsoftsqlserver&logoColor=white)
![NetBeans](https://img.shields.io/badge/Apache%20NetBeans-IDE%2023-1B6AC6?style=for-the-badge&logo=apachenetbeanside&logoColor=white)
![GUI](https://img.shields.io/badge/GUI-Java%20Swing-blue?style=for-the-badge)

Sistema de Punto de Venta (POS) de escritorio desarrollado en **Java** y **Microsoft SQL Server** para **Jarcería Mixta (JARMIX)**, negocio ubicado en el centro de Tlapa de Comonfort, Guerrero. El sistema automatiza el registro de productos, el control de inventarios, el proceso de ventas en caja, la impresión de tickets térmicos y la generación de reportes en PDF, sustituyendo los procesos manuales en libretas.

---

## Tabla de contenidos
- [Características y módulos](#-características-y-módulos)
- [Arquitectura y estructura del código](#-arquitectura-y-estructura-del-código)
- [Tecnologías y dependencias](#-tecnologías-y-dependencias)
- [Base de datos](#-base-de-datos)
- [Requisitos de hardware y software](#-requisitos-de-hardware-y-software)
- [Instalación y despliegue](#-instalación-y-despliegue)
- [Equipo de desarrollo y contacto](#-equipo-de-desarrollo-y-contacto)

---

## Características y módulos

El sistema integra las siguientes funcionalidades principales:

- **Seguridad (`Login`)**: Pantalla de autenticación que valida usuario y contraseña antes de dar acceso a la interfaz principal del sistema.
- **Registro de Productos y Departamentos**:
  - Alta y eliminación de departamentos (categorías).
  - Registro de nuevos productos con código de barras, nombre, modalidad de venta (**Unidad** o **Kit**), costo, precio de venta y departamento asociado.
  - Eliminación de productos mediante lectura de código de barras.
- **Control de Inventario**:
  - Consulta de existencias mediante escaneo de código de barras.
  - Entradas y salidas manuales (agregar o restar stock) con actualización inmediata en la base de datos.
  - **Reporte de inventario en PDF**: Filtrado por departamento o general, mostrando el costo total del inventario y la cantidad de productos.
- **Módulo de Ventas y Cobro**:
  - Registro rápido de productos mediante lector de código de barras.
  - Ajuste manual de cantidades (agregar o restar) sin necesidad de reescanear.
  - Cancelación de productos individuales o de la venta completa con devolución automática de stock.
  - Cálculo automático de total y cambio en cobros en efectivo.
  - Dos opciones de cierre: **Cobrar e imprimir ticket** (impresora térmica) o **Cobrar y solo registrar**.
  - **Integridad transaccional**: Control explícito con `setAutoCommit(false)`, `commit()` y `rollback()` para evitar ventas incompletas o descuadres de stock.
- **Gestión de Ventas**:
  - Consulta histórica filtrada por día o por mes.
  - Visualización detallada de los productos vendidos por folio.
  - Cálculo automático de **Ganancia** y **Total** de ventas.
  - Exportación del **Reporte de Ventas en PDF**.

---

## Arquitectura y estructura del código

El proyecto sigue una arquitectura cliente-servidor de escritorio en capas (**Modelo-Vista-DAO**):

```text
Sistema-venta-java-JARMIX/
└── src/
    ├── Vista/
    │   ├── Login.java          # Ventana de inicio de sesión y validación de credenciales
    │   └── Sistema.java        # Interfaz principal (JTabbedPane), cobro, tickets y reportes PDF
    └── Modelo/ (o DAO)
        ├── Conexion.java       # Gestión de conexión JDBC hacia SQL Server
        ├── Productos.java      # Entidad de dominio para productos
        ├── proDAO.java         # Operaciones CRUD y actualización de stock
        ├── Departamento.java   # Entidad de dominio para departamentos
        └── depDAO.java         # Operaciones CRUD para departamentos
```

---

## Tecnologías y dependencias

- **Lenguaje y Entorno:** Java (JDK 17 / JDK 21 LTS) en Apache NetBeans IDE 23.
- **Interfaz gráfica:** Java Swing (`JFrame`, `JTabbedPane`, `JTable`, `JOptionPane`, `JFileChooser`).
- **Base de datos:** Microsoft SQL Server Express 2019 / 2022 con SQL Server Management Studio (SSMS) 19.
- **Librerías externas (`.jar`):**
  - `mssql-jdbc-*.jar` — Controlador oficial JDBC de Microsoft para SQL Server.
  - `itextpdf-5.x.x.jar` — Generación de reportes de inventario y ventas en formato PDF.
  - `jcalendar-*.jar` — Selector de fecha para el filtrado diario en Gestión de ventas.
- **Servicios de impresión:** `javax.print` para envío directo de tickets a impresora térmica.

---

## Base de datos

El modelo relacional en SQL Server consta de cuatro tablas normalizadas:

| Tabla | Descripción | Campos principales |
| :--- | :--- | :--- |
| **`Departamentos`** | Categorías o áreas de la tienda | `id` (PK), `nombre` |
| **`Productos`** | Catálogo maestro y stock actual | `id` (PK), `codigoBarras` (UNIQUE), `producto`, `unidadKit` (`'U'`/`'K'`), `costo`, `precio`, `departamentoId` (FK), `stock` |
| **`Ventas`** | Encabezado de cada transacción | `id` (PK), `fechaHora`, `total` |
| **`DetalleVentas`** | Desglose por producto vendido | `id` (PK), `ventaId` (FK), `productoId` (FK), `codigoBarras`, `nombreProducto`, `cantidad`, `precioUnitario`, `subtotal` |

---

## Requisitos de hardware y software

| Componente | Especificación mínima | Especificación recomendada |
| :--- | :--- | :--- |
| **Procesador** | Intel Core i3 / AMD Ryzen 3 (2.0 GHz) | Intel Core i5 / AMD Ryzen 5 o superior |
| **Memoria RAM** | 4 GB | 8 GB o superior |
| **Almacenamiento** | 250 GB HDD (10 GB libres) | 256 GB SSD o superior |
| **Sistema Operativo** | Windows 10 (64 bits) | Windows 10 / 11 Pro (64 bits) |
| **Periféricos** | Teclado, mouse, monitor (1366x768) | Lector de código de barras USB HID y impresora térmica (58 mm / 80 mm) |

---

## Instalación y despliegue

1. **Clonar el repositorio**
   ```bash
   git clone [https://github.com/Adolfo-tech/Sistema-venta-java-JARMIX.git](https://github.com/Adolfo-tech/Sistema-venta-java-JARMIX.git)
   ```

2. **Configurar la base de datos (SQL Server)**
   - Abre **SQL Server Management Studio 19** e inicia sesión en tu instancia local (`localhost` o `SQLEXPRESS`).
   - Crea la base de datos del proyecto y ejecuta el script DDL para crear las tablas: `Departamentos`, `Productos`, `Ventas` y `DetalleVentas`.
   - En **SQL Server Configuration Manager**, verifica que el protocolo **TCP/IP** esté habilitado (puerto predeterminado `1433`).

3. **Configurar y compilar en NetBeans**
   - Abre el proyecto en **Apache NetBeans IDE 23**.
   - Asegúrate de que las librerías `.jar` (`mssql-jdbc`, `itextpdf`, `jcalendar`) estén correctamente agregadas en *Libraries* (Classpath).
   - Ajusta los parámetros de conexión (URL, usuario y contraseña de SQL Server) en la clase `Conexion.java`.
   - Ejecuta **Clean and Build** para generar el archivo ejecutable `.jar` dentro de la carpeta `/dist`.

4. **Configurar periféricos (opcional)**
   - Conecta el **lector de código de barras USB** en modo emulación de teclado (HID) con salto de línea `Enter` automático.
   - Instala el controlador de la **impresora térmica de tickets** y establécela como impresora predeterminada en Windows.

---

## Equipo de desarrollo y contacto

Proyecto desarrollado en el **Tecnológico Nacional de México — Instituto Tecnológico Superior de la Montaña (ITSM)**, carrera de Ingeniería en Sistemas Computacionales (Asignatura: *Verificación y Validación del Software*, Grupo 9° A).

- **Adolfo Ramírez León** (`S22120066`) — [@Adolfo-tech](https://github.com/Adolfo-tech)
- **Jose Rafael Florentino Estrada** (`S22120024`)
- **Jesús Tadeo Rojas Portillo** (`S22120078`)

**Docente:** M.T.I. Raúl Cruz Romero  
**Soporte y contacto:** `s22120066@itsm-tlapa.edu.mx`

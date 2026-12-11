# 🍔 FastEatITQ - Sistema de Pedidos Anticipados para Cafetería

**Asignatura:** Tópicos Avanzados de Programación (SCD-1027)  
**Institución:** TecNM Campus Querétaro (Plantel Centro)  
**Periodo:** Agosto - Diciembre 2026  
**PRD Seleccionado:** 4. FastEat (Pedidos Anticipados para Cafetería)  
**Alumno / Desarrollador:** Estudiante del ITQ  

---

## 1. Visión General y Roles

### 🎯 Visión General del Proyecto
**FastEatITQ** es una solución móvil desarrollada en Android (Java) diseñada para optimizar y agilizar el proceso de pedidos anticipados en la cafetería del ITQ. La aplicación resuelve los tiempos de espera prolongados en las horas pico escolares mediante la sincronización en tiempo real de menús, pedidos y estatus de entrega utilizando **Cloud Firestore**, además de integrar un sistema de **Geofencing por GPS** para garantizar que los pedidos se realicen únicamente dentro del perímetro del campus.

### 👥 Roles de Usuario Implementados
1. **Rol Alumno:** Permite el registro rápido con número de control, consulta del menú disponible en tiempo real, selección de platillos y cálculo de totales, validación de ubicación escolar y seguimiento del estado de la orden (*Pendiente*, *En Preparación*, *Listo*).
2. **Rol Cafetería (Administrador):** Panel de gestión protegido por contraseña que permite controlar el estatus de las órdenes entrantes, ampliar tiempos estimados de entrega (`+5 min`, `+10 min`), calcular el cambio en efectivo, entregar/finalizar pedidos y administrar el stock, precios y disponibilidad del menú.

---

## 2. Matriz de Requisitos Técnicos

| Módulo / Requisito Técnico | Estado | Descripción de Implementación |
| :--- | :---: | :--- |
| **Autenticación / Roles** | ✅ Implementado | Acceso personalizado de Alumnos y acceso protegido por credenciales fijas para el personal de Cafetería. |
| **Persistencia NoSQL / Base de Datos** | ✅ Implementado | Uso de **Cloud Firestore** con escuchas en tiempo real (`addSnapshotListener`) para menús y pedidos. |
| **Ubicación / GPS (Geofencing)** | ✅ Implementado | Validación de distancia máxima de 1 km desde el ITQ Plantel Centro usando `FusedLocationProviderClient`. |
| **Arquitectura y Componentes** | ✅ Implementado | Estructura modular en Java, adaptadores personalizados (`RecyclerView`) y separación limpia de vistas y modelos. |
| **Pruebas Unitarias** | ✅ Implementado | Pruebas locales con JUnit 4 para verificar la lógica de negocio de los modelos `Producto` y `Pedido`. |

---

## 3. Demostración Visual

| Pantalla de Inicio | Menú de Alumnos | Panel de Cafetería | Corte de Caja |
| :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/gaelalejos285/FastEatITQ/master/screenshots/1_inicio.png" width="220" alt="Pantalla de Inicio"/> | <img src="https://raw.githubusercontent.com/gaelalejos285/FastEatITQ/master/screenshots/2_menu_alumno.png" width="220" alt="Menú de Alumnos"/> | <img src="https://raw.githubusercontent.com/gaelalejos285/FastEatITQ/master/screenshots/3_panel_cafeteria.png" width="220" alt="Panel de Cafetería"/> | <img src="https://raw.githubusercontent.com/gaelalejos285/FastEatITQ/master/screenshots/4_corte_caja.png" width="220" alt="Corte de Caja"/> |
| Bienvenida e ingreso de estudiantes y personal. | Consulta de platillos, selección e itinerario. | Gestión de pedidos activos y radar GPS. | Reporte acumulado de ventas y productos. |

---

## 4. Instrucciones de Compilación y Ejecución

### 🛠️ Prerrequisitos
* **Android Studio** (versión reciente compatible con Gradle 8+).
* **JDK 17** o superior.
* Dispositivo físico Android (Android 8.0+) o Emulador AVD.

### 📋 Pasos para Ejecutar
1. **Descargar o abrir el proyecto** en Android Studio.
2. Asegurarse de que el archivo de configuración [google-services.json](file:///C:/Users/gaela/AndroidStudioProjects/FastEatITQ/app/google-services.json) esté ubicado en la ruta `app/google-services.json`.
3. Sincronizar el proyecto con los archivos Gradle (**File > Sync Project with Gradle Files**).
4. Compilar y ejecutar la aplicación presionando el botón **Run ▶** en Android Studio o instalando el archivo `app-debug.apk` ubicado en la carpeta `/apk` del repositorio.

---

## 5. Ejecución de Pruebas

Para verificar las pruebas unitarias locales automatizadas desde la terminal, ejecuta el siguiente comando Gradle:

```bash
./gradlew test
```

Para verificar las pruebas de instrumentación y interfaz en un dispositivo conectado:

```bash
./gradlew connectedDebugAndroidTest
```

---

## 6. Cuentas de Prueba (Demo Accounts)

Para acceder rápidamente al **Panel de Administración de la Cafetería** durante la revisión del docente, utiliza las siguientes credenciales de demostración en el diálogo de acceso de la pantalla principal:

* **Usuario:** `cafeteria`
* **Contraseña:** `123456`

*(Para el módulo de Alumnos, cualquier nombre y número de control válidos o de prueba permite ingresar inmediatamente).*

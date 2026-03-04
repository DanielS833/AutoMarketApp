# Tienda de Coches - Kotlin App 

**Tienda de Coches** aplicación Android desarrollada en Kotlin explorar y gestionar un catálogo de coches 

---

## Descripción

Esta aplicación muestra una lista de coches con información básica como:

- Nombre del coche
- Marca
- Precio
- Imagen del vehículo

El objetivo principal es proporcionar una experiencia interactiva en la que se pueda visualizar el catálogo completo de coches, y en un futuro se podrían añadir funcionalidades como editar o eliminar coches de la lista.

---

## Funcionalidades Principales

### Visualización de coches
- Cada coche se muestra en un **RecyclerView**, con su nombre, marca, precio y una imagen representativa.
- Al pulsar sobre un coche, se abre un **Fragment de detalles** mostrando información más completa.

### Gestión de datos
- Los datos de los coches se centralizan en un **Repository**.
- El acceso a los datos se realiza mediante el **DaoCoches**, que encapsula la lógica de obtención de datos.
- Preparado para futuras funcionalidades de **actualización, creación y borrado de coches**.

### Navigation Drawer
- Permite navegar entre los **top-level fragments**:
  - Fragment CRUD (`FragmentTiendaCoches`)
  - Fragment Daniel (`FragmentDaniel`)
  - Fragment de ejemplo (`FragmentEjemplo`)
- Cabecera con:
  - Nombre de usuario
  - Imagen de usuario
- Incluye botón **Logout** funcional que vuelve al login.

### Menú de opciones
- Accessible desde la **Toolbar**.
- Items:
  - **Logout** → vuelve a la pantalla de login.
  - **Settings** → muestra un `Toast` temporal.
  - **Search** → muestra un `Toast` temporal.

### Fragment de detalles
- Muestra información ampliada de un coche.
- Recibe el ID/posición del coche mediante **Safe Args**.
- Incluye botón de retroceso automático.

---

## Estructura del Proyecto

### Clases y Componentes

| Clase / Fragment | Descripción |
|-----------------|-------------|
| `MainActivity` | Inicializa RecyclerView, Controller y Navigation Drawer. Maneja Toolbar y logout. |
| `Coche` | Clase de datos con atributos: `name`, `brand`, `price`, `image`. |
| `Repository` | Contiene la lista de coches de ejemplo. |
| `DaoCoches` | Encapsula la obtención de los datos desde el Repository. |
| `Adaptercoche` | Adapter del RecyclerView que gestiona la visualización de la lista de coches. |
| `ViewHCoche` | ViewHolder que renderiza cada coche e implementa click listeners. |
| `FragmentTiendaCoches` | Fragment que contiene el CRUD y la lista de coches. |
| `FragmentDetalles` | Fragment que muestra los detalles completos de un coche. |
| `FragmentDaniel` / `FragmentEjemplo` | Fragmentos de ejemplo, sirven para probar navegación. |
| `Controller` | Gestiona la lógica del RecyclerView y los eventos de los botones CRUD. |

---

### Flujo de datos

```text
Repository
   │
DaoCoches  → Controller → Adaptercoche → ViewHCoche → RecyclerView
                                     │
                                     └──> FragmentDetalles (Safe Args)

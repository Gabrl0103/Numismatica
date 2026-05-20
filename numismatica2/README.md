# NuMisMática 🪙
### Plataforma de Coleccionismo Numismático — Entrega Final

---

## Ejecutar la aplicación

**Requisito único:** Java JDK 11 o superior
Descarga: https://adoptium.net

### Windows
```
ejecutar.bat
```

### Linux / macOS
```bash
chmod +x ejecutar.sh && ./ejecutar.sh
```

### Directo
```bash
java -jar target/numismatica.jar
```

---

## Cuentas de demostración

| Email                     | Contraseña | Rol            |
|---------------------------|------------|----------------|
| admin@numismatica.com     | admin123   | Administrador  |
| carlos@email.com          | 123456     | Coleccionista  |
| maria@email.com           | 123456     | Coleccionista  |
| jorge@email.com           | 123456     | Coleccionista  |

---

## Historias de Usuario implementadas

### HU01 — Registro de Usuarios
- Formulario con nombre, email, contraseña y confirmación
- Validación: email único, contraseña ≥ 6 caracteres, campos obligatorios
- Feedback inmediato de errores / éxito

### HU02 — Inicio de Sesión
- Acceso con email y contraseña
- Bloqueo con alerta en credenciales inválidas
- Soporte para Enter y botón

### HU03 — Añadir Pieza al Inventario
- Formulario completo: nombre, año, país, serie, tipo, estado, visibilidad, descripción, valor estimado
- Validación de campos obligatorios y año numérico

### HU04 — Modificar o Eliminar Pieza
- Edición de cualquier campo con botón "Editar" en la tarjeta
- Eliminación con diálogo de confirmación

### HU05 — Configurar Visibilidad
- Toggle EXHIBICIÓN / PRIVADO en el formulario de pieza
- Las piezas PRIVADO no aparecen en la Vitrina ni en búsquedas públicas

### HU06 — Buscador Especializado
- Búsqueda por texto libre (nombre, año, país, descripción)
- Filtros por tipo (MONEDA / BILLETE) y estado de conservación
- Disponible tanto en Vitrina como en Mi Colección

### HU07 — Enviar y Gestionar Ofertas
- Diálogo de oferta con monto COP y mensaje al vendedor
- Panel de Ofertas con columnas: Recibidas / Enviadas
- Acciones Aceptar / Rechazar para el vendedor
- Notificación de badge en sidebar

### HU08 — Chat Interno Seguro
- Chat por oferta: sin revelar datos personales
- Burbujas diferenciadas (yo / otro)
- Ctrl+Enter para enviar
- Marca mensajes como leídos al abrir el chat

### HU09 — Moderación de Contenido (Admin)
- Panel de administración con tabla de todas las piezas
- Acción "Dar de Baja" con confirmación
- Gestión de usuarios: desactivar cuentas
- Pestaña de estadísticas del sistema

---

## Arquitectura del proyecto

```
src/main/java/com/numismatica/
├── App.java                         Punto de entrada
├── model/
│   ├── Usuario.java
│   ├── Pieza.java                   + país, serie, valorEstimado
│   ├── Oferta.java                  + mensaje, fecha, nombres
│   └── Mensaje.java                 Chat interno
├── dao/
│   └── DataStore.java               Almacenamiento en memoria + listeners
├── util/
│   └── Theme.java                   Sistema de diseño completo
└── ui/
    ├── AppWindow.java               Ventana principal + sidebar con badges
    ├── panels/
    │   ├── LoginPanel.java          Login + Registro con validación
    │   ├── DashboardPanel.java      Estadísticas + resumen
    │   ├── InventarioPanel.java     CRUD con filtros
    │   ├── VitrinaPanel.java        Búsqueda pública
    │   ├── OfertasPanel.java        Recibidas + Enviadas + Chat
    │   └── AdminPanel.java          Moderación + usuarios + stats
    └── dialogs/
        ├── PiezaDialog.java         Formulario añadir/editar
        ├── OfertaDialog.java        Enviar propuesta económica
        └── ChatDialog.java          Chat seguro por oferta
```

---

## Equipo
- Kevin Martínez
- Jairo Vallejo
- Samuel Salcedo
- Gabriel Guerrero

**Calidad de Software — Universidad**

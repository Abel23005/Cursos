# Configuración de Firebase para Mis Cursos

## ⚠️ IMPORTANTE: Configuraciones necesarias en Firebase Console

Para que la aplicación funcione correctamente, necesitas realizar las siguientes configuraciones en Firebase Console:

### 1. Habilitar Firebase Authentication (Email/Password)

1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Selecciona tu proyecto (o crea uno nuevo)
3. En el menú lateral, ve a **Authentication**
4. Haz clic en **Get Started** si es la primera vez
5. Ve a la pestaña **Sign-in method**
6. Habilita **Email/Password**:
   - Haz clic en "Email/Password"
   - Activa el toggle "Enable"
   - Haz clic en "Save"

### 2. Configurar Cloud Firestore

1. En Firebase Console, ve a **Firestore Database**
2. Haz clic en **Create database**
3. Selecciona el modo:
   - **Production mode** (recomendado para producción)
   - **Test mode** (solo para desarrollo, expira en 30 días)
4. Selecciona la ubicación de tu base de datos (elige la más cercana a tus usuarios)
5. Haz clic en **Enable**

### 3. Configurar Reglas de Seguridad de Firestore

**⚠️ CRÍTICO**: Debes configurar las reglas de seguridad para que cada usuario solo pueda ver y modificar sus propios cursos.

1. En Firestore Database, ve a la pestaña **Rules**
2. Reemplaza las reglas por defecto con las siguientes:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Reglas para la colección de cursos
    match /cursos/{cursoId} {
      // Solo permite leer si el curso pertenece al usuario autenticado
      allow read: if request.auth != null && 
                     resource.data.userId == request.auth.uid;
      
      // Solo permite crear si el userId coincide con el usuario autenticado
      allow create: if request.auth != null && 
                       request.resource.data.userId == request.auth.uid;
      
      // Solo permite actualizar si el curso pertenece al usuario autenticado
      allow update: if request.auth != null && 
                       resource.data.userId == request.auth.uid &&
                       request.resource.data.userId == request.auth.uid;
      
      // Solo permite eliminar si el curso pertenece al usuario autenticado
      allow delete: if request.auth != null && 
                       resource.data.userId == request.auth.uid;
    }
  }
}
```

3. Haz clic en **Publish** para guardar las reglas

### 4. Verificar google-services.json

Asegúrate de que el archivo `google-services.json` esté en la raíz del proyecto (ya está presente).

Si necesitas descargarlo nuevamente:
1. En Firebase Console, ve a **Project Settings** (ícono de engranaje)
2. Ve a la pestaña **General**
3. En "Your apps", busca tu app Android o haz clic en "Add app" si no la has agregado
4. Descarga el archivo `google-services.json`
5. Colócalo en la raíz del proyecto (al mismo nivel que `build.gradle.kts`)

### 5. Estructura de Datos en Firestore

La aplicación creará automáticamente la siguiente estructura:

**Colección: `cursos`**
- Cada documento representa un curso con los siguientes campos:
  - `nombre` (string): Nombre del curso
  - `descripcion` (string): Descripción del curso
  - `instructor` (string): Nombre del instructor
  - `duracion` (string): Duración del curso (ej: "40 horas")
  - `userId` (string): ID del usuario que creó el curso (se agrega automáticamente)

### 6. Probar la Configuración

1. Ejecuta la aplicación
2. Regístrate con un email y contraseña
3. Crea un curso
4. Verifica en Firestore Console que:
   - Se creó un documento en la colección `cursos`
   - El campo `userId` coincide con tu UID de usuario
5. Inicia sesión con otro usuario y verifica que NO puede ver los cursos del primer usuario

## Resumen de Pasos

✅ Habilitar Email/Password en Authentication  
✅ Crear base de datos Firestore  
✅ Configurar reglas de seguridad (CRÍTICO)  
✅ Verificar google-services.json  
✅ Probar la aplicación  

## Notas Importantes

- Las reglas de seguridad son **obligatorias** para cumplir con el requisito de que cada usuario solo vea sus propios cursos
- Sin las reglas correctas, cualquier usuario podría ver/modificar los cursos de otros usuarios
- Las reglas se aplican tanto en el cliente como en el servidor, pero siempre es mejor tenerlas configuradas correctamente


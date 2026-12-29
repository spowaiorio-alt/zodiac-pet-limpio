# Zodiac Pet

Proyecto Android Kotlin de una mascota zodiacal flotante. Esta carpeta es la **única raíz activa del proyecto**: GitHub Actions compila exclusivamente `:app` desde aquí.

## Estructura

- `app/`: aplicación Android y todo el código Kotlin activo.
- `app/src/main/AndroidManifest.xml`: permisos, actividad y servicio flotante.
- `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`: configuración única de Gradle.
- `.github/workflows/android.yml`: único flujo de compilación APK.
- `docs/historial-fases/`: documentación histórica; no contiene copias compilables del proyecto.

## Compilar en GitHub

1. Subir **el contenido de esta carpeta** a la raíz del repositorio (no subir la carpeta `ZodiacPet_ORDENADO` como subcarpeta).
2. Confirmar todos los cambios con **Commit changes** en la rama `main`.
3. Abrir **Actions** y ejecutar `Build Zodiac Pet APK` si no comenzó automáticamente.
4. Esperar el resultado verde y descargar el artefacto `zodiac-pet-debug-apk`.

## Importante

- No hay carpetas de proyectos Android anidadas dentro de este proyecto.
- No hay dos workflows compitiendo: se conserva solo `android.yml`.
- Las notas de fases son documentación, no versiones alternativas de la app.
- La mascota vectorial actual es 2D dibujada con Canvas; no es un modelo 3D real.
- Esta limpieza estructural no equivale a una compilación. La compilación Android debe verificarse en GitHub Actions antes de instalar el APK.

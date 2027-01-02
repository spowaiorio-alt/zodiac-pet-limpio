# Plan maestro de megaactualizaciones — Zodiac Pet

**Estado del documento:** hoja de ruta viva basada en la revisión del código de `main` del 2 de enero de 2027.  
**Objetivo:** agrupar mejoras funcionales y visuales en tandas grandes, preservar los datos de las mascotas y compilar solo cuando cada tanda tenga un alcance significativo terminado.

## 1. Auditoría inicial del proyecto

### Ya existe en el código (no significa que todo esté validado en uso real)

- **Mascotas y nacimiento:** catálogo de huevos, especies, colección y selección de compañera.
- **Cuidado:** hambre, energía, felicidad, afecto, experiencia y evolución de necesidades.
- **Evolución:** etapas y selección de rama a partir de acciones de cuidado, juego y exploración.
- **Personalidad y vínculo:** perfiles de personalidad, estados de ánimo, interacciones y recuerdos por criatura.
- **Juego:** minijuego Atrapa Estrellas, habilidades, progreso, misiones, logros y recompensas.
- **Economía:** monedas, gemas gratuitas, inventario, cosméticos y tienda local.
- **Universo:** planetas, expediciones, descubrimientos, maestría planetaria y personalización de habitación/accesorios.
- **Tiempo:** ciclo ambiental basado en la hora local.
- **Datos:** exportación e importación de respaldos locales con validación de formato y checksum.
- **Interfaz:** pantalla Android nativa construida programáticamente; varias de las funciones anteriores ya tienen accesos desde MainActivity.

### Existe como estructura inicial, pero falta implementación real o integración

- **Cuenta y nube:** PetAccount y PetCloudSync definen estados y contratos, pero el propio código deja Firebase para una etapa futura. No se encontró integración real de Firebase, Google Sign-In ni Firestore.
- **Sincronización:** falta implementar un gateway remoto real, autenticación, reglas de seguridad, resolución de conflictos y pruebas de recuperación.
- **Monetización:** no se encontró integración de Google Play Billing ni AdMob. Las compras reales y anuncios no deben simularse como si estuvieran activos.
- **Arte 3D:** el render actual es dibujo Canvas 2D/2.5D. En esta revisión no se encontró un directorio de recursos gráficos o modelos 3D dentro de app/src/main/res o app/src/main/assets.
- **Pruebas automáticas:** el workflow actual ejecuta assembleDebug y guarda el APK; todavía no ejecuta una batería de pruebas unitarias o instrumentadas.

## 2. Tandas de desarrollo propuestas

### Tanda A — Experiencia principal y acabado gaming

**Prioridad inmediata.**

- Revisar el flujo completo: elegir huevo, confirmar nacimiento, nombrar, eclosionar y elegir compañera.
- Unificar visualmente las pantallas, diálogos, tarjetas, botones y estados vacíos.
- Mejorar el panel principal para que muestre mascota, etapa, vínculo, necesidades, nivel y acciones importantes sin saturación.
- Completar la identidad visual de las 12 especies y sus cuatro etapas.
- Mejorar expresiones y animaciones por especie: reposo, desplazamiento, sueño, alegría, interacción y celebración.
- Aplicar efectos de elemento, rareza y rama evolutiva sin tapar la silueta.
- Incorporar opciones de rendimiento: efectos reducidos, límites de animación y ahorro de batería.
- Verificar legibilidad y controles táctiles en distintas resoluciones, incluida la pantalla del Moto G100.

**Criterios de aceptación:** no se puede iniciar sin mascota nacida; todas las especies se distinguen; la interfaz no oculta controles; las animaciones se detienen correctamente; no se pierden perfiles ni colecciones.

### Tanda B — Juego diario, progresión y recompensas

- Conectar de forma coherente misiones, logros, eventos semanales, recompensas, inventario y economía.
- Crear objetivos con progreso visible y recompensas claras.
- Revisar límites diarios, rachas, cambios de fecha y cobros únicos para evitar premios duplicados.
- Mejorar el minijuego y sumar variedad de desafíos reutilizando el sistema de recompensas.
- Dar utilidad visible a las habilidades de cada especie y rama.
- Equilibrar precios, monedas, gemas y desbloqueos para que el juego sea entretenido sin pagos.

**Criterios de aceptación:** cada acción registra progreso una sola vez; las recompensas no se duplican; los saldos nunca quedan negativos; los objetivos explican cómo completarse.

### Tanda C — Universo, hogar y colección

- Dar identidad visual propia a cada planeta y a sus descubrimientos.
- Mostrar mapa, requisitos de desbloqueo, expediciones disponibles y progreso de maestría.
- Mejorar la habitación con previsualización de decoración y accesorios.
- Añadir equipamiento por criatura, con inventario claro y persistente.
- Ampliar el bestiario con fichas, rareza, elemento, rama, etapa, fecha y recuerdos.
- Añadir álbum de momentos con visualización y administración de entradas.

**Criterios de aceptación:** cada desbloqueo tiene requisitos y recompensa claros; cambiar de mascota no mezcla accesorios, recuerdos ni progreso; los elementos comprados se conservan.

### Tanda D — Personalidad y vínculo emocional

- Ampliar las reacciones según personalidad, etapa, necesidades y vínculo.
- Incorporar más recuerdos significativos por criatura.
- Añadir hitos de amistad y mensajes contextuales sin interrumpir constantemente.
- Dar identidad a cumpleaños y aniversarios usando fechas locales y controles para evitar eventos duplicados.
- Relacionar las ramas evolutivas con experiencias de forma transparente y comprensible.

**Criterios de aceptación:** recuerdos separados por mascota; mensajes con frecuencia razonable; fechas e hitos estables tras reiniciar la aplicación.

### Tanda E — Protección de datos y cuenta opcional

- Fortalecer exportación/restauración local y explicar claramente qué datos se reemplazan.
- Añadir validación de versión, migraciones y pruebas de compatibilidad de respaldos.
- Diseñar el flujo de cuenta invitado y vinculación opcional.
- Implementar Firebase Authentication/Firestore solo después de configurar proyecto, archivos y reglas reales.
- Implementar copias remotas versionadas, control de conflictos y restauración con confirmación.
- Probar cambio de dispositivo, pérdida de conexión, cuenta equivocada y recuperación.
- Mantener el juego jugable sin cuenta y sin conexión.

**Criterios de aceptación:** no se sobrescribe un respaldo sin revisión; la nube nunca mezcla datos de cuentas; el modo invitado sigue funcionando; una migración no elimina mascotas antiguas.

### Tanda F — Arte avanzado y lanzamiento

- Definir dirección artística y pipeline de modelos/animaciones 3D reales o sprites 2D de alta calidad.
- Producir recursos optimizados por especie y etapa, con variantes de rareza y efectos.
- Integrar recursos con fallback ligero para dispositivos modestos.
- Añadir pruebas unitarias e instrumentadas a GitHub Actions.
- Revisar permisos, privacidad, accesibilidad, rendimiento, tamaño y compatibilidad Android.
- Preparar ficha, icono, capturas, política de privacidad y pruebas de publicación.
- Evaluar Google Play Billing y anuncios voluntarios solo cuando existan cuentas, productos, políticas y pruebas reales.

**Criterios de aceptación:** arte consistente y optimizado; build y pruebas automáticas verdes; permisos justificados; datos protegidos; publicación preparada sin prometer funciones que no estén operativas.

## 3. Reglas de trabajo

1. Trabajar en ramas y Pull Requests; no modificar directamente el progreso guardado.
2. Agrupar varios cambios relacionados en una tanda, evitando APK por cambios menores.
3. Antes de cada tanda, revisar las dependencias y los archivos afectados.
4. Mantener compatibilidad con los datos existentes y agregar migraciones cuando sea necesario.
5. No incorporar servicios de pago, autenticación o nube ficticios: requieren configuración y credenciales del proyecto real.
6. Cada tanda debe terminar con revisión del diff, compilación y pruebas disponibles.
7. Solo anunciar una compilación como exitosa cuando GitHub Actions indique `completed / success`.
8. Preparar una nueva APK cuando se complete un conjunto importante y verificable de mejoras.

## 4. Próxima ejecución

Comenzar por la **Tanda A** con una revisión detallada del flujo de nacimiento y de toda la interfaz principal. Después completar las animaciones y las apariencias evolutivas, revisar rendimiento y accesibilidad táctil, y compilar una única versión al cerrar esa tanda.

La hoja de ruta se actualizará cuando cada bloque esté implementado y probado; los sistemas existentes se marcarán como verificados solo después de probarlos, no por el mero hecho de que haya una clase Kotlin con ese nombre.

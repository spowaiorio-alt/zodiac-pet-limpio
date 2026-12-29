# Zodiac Pet - Megaactualización

## Identidad del proyecto
Zodiac Pet es un compañero zodiacal flotante y un universo mágico persistente. La criatura debe seguir siendo el centro de la experiencia y funcionar con fluidez en teléfonos de recursos modestos.

## Etapas integradas en el paquete
- Fase 2: nacimiento zodiacal, huevos, rarezas, identidad de criatura y bestiario inicial.
- Fase 3: apariencia dinámica basada en la criatura y estados de ánimo.
- Fase 4: evolución por etapas y ramas persistentes.
- Fase 5: identidad y comportamiento visual por rama evolutiva.
- Fase 6: planetas, expediciones, descubrimientos, misiones de exploración, habitación y accesorios equipables.

## Próximos bloques
- Apariencias gráficas originales por especie y evolución, con recursos optimizados.
- Misiones narrativas, eventos y álbum de recuerdos.
- Sincronización opcional con Firebase después de configurar y probar credenciales reales.
- Monetización opcional solo después de estabilizar el juego y configurar Play Console, Billing y AdMob.

## Calidad y publicación
- Priorizar funciones completas sobre cantidad de pantallas.
- Mantener modo ligero y evitar motores gráficos pesados hasta justificar su incorporación.
- No considerar una fase lista para publicar hasta que GitHub Actions compile y se pruebe en el teléfono.


## Fase 8 — Colección, perfil y vínculo
- Fichas persistentes por criatura y selección de compañera activa.
- Huevos adicionales desde nivel 3 por 120 monedas.
- Perfil local del jugador y diario breve de recuerdos.
- Las necesidades, energía, felicidad, afecto y experiencia se guardan por criatura activa.
- La comida, juguetes y cristales del inventario, las monedas y las misiones generales siguen siendo recursos del jugador.
- Los efectos de objetos, minijuegos y expediciones aplican sus cambios a la criatura activa.
- Las ramas evolutivas y los contadores de cuidados se registran por criatura.

## Fase 9 — Progreso individual por criatura
- Necesidades y experiencia separadas para cada criatura.
- Migración automática de los datos antiguos de la mascota principal.
- Las criaturas nuevas comienzan con sus propias necesidades y experiencia.
- Objetos, minijuegos y expediciones aplican efectos a la criatura activa.
- Contadores de cuidados y rama evolutiva guardados por criatura.
- Monedas, inventario y misiones generales permanecen compartidos a nivel de jugador.

## Fase 10 · Recuerdos y vínculo individual
- Memorias recientes, interacciones y nivel de vínculo independientes por criatura.
- Contador histórico global del jugador separado del vínculo individual.
- Migración de recuerdos anteriores a la primera criatura para conservar el progreso.


## Fase 11 — Respaldo y recuperación local
- Exportación manual del progreso completo a JSON desde el selector de archivos Android.
- Restauración con validación de formato, versión e integridad SHA-256.
- Conservación de tipos, colecciones y estadísticas individuales de criaturas.
- Confirmación explícita antes de reemplazar el progreso actual.
- La sincronización en la nube y los respaldos automáticos quedan para una etapa posterior.


## Fase 12 — Cuenta opcional y sincronización preparada
- Modo invitado y guardado local siguen siendo el comportamiento predeterminado.
- Identidad local de instalación separada de la cuenta remota.
- Metadatos de cuenta separados del progreso y excluidos de los respaldos exportables.
- Punto de integración para vincular un UID real de Google/Firebase tras autenticación verificada.
- Contrato de almacenamiento remoto y coordinador para consultar, subir y restaurar respaldos.
- Restauración remota manual, validada y con confirmación explícita; detección de conflictos por revisión.
- Firebase Authentication/Firestore quedan pendientes de credenciales, configuración y pruebas reales; no se simula conexión a la nube.


## Fase 13 — Economía del jugador y tienda de gemas local
- Monedero compartido del jugador con monedas y gemas separadas.
- Gemas gratuitas por rachas diarias de siete días, sin anuncios obligatorios ni pagos.
- Tienda local de cosméticos desbloqueables con gemas y protección contra compras duplicadas.
- Inventario muestra los cosméticos obtenidos y el monedero se actualiza en pantalla.
- Google Play Billing, AdMob y compras reales no están activados; requieren configuración y pruebas externas posteriores.


## Fase 14 — Personalización visual por criatura
- Auras cosméticas equipables desde la tienda de gemas.
- Aura visible en la mascota flotante.
- Accesorios equipados guardados individualmente por criatura.
- Los desbloqueos siguen siendo del jugador; el equipamiento visual es individual.

## Fase 16 — Paquete de progreso
- Álbum cronológico por criatura con límite de almacenamiento.
- Registro automático de recuerdos desde el vínculo y las acciones relevantes.
- Evento semanal con objetivos de cuidado y exploración.
- Recompensa semanal de monedas y gemas con cobro único.
- Accesos integrados en la pantalla principal.

## Fase 17 - paquete grande de personalidad, evolución y progresión
- Personalidad elegida con influencia real en mensajes y estado emocional.
- Cuatro ramas evolutivas adicionales basadas en hábitos de cada criatura.
- Tres logros adicionales de exploración, descanso y alimentación.
- Recuerdos automáticos de hitos evolutivos y expediciones en el álbum individual.
- La compilación Android queda pendiente de GitHub Actions.


## Fase 18 — Dones de criatura y aventuras
- Dones especiales conectados con las expediciones y minijuegos.
- Bonificaciones equilibradas de monedas, experiencia, energía y cristales.
- Ficha de criatura ampliada para mostrar su don activo.
- Identidad y progreso anterior preservados.

## Fase 19 — Maestría planetaria y recompensas
- Cada planeta puede dominarse al completar sus tres descubrimientos únicos.
- Recompensa única por planeta: 30 monedas, 1 cristal y 25 XP.
- Registro persistente para impedir reclamar la recompensa más de una vez.
- Bestiario y panel del universo muestran el progreso de maestría.
- Mensaje de expedición destaca el logro al completar un mundo.

## Fase 20 — Mascota vectorial y presencia visual
- Nuevo componente `ZodiacPetView`, dibujado con Canvas y gradientes nativos, sin bibliotecas gráficas externas.
- La mascota flotante deja de depender de emojis para su representación principal.
- La forma visual incorpora cuerpo con volumen, orejas, cola, ojos, expresión, marca zodiacal, aura y órbita.
- La especie, color y rareza persistentes de cada criatura influyen en su aspecto; las evoluciones avanzadas pueden añadir alas y corona.
- Accesorios de habitación y cosméticos equipados se reflejan en el dibujo.
- Las reacciones de victoria, derrota, sueño y estado de ánimo se comunican con expresiones propias.
- Diseño vectorial liviano para evitar añadir paquetes de imágenes pesados al APK.
- Pendiente: compilación Android integral y validación visual en dispositivo real mediante GitHub Actions/APK.


## Fase 21 — Identidad y expresiones visuales
- Parpadeo localizado en los ojos.
- Detalles de alas y marcas secundarias según especie.
- Colores elementales y expresión emocionada enriquecida.
- Renderizado vectorial ligero sin nuevas dependencias.

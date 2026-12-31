# GoodApps: sistema de diseño

Guía para repetir el mismo estilo y la misma forma de trabajar en otras apps. Todo lo de acá está sacado del código real de Good Travel, la primera app hecha con GoodApps, y la carpeta `plantilla/` lo trae funcionando.

## 1. Principios

1. **Calmo y claro.** Fondo casi blanco con un violeta suave. Pocos colores, mucho aire, una sola acción importante por pantalla.
2. **Datos en el teléfono.** Sin cuentas ni servidores. Si algo necesita internet (clima, buscar una ciudad), es opcional y la app sigue andando sin conexión mostrando lo último guardado.
3. **Lo opcional es opcional.** Gastos, reservas, clima y recordatorios se pueden ignorar. Un permiso se pide recién cuando se activa la función que lo necesita.
4. **Textos en español rioplatense**, con voseo («Tocá», «Elegí», «Cargá»). Comillas españolas «así». Sin rayas largas.
5. **Un cambio a la vez.** Primero lo más simple que se instala, después de a una cosa.

## 2. Color

Tema claro y oscuro. Rosa, azul y amarillo son los del gráfico y **no cambian** entre temas.

| Rol | Claro | Oscuro |
|---|---|---|
| Fondo | `#F9FBFF` | `#121018` |
| Tarjeta | `#FFFFFF` | `#1C1925` |
| Texto | `#242424` | `#EFEAF4` |
| Texto suave | `#4A5655` | `#B5AEC1` |
| Violeta (acción, borde destacado) | `#9C68B4` | `#C9A0DC` |
| Violeta claro (bordes, chips, fondos suaves) | `#E9DFF0` | `#2E2540` |
| Texto sobre violeta | `#FFFFFF` | `#2B1737` |
| Error | `#B3261E` | `#FFB4AB` |
| Rosa (gráfico) | `#F28F9F` | igual |
| Azul (gráfico) | `#7BB0F5` | igual |
| Amarillo (gráfico) | `#EBC668` | igual |
| Lila del anillo | `#E9DFF0` | igual |

Reglas:
- Nunca escribas un color suelto en una pantalla: usá `Paleta.X`. Así el modo oscuro funciona solo.
- En el tema oscuro el gráfico se dibuja sin tarjeta, directo sobre el fondo (parámetro `oscuro`): textos claros (`#EFEAF4`, `#B5AEC1`), línea violeta `#C9A0DC` y anillo «falta» en `#342A46`. Rosa, azul, amarillo y sus paredes 3D no cambian en ningún tema.
- El tema se elige en Ajustes: Automático (sigue al teléfono), Claro u Oscuro. La barra de estado cambia con el tema elegido.

## 3. Tipografía

- **Arg Pro Rounded Bold** (archivo `.otf` de Miguel) para títulos y el número grande del gráfico.
- **Inter** (variable, licencia OFL) para todo lo demás, en pesos 400, 500 y 600.

| Estilo | Fuente | Tamaño / interlínea |
|---|---|---|
| displayMedium (hora grande) | Arg Pro | 45 / 52 |
| displaySmall | Arg Pro | 36 / 44 |
| headlineMedium (título de pantalla) | Arg Pro | 28 / 36 |
| headlineSmall | Arg Pro | 24 / 32 |
| titleLarge (título de sección) | Arg Pro | 22 / 28 |
| titleMedium (título de tarjeta) | Inter 600 | 16 / 24 |
| titleSmall | Inter 500 | 14 / 20 |
| bodyLarge | Inter 400 | 16 / 24 |
| bodyMedium | Inter 400 | 14 / 20 |
| labelLarge (botones) | Inter 500 | 14 / 20 |
| labelMedium (leyendas) | Inter 500 | 12 / 16 |

## 4. Espacio y forma

- Margen lateral de pantalla: **20 dp**. Margen vertical: 8 dp con botón «‹ Volver» arriba, 16 dp en las pantallas principales.
- Separación entre bloques: **12 a 16 dp**.
- Tarjetas: esquinas **20 dp**, borde de 1 dp en violeta claro; la tarjeta destacada usa borde de 2 dp en violeta.
- Botón principal: alto **52 dp**, ancho completo, fondo violeta, texto «sobre violeta».
- Botón secundario destructivo: contorno, texto en color de error. Siempre con confirmación en un diálogo.
- Botones de texto en violeta para acciones chicas («Agregar», «Importar»).
- Barra inferior **solo con íconos** de trazo (24 dp de grilla, 1,9 de grosor, puntas redondeadas), dibujados en `Iconos.kt`. La activa va en violeta sobre una píldora violeta claro de 40 dp de alto. Cada ícono lleva su nombre como descripción para lectores de pantalla. Las pestañas visibles y su orden se eligen en Ajustes; Inicio siempre está.
- Línea de tiempo (itinerario): el número de cada día sin caja, unido al siguiente por una línea punteada violeta; hoy lleva un círculo violeta y los días pasados se ven apagados.
- Datos secundarios (clima de un día): una línea sutil que al tocarla se expande con el detalle.
- Pantallas personalizables: lista con interruptor y flechas subir/bajar, guardada como `clave:1,clave:0` (tolera claves desconocidas y agrega las nuevas al final).
- Miniaturas de fotos: 104 dp con esquinas de 16 dp. Portada de viaje: 76 dp en la lista y 150 dp en el editor.

## 5. Componentes

Están en `ui/Componentes.kt` de la plantilla:

- `Tarjeta(resaltada)`: contenedor con borde.
- `Casilla`: checkbox violeta, la marca usa «texto sobre violeta».
- `BotonTexto`: acción chica en violeta.
- `Encabezado(titulo, subtitulo)`.
- `Leyenda`: puntos de color con su nombre, repartidos en una fila.
- `RingChart`: el gráfico de anillo 3D (ver sección 6).

Patrones de pantalla usados en la app: lista en `LazyColumn` con tarjetas, formularios en `Column` con scroll, diálogos `AlertDialog` solo para confirmar, avisar o elegir fechas.

## 6. El gráfico de anillo

Es un calco de una imagen de referencia (una imagen de 586 x 500 px que el repo no incluye). Se dibuja con `android.graphics.Canvas`, sin librerías. En Good Travel una prueba automática lo compara con la imagen de referencia y tiene que diferir menos del 0,2 % de los píxeles (hoy 0,037 %). Esa imagen no se publica, así que en la plantilla esa prueba se saltea si no la ponés vos.

Cómo se usa:

```kotlin
RingChart(
    datos = RingData(etiqueta = "Hoy", manana = 2f, tarde = 3f, noche = 1f, total = 8f, centro = "6", abajo = "8"),
    descripcion = "Hoy: 6 de 8 actividades hechas", // para lectores de pantalla
    oscuro = Paleta.Oscuro,
)
```

- Tres tramos de color (rosa, azul, amarillo) sobre un anillo lila. Lo que falta es el lila.
- Arriba la etiqueta, en el centro el número grande (Arg Pro), una línea violeta y abajo el total.
- Se dibuja en un espacio de diseño de 586 x 500 y se escala al ancho disponible.
- Las paredes 3D se dibujan como un solo camino con copias desplazadas 1 px, para evitar rayas por el suavizado.
- En Good Travel mide **solo las actividades del día**: hechas contra planeadas. Rosa es mañana (antes de las 12), azul es tarde (12 a 19, y las actividades sin hora) y amarillo es noche (desde las 19). En Gastos se reutiliza con las tres categorías contra el presupuesto, y solo aparece si hay presupuesto.

Regla de oro: un gráfico mide una sola cosa. No mezcles días, dinero y progreso de la valija en el mismo.

## 7. Arquitectura

- **Kotlin + Jetpack Compose**, sin WebView. `minSdk 26`, `targetSdk 36`.
- **Room** para los datos. Cada cambio de estructura lleva su **migración** y la prueba que la verifica con datos reales. Nunca se pierde lo que el usuario cargó.
- **Un ViewModel** por app, con navegación por una pila de pantallas (sin librería de navegación) y `BackHandler`.
- Preferencias simples en `SharedPreferences` (tema, viaje actual, caché del clima).
- Las cuentas de fecha y zona horaria están todas en una clase (`Calendario`) que se prueba aparte.
- Los datos externos entran por funciones inyectables (`bajarClima`, `buscarCiudades`, `reloj`) para poder probar sin internet y con la hora fija.
- Importar archivos: formato JSON, lector tolerante que avisa de lo que ignora, aplicación idempotente (importar dos veces no duplica).
- Fotos: se copian a la carpeta privada de la app achicadas a 1600 px y enderezadas según EXIF. Se eligen con el selector del sistema, sin permisos.

## 8. Pruebas

Antes de entregar se prueba todo lo que se puede sin un teléfono:

- Pruebas de unidad: fechas, importación, montos, recordatorios, clima.
- **Migraciones** con una base armada con el esquema exportado de la versión anterior.
- **Pantallas con Robolectric** (`@GraphicsMode(NATIVE)`): se hacen capturas de cada pantalla y se miran.
- El gráfico contra su imagen de referencia.

Y se dice siempre qué **no** se pudo probar (teléfono real, notificaciones sonando, abrir apps externas, diálogos del sistema).

Trampas aprendidas con Robolectric:
- No esperes con `join()` o `runBlocking` en el hilo principal: bloquea al ViewModel. Esperá dándole vueltas al loop con `ShadowLooper.idleMainLooper()`.
- `StateFlow` con `WhileSubscribed` no se actualiza si nadie lo mira. En pruebas hay que mirarlo.
- Para fotos y gráficos hace falta `@GraphicsMode(NATIVE)`; el modo viejo devuelve imágenes falsas. `ImageDecoder` no anda ahí: se usa `BitmapFactory` más EXIF.
- Las listas perezosas solo dibujan lo visible: en la prueba hay que desplazarse hasta el elemento.

## 9. Firma y entrega

1. **Una clave por app, para siempre.** Se crea una vez (`keytool`, PKCS12, RSA 4096, validez 100 años) y firma todas las versiones. Así cada APK nuevo se instala encima del anterior y conserva los datos.
2. Guardá el `.jks` y la contraseña en **dos lugares**. Si se pierde, hay que desinstalar la app y se pierden los datos.
3. No cambies el `applicationId`. Cada versión sube `versionCode` y `versionName`.
4. Verificá el APK con `apksigner verify --print-certs` y mirá que la huella SHA-256 del certificado sea la de siempre.
5. Para instalar en Samsung: pasar el APK, desactivar **Auto Blocker** (Ajustes, Seguridad y privacidad), permitir instalar apps desconocidas para la app con la que se abre el archivo y tocar Instalar. Si Play Protect avisa, elegir «Instalar de todos modos».

## 10. Cómo trabajar con Claude en una app nueva

1. Contale la idea y esperá que te haga preguntas.
2. Pedile el plan corto (pantallas, datos, permisos, qué queda afuera) y confirmalo antes de que programe.
3. Versión 1 lo más simple posible. Después una función por vez.
4. Exigí siempre: qué se probó, qué no se pudo probar y cómo instalarla.
5. Los cambios de estructura de datos siempre con migración probada.

## 11. Formato de importación (Good Travel)

Ver `GUIA_IMPORTAR.md`. Es un buen patrón para cualquier app: un JSON con un campo `formato` y `version`, bloques opcionales, fechas AAAA-MM-DD y un lector que avisa de lo que no entiende.

## 12. Mapa del mundo y países visitados

- Las fronteras vienen de Natural Earth 1:50m (dominio público). `tools/generar_paises.py` las simplifica y las guarda en `res/raw/paises.txt` (unos 250 KB, 239 países). La app las dibuja con `Canvas` y no necesita internet.
- Un país se detecta con «punto dentro de polígono». Si el punto cae en el mar (un puerto, una isla chica) se elige el país más cercano a menos de 1,5 grados.
- El porcentaje es de países soberanos distintos sobre 195. Los territorios (Puerto Rico) se pintan aparte pero cuentan para su soberano (Estados Unidos).
- Cuentan los viajes que ya empezaron, los países sumados con «Estoy acá» y tu país de origen.
- Privacidad: la ubicación se pide solo al tocar el botón, es aproximada y no se guardan coordenadas, solo el código del país y el día.

## 13. Movimiento

- Una sola fuente de valores: `ui/Movimiento.kt` (Compose), con la tabla maestra y las versiones para SwiftUI y React Native en `Skills para apps/MOTION-TOKENS.md`. Ninguna pantalla escribe una duración, una curva o un resorte suelto.
- Lo que se toca o se puede interrumpir usa **resorte** (`asentar` por defecto, sin rebote; `reubicar` y `hoja` con un poco de rebote solo después de un gesto con inercia). Las curvas fijas son para lo que se mira sin tocar.
- Respuesta al toque: 160 ms y escala 0,97. Entradas desde escala 0,95 con opacidad; salidas un poco más rápidas (200 ms contra 250 ms) y por el mismo eje.
- Lo que se repite cien veces por día (cambiar de pestaña, abrir el teclado, desplazarse) no se anima. Las pestañas no se deslizan.
- Movimiento reducido: se entrega con la animación. Menos y más suave, no cero: se cambia desplazamiento por un fundido corto (`Movimiento.reducido()`).
- Se juzga en un dispositivo real, en versión de lanzamiento. Los valores de resorte de Compose son una traducción de los de Apple y se afinan ahí.


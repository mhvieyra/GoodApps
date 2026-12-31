# Plantilla de GoodApps

Proyecto mínimo que compila: tema claro y oscuro, tipografías, componentes, el gráfico de anillo y una pantalla de muestra.

## Cómo arrancar una app nueva
1. Copiá esta carpeta y cambiale el nombre.
2. En `settings.gradle.kts` cambiá `rootProject.name`.
3. En `app/build.gradle.kts` cambiá `namespace` y `applicationId` (por ejemplo `app.miapp.gastos`). Después renombrá la carpeta `app/src/main/java/app/plantilla` y el `package` de cada archivo (en Android Studio: clic derecho, Refactor, Rename).
4. En `AndroidManifest.xml` cambiá `android:label` (el nombre que se ve en el teléfono) y el nombre del tema en `values/themes.xml` y `values-night/themes.xml`.
5. Creá `local.properties` con `sdk.dir=/ruta/a/tu/Android/Sdk`.
6. Reemplazá `Demo.kt` por tus pantallas y el ícono en `res/drawable/ic_launcher_foreground.xml`.

## Compilar
```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

## Firma (para instalar APK en tu teléfono)
La clave de cada app se crea una sola vez y se usa en todas las versiones. Mirá la sección «Firma y entrega» de `SISTEMA_DE_DISENO.md`. El archivo `firma/keystore.properties` que lee `app/build.gradle.kts` tiene este formato (y nunca se comparte):
```
storeFile=viaje.jks
storePassword=...
keyAlias=...
keyPassword=...
```

## Qué trae
- `ui/Theme.kt`: colores claros y oscuros (`Paleta`), tipografías y `AppTheme(oscuro)`.
- `ui/Componentes.kt`: `Tarjeta`, `Casilla`, `BotonTexto`, `Encabezado`, `Leyenda`.
- `chart/`: el gráfico de anillo 3D dibujado a mano, con su prueba contra la imagen de referencia (`referencia/grafico_referencia.png`).
- Fuentes: Arg Pro Rounded Bold (títulos y número del gráfico) e Inter (todo lo demás).

## Tipografías
- **Arg Pro Rounded Bold** (`res/font/arg_pro_rounded_bold.otf`) para títulos y el número del gráfico.
- **Inter** (`res/font/inter.ttf`, licencia OFL) para el resto.

Podés cambiarlas por las que quieras: reemplazá los archivos de `res/font/` y ajustá `ArgPro` e `Inter` en `ui/Theme.kt`. El gráfico las toma de `R.font.arg_pro_rounded_bold` y `R.font.inter` (ver `chart/RingChart.kt`).

## Prueba del gráfico
`RingChartRenderTest` compara el gráfico contra una imagen de referencia de 586 x 500 px en `referencia/grafico_referencia.png`. Esa imagen no viene en el repo: si no la ponés, la prueba se saltea sola.

# GoodApps

Un sistema de diseño para apps Android nativas (Kotlin y Jetpack Compose), calmo y claro, con modo oscuro, pensado para apps personales que guardan los datos en el teléfono y no necesitan cuentas ni servidores.

Nació con **Good Travel**, una app de viajes, y acá está todo lo que se puede reutilizar para hacer otras.

## Qué trae
- **Colores** en tema claro y oscuro, con una paleta sobria en violeta.
- **Tipografía**: Arg Pro Rounded Bold para títulos e Inter para el resto. Se pueden cambiar (ver abajo).
- **Componentes**: tarjetas, casillas, botones de texto, encabezados, leyendas.
- **Íconos de trazo** dibujados a mano, sin librerías.
- **Un gráfico de anillo 3D** dibujado con `Canvas`, que funciona en claro y oscuro.
- **Patrones**: barra de abajo configurable, pantallas personalizables, línea de tiempo, datos que se expanden, mapa del mundo con países visitados, importar archivos.
- **Una plantilla que compila** para arrancar una app nueva en minutos.
- **Una forma de trabajar**: versiones chicas, pruebas antes de entregar y claves de firma bien guardadas.

## Cómo empezar

Para que Claude use este repo, ver `CLAUDE.md` y `Skills para apps/README.md`. Para armar una app con la plantilla:
1. Mirá `docs/SISTEMA_DE_DISENO.md`: colores, tipografías, medidas y reglas.
2. Copiá la carpeta `plantilla/` y seguí su `README.md`.
3. Compilá con `./gradlew :app:testDebugUnitTest :app:assembleDebug`.

## Estructura
| Carpeta | Qué hay |
|---|---|
| `docs/` | El sistema de diseño completo y un ejemplo de importación de archivos |
| `plantilla/` | Proyecto Android mínimo con tema, componentes, gráfico y una pantalla de muestra |
| `tools/` | Script que genera las fronteras del mapa a partir de Natural Earth |
| `CLAUDE.md` | Guía para Claude: qué es el repo y cómo usarlo para hacer una app |
| `instalar.sh` | Opcional: convierte las guías en comandos de Claude Code |
| `Skills para apps/` | 56 skills para diseñar, animar, construir y hacer crecer apps (Compose, SwiftUI, React Native/Expo). Empezá por su `README.md` y `MOBILE.md` |

## Tipografías
La plantilla usa **Arg Pro Rounded Bold** e **Inter** (licencia OFL). Podés usar las que prefieras: reemplazá los archivos de `plantilla/app/src/main/res/font/` y ajustá `ui/Theme.kt`.

## Licencias
- Código: MIT (ver `LICENSE`).
- Inter: SIL Open Font License.
- Fronteras del mapa (si usás `tools/generar_paises.py`): Natural Earth, dominio público.

## Requisitos
Android Studio reciente o Gradle 9, JDK 17 o más, Android SDK 36. `minSdk` 26.

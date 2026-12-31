# Titanium Ultra Launcher — Galaxy S25 Ultra Edition

> **Descarga directa del APK firmado y optimizado (3.3 MB, Android 12–15+):**
> [Descargar TitaniumUltraLauncher-S25Ultra.apk](https://github.com/elcoco221998-byte/titanium-ultra-launcher/raw/main/releases/TitaniumUltraLauncher-S25Ultra.apk)

Launcher nativo de Android construido con **Kotlin**, **Jetpack Compose** y **Material 3**, diseñado especialmente para la pantalla OLED 120Hz de 6.9" y el S-Pen del **Samsung Galaxy S25 Ultra** (Android 12–15+, `targetSdk = 35`).

## Características Principales

- **Inicio Minimalista Pro (estilo Niagara, 100% una mano)**: Reloj minimalista, lista de favoritas en la zona del pulgar, transparencia real sobre tu wallpaper de Samsung con velo OLED regulable (0%–100%).
- **Soporte S-Pen Nativo**: Detección de stylus (`TOOL_TYPE_STYLUS`), píldora flotante **Air Command Ultra** y **S-Pen Studio Rápido** con lienzo de dibujo libre (curvas Bézier sensibles a presión, 5 tintas, deshacer) + notas de texto fijables al inicio.
- **Búsqueda Universal Inteligente**: Búsqueda difusa de apps (con acrónimos y frecuencia de uso), **calculadora matemática integrada** (`+ - * / ^ % () sqrt sin cos tan abs pi`) con copia en 1 toque, **comandos rápidos** (`>linterna`, `>boveda`, `>nota`, `>wifi`, `>bt`, `>pantalla`, `>bateria`, `>tema`, `>bloquear`) y atajos directos a Google, YouTube y Play Store.
- **Cajón de Aplicaciones Clásico Personalizable**: Cuadrícula ajustable (3, 4, 5 o 6 columnas), **barra de búsqueda inferior**, **carpetas creables y editables**, tamaño y forma de íconos personalizables (Squircle S25, Círculo, Cuadrado Suave, Gota, Minimal) y etiquetas opcionales.
- **Widgets Pro Integrados**: Telemetría real de batería/temperatura/RAM/almacenamiento, clima en vivo (Open-Meteo sin API key), calendario compacto + nota fijada, y controles rápidos (linterna LED real, nota, bóveda, cámara, ajustes).
- **Gestos Avanzados sin Root**: Doble toque (bloquear pantalla), deslizar arriba/abajo/izquierda/derecha configurables mediante `TitaniumAccessibilityService`.
- **Bóveda Privada**: Oculta apps del inicio, cajón y búsqueda, protegida con **BiometricPrompt** (huella ultrasónica del S25 Ultra) y **PIN cifrado con SHA-256 + salt**.
- **Personalización Extrema**: 5 temas (Titanium OLED, Obsidian Slate, Material You dinámico, Emerald Carbon, Minimal Light) y 6 colores de acento.

## Cómo instalar en tu Samsung Galaxy S25 Ultra

1. Copia el APK compilado (`app/build/outputs/apk/debug/app-debug.apk`) a tu S25 Ultra (o instálalo por ADB: `adb install -r app/build/outputs/apk/debug/app-debug.apk`).
2. Activa **Instalar aplicaciones desconocidas** si instalas desde Mis Archivos.
3. Abre **Titanium Ultra** → mantén pulsado el fondo → **Launcher default** → elige **Titanium Ultra**.
4. (Opcional para doble toque para bloquear y bajar notificaciones) Toca **Activar gestos** → **Aplicaciones instaladas** → activa **Titanium Ultra Gestos Pro**.

## Compilar desde código fuente

```bash
gradle assembleDebug testDebugUnitTest
```

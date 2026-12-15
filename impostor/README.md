# El Impostor (Android, Kotlin + Jetpack Compose)

Juego de pasar el móvil: todos reciben una palabra menos el/los impostor(es).
Sin anuncios, sin internet (la app no pide ningún permiso), sin categorías de pago.

- 41 categorías / ~980 palabras, todas desbloqueadas (`app/src/main/assets/words/*.txt`).
- Cada palabra tiene 5 pistas. El impostor ve una pista que **no se haya usado antes** para esa palabra
  (se guarda el historial en el móvil; al agotarlas se reinicia el ciclo sin repetir la última).
  También se evitan las últimas 250 palabras jugadas.
- Modos de ayuda: sin pista / solo categoría / pista.
- Varios impostores, temporizador, jugador inicial aleatorio, nombres guardados.

Formato para añadir palabras: `Palabra|pista1;pista2;pista3;pista4;pista5` bajo una cabecera `## id|emoji|Nombre`.

Compilar: `./gradlew assembleDebug` (necesita Android SDK 35) → `app/build/outputs/apk/debug/app-debug.apk`.

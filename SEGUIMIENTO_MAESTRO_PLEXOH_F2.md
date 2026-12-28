# SEGUIMIENTO MAESTRO — PLEXOH-F2

Documento canónico de continuidad técnica para la auditoría, corrección y división controlada de código de **`cdg3888/Plexoh-F2`**.
Consolida y mantiene sincronizado el seguimiento con `docs/MAESTRO_PENDIENTES.md` y las reglas de `public/assets/aistudio/promt_p_6e3dbee6.txt`.

---

## 1. Snapshot de Sesión, Git y CI

- **Fecha de actualización:** 2026-12-28
- **Repositorio objetivo:** `cdg3888/Plexoh-F2`
- **Rama de trabajo autorizada:** `Plexoh-Update-Code`
- **Restricciones aplicadas en esta sesión:**
  - **0 builds / lint locales ejecutados** (`compile_applet`, `lint_applet`, `./gradlew` prohibidos; toda compilación/lint/test debe correr en GitHub Actions).
  - **Sin acceso a `.git` ni `gh` CLI en el contenedor:** el workspace exportado en AI Studio no contiene directorio `.git/` ni cliente `gh`, por lo que **no se pudo consultar en vivo** `HEAD`, estado de working tree git, PRs ni ejecuciones recientes de GitHub Actions desde esta sesión.
  - **Estado histórico conocido de CI (referencia `docs/MAESTRO_PENDIENTES.md` del 2026-12-20, sin re-verificación en vivo en esta sesión):**
    - Último run documentado: [Validación completa sin publicar #7](https://github.com/cdg3888/Plexoh-F2/actions/runs/50664151678) sobre `fix/karaoke-workmanager-tests-clean` (SHA `0885237ea18f8e79ba50cdf29f443a806091c0ef`) con Unit Tests Mobile/TV, Android Lint y Debug APK en verde, y subida de Release pendiente de confirmación final al cierre de aquella nota.
    - PR en borrador documentado históricamente: [#2](https://github.com/cdg3888/Plexoh-F2/pull/2) (no fusionar sin autorización).
    - **Acción obligatoria antes de commit/push:** comprobar rama activa (`Plexoh-Update-Code`), `git status` y estado real de GitHub Actions (asegurar que no haya workflows relevantes en `queued` o `in_progress`).

---

## 2. Cambios Realizados en Esta Sesión (Autorizados)

### 2.1. División estructural de `ShortsScreen.kt` (COMPLETADA EN DISCO — PENDIENTE CI)

- **Archivo original:** `app/src/main/java/com/cdgapp/plexoh/ui/screens/shorts/ShortsScreen.kt` (**4,731 líneas** medidas antes de la división).
- **Alcance:** Refactorización puramente estructural sin cambios funcionales ni de UI. Firma pública preservada exactamente:
  `fun ShortsScreen(onBack: () -> Unit, viewModel: ShortsViewModel = hiltViewModel())` (único caller externo verificado vía `grep`: `PlexohNavigation.kt:960`).

| Archivo resultante (`ui/screens/shorts/`) | Estado | Líneas verificadas | Responsabilidad asignada |
|---|---|---:|---|
| `ShortsScreen.kt` | Reducido (4,731 → 924 L) | 924 | Coordinador principal, efectos de ciclo de vida/PiP/pager, drawer host, scaffold, mini-reproductor |
| `ShortsVideoPlaybackPane.kt` | Nuevo | 903 | `VideoPlaybackContent` (reproductor normal/dos paneles, pistas/calidad/subtítulos/cast, lista de relacionados) |
| `ShortsDialogsAndSheets.kt` | Nuevo | 854 | `YouTubeHubDialogsAndSheetsHost`, `YouTubeHubSettingsSheet`, `ShortsPlaylistDialog`, `YouTubeHubDownloadDialog` |
| `ShortsPlayerControlsAndFormatters.kt` | Nuevo | 810 | `FullscreenVideoOverlay`, `PlayerGestureOverlay`, `FullscreenVideoSeekSection`, `PortraitVideoSeekSection`, `ShortPageProgressRow`, formateadores y acciones compartir/abrir |
| `ShortsFeedPagePane.kt` | Nuevo | 771 | `ShortPageContent` (página vertical de Short, chips de calidad/audio/auto-avance) y `ShortActionButton` |
| `ShortsTopBarAndDrawer.kt` | Nuevo | 703 | `YouTubeHubTopBar`, `YouTubeHubNavigationDrawerSheet`, vistas de `Canales`, `Guardados` e `Historial` |
| `ShortsVideoResultsList.kt` | Nuevo | 397 | `VideoResultsList` (grilla adaptativa 1/2/3 columnas y carrusel `Continuar viendo`) |

- **Verificación estática realizada (sin Gradle/build local):**
  - Lectura completa de las 4,731 líneas originales de `ShortsScreen.kt` y de los 7 archivos resultantes.
  - Verificación de balance de llaves y paréntesis (`brace_diff=0`, `paren_diff=0`) en todos los archivos de `shorts/`.
  - Verificación de duplicados en declaraciones de nivel superior dentro de `com.cdgapp.plexoh.ui.screens.shorts`: **0 colisiones**.
  - Verificación de imports no utilizados en los 7 archivos UI de `shorts/`: **0 imports sin uso** (se retiraron `focusManager`, `density` y `headerHeightPx` que quedaron obsoletos en `ShortsScreen.kt`).
  - **Nota:** `ShortsViewModel.kt` (2,208 L), `YouTubeHubDetailsSheet.kt` (455 L) y `YouTubeHubOptionsSheet.kt` (539 L) no se modificaron en este paso. En `ShortsViewModel.kt:6` se detectó de paso 1 import potencialmente sin uso (`androidx.media3.common.Player`), dejado intacto por estar fuera del alcance de esta división.
- **Estado de validación:** **Pendiente compilar/validar en GitHub Actions** (compilación Kotlin/Compose, `ktlint`/`detekt`, Android Lint y unit tests).

---

## 3. Control de Avance (§11 — Métricas Reales Verificadas)

> Regla: no se reportan porcentajes globales no certificados porque la auditoría línea a línea del resto de archivos del repositorio sigue en curso.

- **Archivos relevantes medidos en disco (`.kt`, `.java`, `.xml`, `.kts`, `.yml`, `.yaml`, `.md`, `.pro`, `.properties`, `.toml`, excluyendo `.git/`, `.gradle/`, `build/`, `.aistudio/`, `public/`):**
  - **186 archivos / 75,749 líneas** inmediatamente antes de guardar este archivo (**187 archivos** con `SEGUIMIENTO_MAESTRO_PLEXOH_F2.md`).
- **Archivos de tests existentes detectados en `app/src/test/`:** 16 archivos (2,792 líneas totales; `KaraokeStudioWorkerAndSchedulerTest.kt` 514 L, `TestFakes.kt` 507 L, `RealStreamSnifferEngineTest.kt` 305 L, `LibraryViewModelTest.kt` 237 L, `RealShieldFilterProviderTest.kt` 195 L, `ConcurrencyAndUpdaterTest.kt` 184 L, `OnnxStemSeparatorEngineTest.kt` 180 L, `CastAndProxyTest.kt` 174 L, `PlexohDatabaseMigrationTest.kt` 172 L, `SnifferViewModelTest.kt` 160 L, `KaraokeUiResumptionTest.kt` 151 L, `RuleMatcherTest.kt` 149 L, `SocialUrlNormalizerTest.kt` 125 L, `SmartPlayerStrategyTest.kt` 111 L, `ShieldViewModelTest.kt` 87 L, `MainDispatcherRule.kt` 24 L).
- **Cobertura verificada en esta sesión:**
  - **Leídos completamente y trabajados:** `ShortsScreen.kt` (original 4,731 L + versión dividida 924 L), 6 archivos nuevos de `ui/screens/shorts/` (4,438 L), `docs/MAESTRO_PENDIENTES.md` (258 L), `public/assets/aistudio/promt_p_6e3dbee6.txt` (529 L).
  - **Inventariados y medidos por líneas exactas en disco:** los 186 archivos previos (incluidos los 9 archivos Kotlin de `:karaoke-studio`, ~1,969 L en total).
  - **Pendientes de lectura/auditoría técnica completa en disco:** el resto de módulos (`browser/`, `newpipe/`, `ytdlp/`, `shield/`, `sniffer/`, `playback/`, `cast/`, `cookies/`, `backup/`, `karaoke-studio/`, `settings/`, `library/`, `capture/`), que actualmente solo tienen registro histórico en `docs/MAESTRO_PENDIENTES.md` y deben verificarse directamente contra el código vigente en Etapa B.
- **Candidatos a división (`>= 1,000` líneas):** **18 originales** → **1 dividido pendiente de CI** (`ShortsScreen.kt`), **17 restantes `>= 1,000` líneas**.

---

## 4. Inventario de Archivos Grandes Medidos en Disco

### 4.1. Prioridad Alta — Archivos `>= 1,000` líneas (17 vigentes + 1 completado)

| Archivo | Módulo | Líneas verificadas | Responsabilidades principales / notas | Riesgo regresión | División propuesta | Estado |
|---|---|---:|---|---|---|---|
| `ui/screens/shorts/ShortsScreen.kt` *(antes 4,731 L)* | `:app` | **924** *(de 4,731)* | Coordinador YouTube Hub / Shorts | Alto | Dividido en 7 archivos `< 1,000` L (ver §2.1) | **Dividido en disco — Pendiente CI** |
| `ui/screens/browser/PlexohWebView.kt` | `:app` | **3,605** | WebView, `shouldInterceptRequest`, DoH/Shield hooks, puentes JS, DOM/blob sniffer, selectores `<select>`, ciclo de vida | Muy alto | Extraer interceptación/Shield, puente JS/sniffer de DOM/blob, cliente WebView y chrome/hooks | Pendiente auditoría + división |
| `data/engines/newpipe/NewPipeMediaEngine.kt` | `:app` | **2,701** | Extracción YouTube/NewPipe, Shorts, InnerTube/feeds, recomendaciones, metadatos/comentarios/capítulos, caché y fallback | Alto | Separar cliente/InnerTube, parser de feeds/Shorts, extractor de streams/variantes y caché/anti-bot | Pendiente auditoría + división |
| `data/engines/ytdlp/YoutubeDLMediaEngine.kt` | `:app` | **2,384** | Ejecución `yt-dlp`, parsing progreso, dimensiones verticales, miniaturas, formatos/muxing y fallback | Alto | Separar constructor de comandos, parser de salida/progreso, selector de formatos y gestor de subprocesos | Pendiente auditoría + división |
| `ui/screens/shorts/ShortsViewModel.kt` | `:app` | **2,208** | Estado Hub/Shorts, paginación, precarga, colas, descargas, playlists, historial, SponsorBlock, ajustes y `preferredYouTubeVariant` | Alto | Extraer manager de feed/paginación-precarga, gestor de descargas/playlists y resolución de fuentes/variantes | Pendiente auditoría + división |
| `ui/screens/browser/BrowserScreen.kt` | `:app` | **1,900** | UI navegador, barra omnibox, pestañas, menús, descargas/sniffer rápido, diálogos WebView | Medio-Alto | Separar barra superior/omnibox, switcher de pestañas, hojas/menús y overlays del navegador | Pendiente auditoría + división |
| `ui/components/MusicHubSheet.kt` | `:app` | **1,598** | UI Music Hub, colas, búsqueda/sugerencias, controles y playlists | Medio | Separar pestañas/listas del hub, controles/mini-sheets y diálogos | Pendiente auditoría + división |
| `ui/screens/home/HomeScreen.kt` | `:app` | **1,581** | Pantalla de inicio, accesos rápidos, entradas recientes, campana CaptureQueue, tarjetas | Medio | Extraer secciones de inicio, tarjetas y diálogos de entrada | Pendiente auditoría + división |
| `ui/screens/settings/SettingsScreen.kt` | `:app` | **1,562** | Ajustes generales, actualizaciones app, diagnóstico forense/GitHub reporter, reproductor, caché | Medio-Alto | Seguir patrón de `SecurityBackupSettingsSection.kt` (extraer sección Updates, Diagnóstico/GitHub, Reproductor/Red) | Pendiente auditoría + división |
| `data/sniffer/RealStreamSnifferEngine.kt` | `:app` | **1,512** | Sniffer de streams, heurísticas HLS/DASH/MP4, estimación y cabeceras (tiene `RealStreamSnifferEngineTest.kt`) | Alto | Evaluar separación de reglas por protocolo (HLS/DASH/direct) y heurísticas de sniffing | Pendiente auditoría + división |
| `data/shield/RealShieldFilterProvider.kt` | `:app` | **1,382** | Descarga de listas Shield, lectura normal/`content://`, persistencia, compilación caché/prefs (tiene `RealShieldFilterProviderTest.kt`) | Muy alto | Separar `ShieldRulesDownloader`, `ShieldRulesFileRepository` (lectura acotada + escritura atómica) y coordinación | Pendiente auditoría + división + fixes §6.1 |
| `data/playback/YouTubeHubPlaybackManager.kt` | `:app` | **1,363** | Control ExoPlayer Hub/Shorts, audio/subtítulos, SponsorBlock, progreso, fallback AVC y transición servicio | Muy alto | Evaluar separación de estado/progreso, construcción de `MediaSource` (mux/audio tracks) y control de sesión | Pendiente auditoría + división |
| `ui/components/MediaPlayerDialog.kt` | `:app` | **1,356** | Diálogo reproductor integrado, controles, cola y modo fullscreen/pip | Alto | Extraer controles/barra seek, selector de pistas/calidad y diálogo fullscreen | Pendiente auditoría + división |
| `ui/screens/library/LibraryScreen.kt` | `:app` | **1,327** | UI biblioteca local/descargas, filtros, ordenación, acciones por lote (ya tiene `LibraryComponents.kt` 793 L) | Medio | Extraer hojas de acciones, cabecera/filtros y tarjetas faltantes hacia `LibraryComponents.kt` | Pendiente auditoría + división |
| `data/repository/RoomLibraryRepository.kt` | `:app` | **1,261** | CRUD biblioteca/historial/watch-later/playlists, escaneo y `regenerateThumbnails` | Alto | Separar `ThumbnailRegenerator` (incluyendo audio/FFmpeg §6.6) y repositorios por dominio si conviene | Pendiente auditoría + división |
| `ui/screens/browser/BrowserViewModel.kt` | `:app` | **1,170** | Estado pestañas WebView, navegación, notificaciones descarga, sniffer, historial | Alto | Separar coordinador de descargas (revisar doble notificación §6.5) y gestor de pestañas/sesión | Pendiente auditoría + división |
| `ui/components/MediaTrimmerSheet.kt` | `:app` | **1,053** | UI recortador multimedia (timeline, rangos, previsualización, exportación) | Medio | Evaluar separación entre timeline/gestos de recorte y controles/opciones de exportación | Pendiente auditoría |
| `data/shield/RuleMatcher.kt` | `:app` | **1,002** | Motor de matching AdBlock/Shield, bitmasks (`FLAG_DOCUMENT`, `POSITIVE_TYPE_MASK`) (tiene `RuleMatcherTest.kt`) | Crítico | Evaluar si conviene extraer solo tablas/parser de opciones sin romper rendimiento hot-path | Pendiente auditoría (§6.1) |

### 4.2. Franja de Seguimiento — Archivos entre 600 y 999 líneas (evaluar cohesión)

`PlexohNavigation.kt` (972), `CaptureQueueScreen.kt` (967), `FullMusicPlayerSheet.kt` (919), `ShareDownloadActivity.kt` (873), `LibVlcVideoPlayerPanel.kt` (839), `BulkDownloadViewModel.kt` (806), `ShieldAndEnginesScreen.kt` (796), `LibraryComponents.kt` (793), `MusicPlaybackController.kt` (773), `BulkDownloadScreen.kt` (753), `SnifferScreen.kt` (751), `HomeViewModel.kt` (738), `MediaDownloadWorker.kt` (726), `GoogleDlnaScreencastProvider.kt` (689), `Theme.kt` (657), `PlexohCookieManager.kt` (648), `PlexohVideoPlayerPanel.kt` (641), `SocialImageExtractor.kt` (620), `MediaTrimmerEngine.kt` (618), más los 6 nuevos/reducidos de `shorts/` (entre 703 y 924 L). En `:karaoke-studio`, los mayores son `KaraokeStudioWorker.kt` (560 L) y `MdxNetAudioProcessor.kt` (555 L).

---

## 5. Reconciliación de Hallazgos (§6 de `promt_p_6e3dbee6.txt` y `docs/MAESTRO_PENDIENTES.md`)

> Ninguno de los hallazgos listados en §6 se ha marcado como resuelto todavía porque falta inspeccionar cada archivo implicado línea por línea en la Etapa B.

| Área (§6) | Archivos principales identificados en disco | Puntos abiertos registrados para verificar en Etapa B | Pruebas existentes detectadas |
|---|---|---|---|
| **6.1 Shield y reglas** | `RealShieldFilterProvider.kt` (1,382 L), `RuleMatcher.kt` (1,002 L) | Lecturas normales/`content://` sin límite explícito; validación de redirecciones HTTP; lectura limitada que podría aceptar truncamiento silencioso; persistencia sin escritura atómica; desincronización archivo/reglas/caché/prefs ante fallo parcial; `FLAG_DOCUMENT` ausente en `POSITIVE_TYPE_MASK` y semántica `document`/`doc`/`all` | `RealShieldFilterProviderTest.kt` (195 L), `RuleMatcherTest.kt` (149 L) |
| **6.2 Backup y restauración** | `PlexohBackupManager.kt` | Exportación que puede serializar JSON completo antes de verificar tamaño; restauración secuencial no atómica (estado parcial ante fallo); procesamiento duplicado de `shieldAllowlist` y `shield.allowlist`; compatibilidad con copias viejas; exclusión de tokens/secretos (`githubDiagnosticToken`) | Pendiente confirmar cobertura específica |
| **6.3 Cabeceras y datos sensibles** | `RoomLibraryRepository.kt`, `PlexohBackupManager.kt`, `DiagnosticLogger.kt`, `GitHubIssueReporter.kt`, `SocialImageExtractor.kt` | Pérdida de headers HTTP en cola Watch Later; persistencia de `Cookie`/`Authorization` en reproducción/backups; sanitización de logs/diagnósticos/issues | Pendiente confirmar cobertura específica |
| **6.4 Cookies y dominios** | `PlexohCookieManager.kt` (648 L), `DomainUtils` (ubicación por confirmar) | Validación con `endsWith` / subcadenas (falsos positivos y límites de dominio); importación/lectura sin límites explícitos; interrupción de limpieza si falla borrar un archivo; estrategia PSL/dominios registrables | Pendiente confirmar cobertura específica |
| **6.5 Descargas y medios** | `YoutubeDLMediaEngine.kt` (2,384 L), `YtDlpEngineInitializer.kt`, `BrowserViewModel.kt` (1,170 L), `SocialImageExtractor.kt` (620 L), `ShareDownloadActivity.kt` (873 L), `TurboHttpDownloader.kt` | Acumulación de logs yt-dlp, parsing de progreso, dimensiones verticales, miniaturas; instalación/actualización binaria yt-dlp y límites de lectura; doble notificación en `BrowserViewModel`; hosts/extensiones/tamaños en `SocialImageExtractor`; carreras/errores en `ShareDownloadActivity`; limpieza `System.err.println` y Range HTTP 206 en `TurboHttpDownloader` | `ConcurrencyAndUpdaterTest.kt` (184 L) |
| **6.6 Reproductor y WebView** | `PlexohVideoPlayerPanel.kt` (641 L), `PlexohWebView.kt` (3,605 L), `AndroidManifest.xml`, `MainActivity.kt` | Correspondencia de índices y pausa/reanudación en `PlexohVideoPlayerPanel`; memoria blobs, respuestas HTTP y observadores DOM en `PlexohWebView`; crash HTML `<select>`; ciclo de vida WebView al ir/volver del Sniffer; dependencias reales de `usesCleartextTraffic="true"` (LAN/DLNA/descargas) antes de restringir HTTP; audio fantasma y fullscreen/rotación (`ShortsVideoPlaybackPane` usa `key("fullscreen", player)` / `key("portrait", player)` + `onRelease = { view.player = null }` — revisar si participa en recreación de Surface) | `SmartPlayerStrategyTest.kt` (111 L) |
| **6.7 Otros componentes y Karaoke/Cast** | `SocialUrlNormalizer.kt`, `GoogleDlnaScreencastProvider.kt` (689 L), `LanMediaServer.kt`, `DlnaCompatibilityTranscoder.kt`, `LocalStreamHeaderProxy.kt`, `AdGuardDohResolver.kt`, `KaraokeStudioWorker.kt` (560 L), `MdxNetAudioProcessor.kt` (555 L), `OnnxStemSeparatorEngine.kt` (363 L) | Karaoke: OOM en dispositivo real, trabajos duplicados/WorkManager, `DirectFloatBuffer`, N_FFT=6144, fallback FFmpeg `stereotools mlev`, cancelación cooperativa; Cast/DLNA: transcodificación, Range 206/CORS, HLS proxy sin filtrar cookies, `videoOnly` en Cast; DoH: NXDOMAIN RCODE 3 y deduplicación in-flight; Actualizador y diagnóstico forense (`docs/MAESTRO_PENDIENTES.md` §1–§13) | `KaraokeStudioWorkerAndSchedulerTest.kt` (514 L), `OnnxStemSeparatorEngineTest.kt` (180 L), `KaraokeUiResumptionTest.kt` (151 L), `CastAndProxyTest.kt` (174 L), `SocialUrlNormalizerTest.kt` (125 L) |

---

## 6. Orden Recomendado de Próximos Pasos

1. **Validación en GitHub Actions de la división de `ShortsScreen.kt`:**
   - Verificar rama `Plexoh-Update-Code`, estado de CI y que ningún run relevante esté activo.
   - Confirmar compilación Debug/Release, `ktlint`, `detekt`, Android Lint y unit tests sobre los 7 archivos de `ui/screens/shorts/`.
2. **Siguiente auditoría + división controlada (Etapa B/C antes de editar):**
   - **Opción A (mayor tamaño y criticidad UI/Web):** `PlexohWebView.kt` (3,605 L) + `BrowserViewModel.kt` (1,170 L) + `BrowserScreen.kt` (1,900 L), cruzando los puntos de §6.6 (`<select>`, Sniffer, memoria blobs, DoH/Shield intercept).
   - **Opción B (mayor criticidad de seguridad/estabilidad con tests ya presentes):** `RealShieldFilterProvider.kt` (1,382 L) + `RuleMatcher.kt` (1,002 L), conciliando §6.1 y añadiendo pruebas de límites/truncamiento/atomicidad junto con la división.
   - **Opción C (prioridad usuario/memoria en `:karaoke-studio`):** auditoría técnica completa de `KaraokeStudioWorker.kt`, `MdxNetAudioProcessor.kt`, `OnnxStemSeparatorEngine.kt` y `KaraokeWorkScheduler.kt` (§1 de `docs/MAESTRO_PENDIENTES.md`).
3. **Actualización continua:** al completar cada auditoría, fix o división verificada en Actions, actualizar únicamente este archivo (`SEGUIMIENTO_MAESTRO_PLEXOH_F2.md`) junto con los checkboxes verificados en `docs/MAESTRO_PENDIENTES.md`.

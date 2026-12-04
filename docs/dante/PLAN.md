# Dante (fork de Mika) — especificación v0.1 (2026-12-04)

Base: wangzan101/Mika (Apache-2.0). Mantener LICENSE/NOTICE, cambiar marca y paquete.
Compilación: GitHub Actions del fork (ya existen test-apk.yml / ci.yml) → APK sin PC.

## Funciones pedidas y cómo
1. Nombre editable (inicial "Dante"): extender el sistema de Persona (docs/dev/persona.md) con campo nombre; usarlo en identidad del prompt, UI y palabra de activación.
2. Palabra de activación por voz con el nombre actual: sherpa-onnx (ya incluido) keyword spotting; servicio en primer plano.
3. Variedad de voces: TTS ya tiene adaptadores (Sistema, Gemini, OpenAI). Añadir catálogo de voces offline sherpa-onnx (Piper/VITS/Kokoro) descargables + ElevenLabs opcional.
4. Voz propia clonada: ajustes > "Mi voz": grabar ~30 s. Opción nube (ElevenLabs u otro) y opción local/servidor propio (F5-TTS / ZipVoice); en el teléfono solo si el modelo ligero da calidad aceptable — verificar.
5. Control de todas las apps: ya existe (pantalla virtual + accesibilidad).
6. Monitor del teléfono: batería baja, almacenamiento lleno, revisión de seguridad (apps con permisos peligrosos, fuentes desconocidas, actualizaciones de seguridad). Avisos proactivos.
7. Modo susurro / modo silencio: si el teléfono está en silencio o DND → respuestas por texto/vibración, TTS en volumen bajo susurrado, solo urgentes.
8. Despertador creativo: rutina con música (Spotify/YouTube), saludo hablado, clima, agenda, escalado de volumen, variaciones diarias.
9. Estudio: acceso a apuntes (Google Drive/Docs, Notion, Obsidian vía MCP), resúmenes, tarjetas, quizzes.
10. Personalidad/forma de trabajar: prompt de identidad propio: respuesta primero, toma postura, investiga con fuentes, anticipa (información de internet y chats cuando surge el tema), pide confirmación antes de pagar/enviar.
11. Proactividad: disparadores por notificaciones/chats + búsqueda web cuando un tema aparece.
12. Auto-mejora (clave): registro de "herramientas faltantes" cuando una tarea falla o cuesta; busca en GitHub repos/servidores MCP/plugins; instala en caliente lo que sea MCP/plugin; para cambios de código abre issue/PR en el fork → Actions compila → actualización. Nunca se auto-modifica sin aprobación del usuario.

## Requisito clave añadido (2026-12-04 17:11)
Modo de trabajo tipo Hark: trabaja en silencio, se anticipa, investiga, CREA la mejora por sí mismo (herramienta, plugin, MCP o PR de código) y luego entrega un informe breve: qué construyó, por qué, y cuánto mejora la productividad (tiempo ahorrado, tareas que ahora puede hacer). Solo mejoras de alto impacto; el usuario aprueba antes de instalar código nuevo.

## Interfaz estilo Jarvis (2026-12-04 17:13)
HUD holográfico: fondo negro/azul profundo, cian brillante, orbe/reactor central animado que pulsa con la voz, anillos concéntricos giratorios, paneles translúcidos con líneas finas, tipografía tecnológica (Orbitron/Rajdhani), widgets circulares (batería, almacenamiento, red, CPU, clima, hora), transcripción en vivo, sonidos sutiles de interfaz. Diseño original inspirado (sin logos/assets de Marvel). Implementar en Jetpack Compose (Canvas + animaciones) como tema reemplazando la UI de chat de Mika.

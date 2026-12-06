# Dante — hoja de ruta

## Fase 1 (esta PR)
- [x] Cambio de marca Mika → Dante (nombre, textos en todos los idiomas, icono original, `applicationId` `com.dante1k.dante`, NOTICE).
- [x] Nombre del asistente editable (Ajustes › Dante), por defecto «Dante», usado en el prompt del sistema.
- [x] Personalidad por defecto en español (objetiva, proactiva, concisa, tono mayordomo).
- [x] Tema HUD por defecto (oscuro, cian) + «reactor» animado en la pantalla de voz.
- [x] Alertas de batería baja y almacenamiento casi lleno (WorkManager, cada 30 min).
- [x] Modo susurro y respuesta por texto con el teléfono en silencio (lectura en voz alta del chat).
- [x] Despertador Dante (música + saludo hablado).

## Pendiente / siguientes fases
- [ ] **Clonación de voz** («Mi voz»): grabar ~30 s; opción nube (ElevenLabs u otro) y opción local/servidor propio (F5-TTS / ZipVoice). Verificar calidad en el teléfono antes de ofrecerla.
- [ ] **Auto-mejora / código que se modifica a sí mismo**: registro de herramientas que faltan, búsqueda de MCP/plugins en GitHub, instalación en caliente de MCP/plugins y PRs al fork compiladas por Actions. Siempre con aprobación del usuario antes de instalar código.
- [ ] Palabra de activación con el nombre actual (sherpa-onnx keyword spotting, servicio en primer plano).
- [ ] Catálogo de voces offline (Piper/VITS/Kokoro) y ElevenLabs opcional.
- [ ] Revisión de seguridad del teléfono (apps con permisos peligrosos, fuentes desconocidas, parches de seguridad).
- [ ] Modo susurro también en llamadas de voz (ahora solo afecta a la lectura en voz alta del chat) y solo avisos urgentes con No molestar.
- [ ] Despertador: música de Spotify/YouTube, clima y agenda en el saludo, saludo generado por el modelo, varios horarios.
- [ ] HUD completo: widgets circulares (batería, almacenamiento, red, CPU, clima, hora), tipografía tecnológica, transcripción en vivo y sonidos de interfaz; sustituir la UI de chat.
- [ ] Textos de las pantallas de Dante como recursos traducidos (ahora español/inglés en código).
- [ ] El comprobador de actualizaciones y los enlaces de «Acerca de» siguen apuntando a las versiones de Mika; apuntarlos a releases de Dante o desactivarlos.
- [ ] Estudio (Drive/Notion/Obsidian vía MCP), proactividad por notificaciones/chats.

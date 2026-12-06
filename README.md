<div align="center">

# Dante

**Asistente de IA para Android, estilo mayordomo: conciso, objetivo y proactivo.**

Dante es un fork modificado de [Mika](https://github.com/wangzan101/Mika) (Apache-2.0).
Conserva todo lo que Mika sabe hacer (manejar apps en una pantalla virtual, navegar, ejecutar código,
llamadas, datos del teléfono) y añade una identidad propia.

[English](README.en.md) · [README original de Mika](docs/upstream/README.mika.md)

</div>

## Qué añade Dante (fase 1)

- **Marca Dante**: nombre, icono original y `applicationId` `com.dante1k.dante`, así que se instala junto a Mika.
- **Nombre editable**: Ajustes › Dante › Nombre del asistente (por defecto «Dante»). Se usa en el prompt del sistema, avisos y saludos.
- **Personalidad por defecto en español**: recomendaciones objetivas y razonadas, proactiva, concisa, tono de mayordomo.
- **Tema HUD**: fondo azul muy oscuro, acentos cian y un «reactor» circular animado en la pantalla de voz que reacciona al escuchar y al hablar. Es el tema por defecto.
- **Salud del teléfono**: avisos en segundo plano (WorkManager) cuando la batería baja de 15 % sin cargar o queda menos de 10 % de almacenamiento.
- **Modo susurro y modo silencio**: voz más baja, lenta y breve; con el teléfono en silencio/vibración responde por notificación.
- **Despertador Dante**: alarma diaria con música (propia o tono del sistema) y un saludo hablado con la hora y una frase motivadora.

Hoja de ruta: [docs/dante/ROADMAP.md](docs/dante/ROADMAP.md).

## Compilar

Requiere JDK 17 y Android SDK 36.

```bash
./gradlew :app:assembleDebug
```

En GitHub, el workflow **Dante APK** (`.github/workflows/dante-apk.yml`) compila el APK de depuración en cada push a ramas `dante-*` y lo deja como artefacto.

## Licencia

Apache-2.0, igual que Mika. Ver [LICENSE](LICENSE) y [NOTICE](NOTICE).

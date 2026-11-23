# Offline PCM test corpus

These clips are pre-generated, signed 16-bit little-endian, mono PCM at
24,000 Hz. They are intended only as a deterministic test corpus while the
remote TTS provider is unavailable.

| File | Transcript |
| --- | --- |
| `greeting.pcm` | 你好，我是你的中文老师。我们一起练习吧。 |
| `network_error.pcm` | 网络连接失败。请检查网络后再试一次。 |
| `practice_hello.pcm` | 很好！请跟我说：你好。 |
| `how_are_you.pcm` | 你今天怎么样？ |

Matching WAV containers and raw PCM files are packaged in the Flutter app
under `assets/audio/offline_tts/`. The app currently plays the WAV form so
Android's native player can clock the existing lip-sync renderer. The raw
PCM form is retained for the WebSocket/AudioTrack streaming migration.

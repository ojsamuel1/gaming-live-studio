# Gaming Live Studio Product Roadmap

## Architecture
- Existing website: dashboard, account, destinations, media library, analytics.
- Android: Kotlin + MediaProjection + foreground service.
- iOS: Swift + ReplayKit broadcast extension.
- Desktop: native capture clients for Windows and macOS.
- Streaming core: encoder abstraction, RTMP/RTMPS transport and reconnect controller.
- Backend: authentication, encrypted destination credentials, session metadata and optional cloud media sync.

## Delivery rule
A feature is not considered complete until implemented and tested on real supported devices. UI-only controls are not counted as working features.

### 0.2 Android capture foundation
Native screen recording, MP4/H.264, 1080p maximum target, 30 FPS, explicit permission and persistent notification.

### 0.3 Reliability
Device codec probing, safe fallback profiles, rotation handling, storage monitoring, interrupted-recording recovery and MediaStore library.

### 0.4 Audio
Microphone permission and foreground-service support, internal playback capture where Android/source-app policy permits, mixer, mute, gain and sync.

### 0.5 Live transport
H.264/AAC pipeline, RTMP/RTMPS, reconnect, connection status and secure server-side destination credentials.

### 0.6 Studio
Facecam, overlays, scenes, scoreboard, chat, alerts and replay buffer.

### 0.7 Ecosystem
Website account linking, media sync, Facebook/YouTube/Twitch integrations, TikTok where approved access permits, analytics and device management.

### 1.0 Multi-platform
Windows/macOS capture clients, iOS ReplayKit client, shared account/session model, accessibility, security review and release pipeline.

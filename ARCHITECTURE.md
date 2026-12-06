# Gaming Live Studio architecture plan

## Product shape

Use a shared web control plane plus platform-specific capture clients. Do not attempt to make a browser page perform every operating-system capture task.

### Web dashboard
- React + TypeScript can replace the current static prototype as the application grows.
- Dashboard, settings, scene editor, recording catalogue and session orchestration.
- Authentication and user preferences can be added with a backend.
- GitHub Pages is suitable for static dashboard hosting only, not a secure media relay or secret store.

### Android companion
- Kotlin native app.
- MediaProjection consent flow for screen capture.
- Foreground service and persistent notification while capturing.
- AudioPlaybackCapture only where Android version, app capture policy and user consent allow it.
- Microphone capture through Android audio APIs.
- Hardware video encoding where supported.
- RTMPS/secure transport through a vetted media library or a controlled relay.
- Secure credential storage using Android Keystore.
- Handle projection revocation, rotation, interruptions, thermal state and battery.

### iOS companion
- Swift app plus ReplayKit Broadcast Upload Extension.
- User-initiated system broadcast picker and explicit capture consent.
- Respect ReplayKit lifecycle and app/OS restrictions.
- Store credentials in Keychain.
- Test on physical devices; simulator is not sufficient for broadcast validation.

### Desktop
- Tauri shell with platform-specific capture APIs or a vetted capture/encoding engine.
- Windows: supported graphics capture APIs and hardware encoders.
- macOS: ScreenCaptureKit and appropriate user permissions.
- Signed installers and update mechanism.

### Broadcast service
- Do not put Facebook stream keys or provider secrets in frontend JavaScript.
- For direct RTMPS, native/desktop clients should use secure secret storage and TLS transport.
- If a relay is used, it needs authentication, access control, rate limits, abuse controls, monitoring, cost limits and secure secret handling.
- Confirm Facebook Live Producer/API availability and current account permissions before implementation.
- Add one destination at a time; test Facebook first, then YouTube, Twitch and TikTok where eligible.

## Quality targets (to validate, not promises)
- Balanced preset target: 720p at 30 FPS where device/network support it.
- High preset: device/network-dependent; never force 60 FPS on a weak device.
- Adaptive bitrate should react to sustained throughput and dropped-frame metrics.
- Preserve local recording when broadcast connection fails where hardware permits.
- Show truthful connection/recording states and actionable errors.

## Development sequence
1. Static dashboard and browser prototype (current package).
2. Persisted media library and app settings.
3. Android capture proof-of-concept on target phone.
4. Native encoder and Facebook RTMPS test stream.
5. Audio mixer, camera and scene composition.
6. Resilience, diagnostics and battery/thermal optimization.
7. iOS ReplayKit implementation and physical-device testing.
8. Desktop capture clients.
9. Other destination integrations and analytics.
10. Security, privacy, accessibility, load and release testing.

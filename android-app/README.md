# Gaming Live Studio — Native Android Foundation

Version 0.2.0 | Package `com.ojsamuel.gaminglivestudio`

This is the native Android companion foundation for the existing Gaming Live Studio website. It implements Android MediaProjection screen capture and local MP4/H.264 video recording.

## Implemented
- Native Kotlin Android application.
- Explicit Android screen-capture consent flow.
- MediaProjection foreground service and persistent stop notification.
- MP4/H.264 screen recording.
- Maximum 1920×1080 target without upscaling the source display.
- 30 FPS target and adaptive bitrate by capture dimensions.
- Cleanup when Android revokes screen capture.
- No added watermark and no broad storage permission.

## Not yet implemented
- Microphone or internal/game audio capture and mixing.
- Facebook, YouTube, TikTok or Twitch live broadcasting.
- Upload/sync with the website.
- Facecam, overlays, scenes, chat, alerts, analytics and replay buffer.
- Public media-library indexing/export controls.

1080p is a maximum target, not a guarantee. Device display resolution and hardware encoder support determine the actual result. A 720p display cannot produce genuine 1080p detail. Some games/system surfaces block capture. Android's system consent prompt and recording indicator are mandatory.

## Phone-friendly GitHub build
1. Keep all existing website files.
2. Extract this ZIP. It contains an `android-app` folder and a `.github` folder. Upload both into the root of your existing `gaming-live-studio` repository. Keep your existing website files; do not replace them.
3. Commit the files.
4. Open the repository's Actions tab and run **Build Android APK** (or wait for the upload-triggered run).
5. Download the `gaming-live-studio-debug-apk` artifact from the completed workflow.
6. Extract the artifact and install the APK on your Android phone.

The workflow builds a debug APK. A release-signed APK and Play Store publishing require a signing key that must remain private and must never be committed to GitHub.

## Local build
Requires JDK 17, Android SDK 36 and Gradle 8.13:
`gradle assembleDebug`

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Roadmap
1. Real-device compatibility tests, codec probing, rotation, storage monitoring and media-library integration.
2. Microphone capture and internal playback capture where Android and source-app policy permit it.
3. Audio mixer, A/V sync, thermal/battery/network health and adaptive profiles.
4. H.264/AAC streaming pipeline, RTMP/RTMPS, reconnect and secure destination credentials.
5. Facebook/YouTube/Twitch integrations; TikTok only where approved account/API access permits.
6. Facecam, scenes, overlays, chat, alerts and replay buffer.
7. Website account linking, media sync, analytics and device management.
8. Windows/macOS capture and iOS ReplayKit companion.

## Security
No passwords, stream keys or OAuth tokens are included. Never commit secrets to GitHub. Capture begins only after explicit Android system approval.

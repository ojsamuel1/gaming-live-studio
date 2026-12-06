# Master feature checklist and audit

Status meanings:
- **Included**: present in this starter build.
- **Prototype**: limited browser implementation; not a production/native implementation.
- **Planned**: requires later engineering and integration.
- **Conditional**: depends on OS, device, platform API, permissions or account eligibility.

| # | Master feature area | Status | Audit notes |
|---|---|---|---|
| 1 | Streaming dashboard | Included | Overview, capture status, recording count, mic status, quick actions, readiness checklist |
| 2 | Advanced screen recording | Prototype | Browser `getDisplayMedia` requests 1920×1080 at 30 FPS where supported + `MediaRecorder`, optional mic, preview, timer, download; actual source resolution is device/browser-dependent; not mobile app capture, no guaranteed MP4 or recovery |
| 3 | Facebook Live | Planned | Secure Live Producer setup guidance only; no direct broadcast yet |
| 4 | Multi-platform streaming | Planned | YouTube, TikTok and Twitch require separate supported integrations and access |
| 5 | Audio studio | Prototype | Optional microphone and browser-provided display audio; no mixer/noise suppression/independent routing |
| 6 | Camera / facecam | Planned | Requires native capture/compositing or supported desktop pipeline |
| 7 | Broadcast overlays | Planned | Architecture roadmap only; no overlay compositor yet |
| 8 | Scene management | Planned | Architecture roadmap only |
| 9 | Live chat / audience interaction | Planned | Requires platform APIs, permissions and moderation design |
| 10 | Alerts / notifications | Planned | Requires platform integrations and notification permissions |
| 11 | Video production | Planned | No editor, intro/outro builder or thumbnail editor yet |
| 12 | Recording library | Prototype | In-memory session list and download; not persistent after page close |
| 13 | Smart streaming engine | Planned | No adaptive network controller or relay engine yet |
| 14 | Device compatibility | Planned | Responsive web UI; native Android/iOS/Windows/macOS capture is not included |
| 15 | Advanced settings | Prototype | Basic quality preset and theme; detailed encoder controls later |
| 16 | Analytics | Planned | No historical metrics backend yet |
| 17 | Security / privacy | Foundation | No credentials collected; future auth, secret storage, device sessions and audits required |
| 18 | Premium UX | Included | Responsive dark UI, mobile navigation, no injected watermark or ads |
| 19 | Advanced differentiators | Planned | Smart assistant, auto recovery, presets, replay buffer and health score need implementation |
| 20 | Application screens | Included/partial | Dashboard, Capture Studio, Recordings, Destinations and Settings; future screens remain planned |

## Release gate

Do not call the product production-ready or “top 1” until:
1. Real-device capture tests pass on each supported OS/version.
2. Facebook broadcast is implemented using a supported encoder flow and verified on a test Page.
3. Audio/video sync, dropped frames, reconnect behavior and thermal/battery behavior are tested.
4. Credentials are protected server-side or in OS secure storage.
5. Accessibility, privacy, error handling and recovery tests pass.
6. iOS and desktop builds are signed, packaged and tested.
7. Multi-platform streaming is tested against each destination's current rules and account eligibility.

A feature marked Planned must not be presented to users as working.

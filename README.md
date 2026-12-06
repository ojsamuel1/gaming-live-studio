# Gaming Live Studio — Personal Edition

A mobile-first personal streaming dashboard starter project.

## Included in this package

- Responsive dark gaming dashboard
- Capture Studio UI
- Browser screen capture requests a 1920×1080 source at 30 FPS where supported using `getDisplayMedia()`
- Local browser recording using `MediaRecorder`
- Optional microphone capture
- Preview, timer, recording list, download and delete
- Settings for theme and recording bitrate preset
- Facebook Live setup guidance and a link to Live Producer
- Feature roadmap and technical limitations

## Important: what this build does and does not do

This is **Stage 1 / web foundation plus a limited browser capture prototype**, updated with a 1080p capture target. It is not yet a complete cross-platform broadcast product.

- Browser screen capture is only available in supported browsers and secure contexts (HTTPS or localhost).
- A browser usually cannot capture another mobile app's gameplay in the background. Android needs a native MediaProjection companion app; iOS needs ReplayKit broadcast-extension work.
- This build does **not** send a live stream to Facebook. Direct RTMPS broadcasting needs a native/desktop encoder and secure stream configuration. Never paste a Facebook stream key into this repository or client-side code.
- The app requests a 1920×1080 capture source and uses a higher recording bitrate for the balanced/high presets. Actual resolution depends on the source, browser and device; the preview reports the dimensions the browser actually provides. Browser recordings are WebM where supported, not guaranteed MP4. They remain in page memory until downloaded; download important clips before closing the page.
- System/game audio availability depends on browser, OS, source picker and device. Microphone capture requires permission.
- No external analytics, account system, backend, cloud recording, chat integration or multi-platform relay is included yet.

## Run it

### Quick local test
Open `index.html` in a modern browser. Some capture APIs will not work from a `file://` URL.

### Recommended GitHub Pages deployment
1. Create a GitHub repository.
2. Upload all files and folders from this package to the repository root.
3. Commit the files to the `main` branch.
4. In GitHub, open **Settings → Pages**.
5. Under **Build and deployment**, choose **Deploy from a branch**.
6. Select branch `main`, folder `/ (root)`, then Save.
7. Wait for GitHub Pages to publish the site, then open the HTTPS URL.

Capture permissions require HTTPS and a supported browser. GitHub Pages provides HTTPS.

## Mobile workflow

Use your Android browser to manage the repository and open the deployed dashboard. The web page itself cannot replace Android's system screen recorder or a native MediaProjection app. Native app builds require a cloud build pipeline or Android build environment and must be tested on real devices.

## Security

- No Facebook access token or stream key is requested or stored by this project.
- Do not commit credentials, signing keys, API secrets or private configuration files.
- A future broadcast backend must use authenticated, server-side secret storage and least-privilege access.
- Ask permission before recording or broadcasting other people's content or voices.

## Project structure

- `index.html` — app shell and screens
- `styles.css` — responsive visual system
- `app.js` — navigation, browser capture and recording logic
- `manifest.webmanifest` — installable web app metadata
- `assets/icon.svg` — app icon
- `FEATURE-CHECKLIST.md` — master blueprint audit
- `ARCHITECTURE.md` — staged implementation architecture

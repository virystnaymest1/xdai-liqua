# XD AI Studio — Remote Linux Android Build Server

Compile Native Android / React Native / Capacitor Gradle `.zip` projects and AI Studio / Vite web bundles on your own Linux server without GitHub. Supports Release APK, Debug APK, and Release APK + AAB targets, plus AAB -> universal APK conversion (`POST /api/convert-aab`, multipart field `aabFile`, optional form field `signing=debug|upload`; poll `statusUrl`, then download from `downloadUrl`). Optional: `BUILD_TIMEOUT_MS` (default 20 minutes), `CONVERT_TIMEOUT_MS` (default 5 minutes) and `JOB_RETENTION_MS` (default 24 hours). Converted APKs are signed with the server debug keystore by default (`signing=upload` uses the server upload keystore), so they will not update Play Store installs signed with the original key.

## Quick Deploy (Docker / Railway / Render / Fly.io / VPS)
1. Upload these 3 files (`Dockerfile`, `package.json`, `server.js`) to a new repository or VPS.
2. Deploy with Docker (port `8080`, recommended RAM: 4 GB).
3. Required security: set environment variable `BUILD_API_KEY=your-secret-key` (server refuses to start without it).
4. Open **XD AI Studio** on your phone -> **Account** (or **Remote Cloud Builder**) -> paste your Server URL (e.g. `https://your-app.onrender.com`) and the same API key!
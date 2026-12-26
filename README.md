# MovieHouse

Fresh Android project for a single MovieBox catalogue source. No AnyFilm code or alternate movie providers are included. Live TV remains a separate feature.

Android: Kotlin, Jetpack Compose, Retrofit/OkHttp, and AndroidX Media3. APK builds: GitHub Actions. Backend target: a cloud container service, not the user's laptop. Offline viewing will use locally stored downloads; live broadcasts still require internet.

Selected API candidate: https://github.com/faisaljs/Moviebox-API. It is an unofficial FastAPI wrapper with home/catalogue, search, title details, stream metadata, MP4 proxy, and subtitle routes. It depends on an undocumented upstream and can break. Do not bypass paid entitlements, DRM, preview restrictions, or other access controls.

The API is not hosted publicly by the project. Cloud deployment requires a hosting account and a protected HTTPS endpoint. This is a clean starting scaffold; backend deployment, catalogue rendering, playback, downloads, and device testing are not complete or verified.

# MovieHouse

MovieHouse is an Android movie and series app using one content integration: the MovieBox API. The app's customer-facing interface is branded as MovieHouse and uses neutral labels such as Movies, Series, Search, My List, and Downloads.

## App scope

- One movie/series source only: MovieBox API.
- No AnyFilm integration and no alternate movie providers.
- Live TV has been removed.
- Android app: Kotlin, Jetpack Compose, Retrofit/OkHttp, and AndroidX Media3.
- APK builds run through GitHub Actions; the user's laptop is not required to stay online.
- Offline viewing is intended to use files downloaded onto the phone.

## Backend and costs

The Android project currently contains an API client interface, but its configured base URL is a placeholder. The catalogue, search, playback, and download flows are not yet connected or verified.

The selected API candidate is https://github.com/faisaljs/Moviebox-API, an unofficial FastAPI wrapper. It requires a running HTTPS server; GitHub Actions only builds the APK and does not host this API. A free hosting tier or Cloudflare Worker/R2 setup may be possible, but free quotas, sleep limits, provider terms, and future pricing apply. Do not promise zero cost or deploy paid resources without the owner's approval. R2 is optional caching/storage, not the MovieBox catalogue or API itself.

## Safety and limitations

Use only streams and downloads the upstream service makes available to the user. Do not bypass DRM, paid entitlements, preview restrictions, or other access controls. The upstream API is undocumented and may change or become unavailable.

## Current status

This is still a starting scaffold. Catalogue rendering, working search, title details, streaming, download management, saved-list persistence, backend deployment, and real-device testing remain to be implemented and verified.

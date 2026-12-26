# MovieBox API selection

Selected candidate: https://github.com/faisaljs/Moviebox-API

Reasons: FastAPI REST interface, Docker support, home/catalogue, search, title details, stream metadata, MP4 proxy, subtitles, and an MIT license in the upstream repository.

Limitations: unofficial wrapper over an undocumented upstream; not a hosted public service. Cloud deployment needs a hosting account and a protected HTTPS endpoint. Do not expose operator/debug routes or token diagnostics publicly. Do not bypass paid entitlements, DRM, preview restrictions, or other access controls. If no playable source is returned, show that honestly.

Android contract: GET /health, GET /home, GET /search?q=..., GET /detail/{slug}, GET /api/stream/{subject_id}?detail_path=...&se=...&ep=...

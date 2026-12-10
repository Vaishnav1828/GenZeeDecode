# Gemini proxy for GenzDecode

A key inside an Android APK can be extracted by anyone who downloads the app. For a public
release, the app talks to this small proxy instead, and only the proxy knows the Gemini key:

```
Android app  ──►  this proxy (holds GEMINI_API_KEY)  ──►  Gemini API
```

## Deploy (Cloudflare Workers, free tier is enough to start)

1. `npm install -g wrangler` and `wrangler login`
2. In this folder: `wrangler init --from-dash` is not needed; create `wrangler.toml`:
   ```toml
   name = "genzdecode-proxy"
   main = "worker.js"
   compatibility_date = "2026-12-01"
   [vars]
   GEMINI_MODEL = "gemini-3.5-flash"
   ```
3. `wrangler secret put GEMINI_API_KEY` (paste your key)
4. `wrangler deploy` and copy the `https://...workers.dev` URL.
5. In the app's `.env`, set `GENZ_AI_PROXY_URL=https://<your-worker>.workers.dev` and rebuild.

## Before a public launch

- Add abuse protection: Cloudflare rate limiting rules, and ideally Firebase App Check
  (the project already includes the App Check dependency) so only your app can call the proxy.
- Keep logging off for request bodies; they contain users' messages.

// GenzDecode Gemini proxy (Cloudflare Worker).
//
// Keeps the Gemini API key on the server so it is never shipped inside the APK.
// The app POSTs the same JSON body it would send to Gemini's generateContent; this worker
// adds the key, forwards the request and returns Gemini's answer unchanged.
//
// Secrets / vars (set with `wrangler secret put` / wrangler.toml):
//   GEMINI_API_KEY  (secret)  your Gemini key
//   GEMINI_MODEL    (var)     e.g. "gemini-3.5-flash"
//   APP_TOKEN       (secret, optional) shared token the app sends in X-App-Token.
//                   A token in the APK is not a real secret; for public release use
//                   Firebase App Check or similar to prove requests come from your app.
//
// Nothing is logged or stored: the message text only passes through.

const MAX_BODY_BYTES = 16 * 1024;

export default {
  async fetch(request, env) {
    if (request.method !== "POST") return new Response("Method not allowed", { status: 405 });

    if (env.APP_TOKEN && request.headers.get("X-App-Token") !== env.APP_TOKEN) {
      return new Response("Unauthorized", { status: 401 });
    }

    const body = await request.text();
    if (body.length > MAX_BODY_BYTES) return new Response("Payload too large", { status: 413 });

    // Only forward the fields the app is expected to send.
    let parsed;
    try {
      parsed = JSON.parse(body);
    } catch {
      return new Response("Bad JSON", { status: 400 });
    }
    const forward = {
      contents: parsed.contents,
      generationConfig: parsed.generationConfig,
    };

    const model = env.GEMINI_MODEL || "gemini-3.5-flash";
    const upstream = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`,
      {
        method: "POST",
        headers: { "Content-Type": "application/json", "x-goog-api-key": env.GEMINI_API_KEY },
        body: JSON.stringify(forward),
      }
    );

    return new Response(upstream.body, {
      status: upstream.status,
      headers: { "Content-Type": "application/json" },
    });
  },
};

const gatewayBaseUrl = import.meta.env.VITE_GATEWAY_BASE_URL || "http://localhost:8080";

export async function apiRequest(path, options = {}) {
  const method = options.method || "GET";
  const headers = { ...(options.headers || {}) };

  if (options.token) {
    headers["Authorization"] = `Bearer ${options.token}`;
  }

  if (options.body !== undefined) {
    headers["Content-Type"] = "application/json";
  }

  const response = await fetch(`${gatewayBaseUrl}${path}`, {
    method,
    headers,
    body: options.body === undefined ? undefined : JSON.stringify(options.body)
  });

  const contentType = response.headers.get("content-type") || "";
  const payload = contentType.includes("application/json") ? await response.json() : await response.text();

  if (!response.ok) {
    const message = typeof payload === "string" ? payload : payload.title || payload.description || JSON.stringify(payload);
    throw new Error(message || `HTTP ${response.status}`);
  }

  return payload;
}

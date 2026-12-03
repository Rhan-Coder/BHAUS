const BASE = import.meta.env.VITE_API_URL || "/api";

export const getToken = () => localStorage.getItem("bhaus_token");

export async function api(path, method = "GET", body) {
  const isFormData = typeof FormData !== "undefined" && body instanceof FormData;
  const res = await fetch(BASE + path, {
    method,
    headers: {
      ...(!isFormData ? { "Content-Type": "application/json" } : {}),
      ...(getToken() ? { Authorization: "Bearer " + getToken() } : {}),
    },
    body: body ? (isFormData ? body : JSON.stringify(body)) : undefined,
  });
  const data = await res.json().catch(() => ({}));
  if (res.status === 401 && getToken()) {
    localStorage.clear(); // login expired
    location.reload();
  }
  if (!res.ok) throw new Error(data.error || "Request failed");
  return data;
}

export async function apiBlob(path) {
  const res = await fetch(BASE + path, {
    headers: getToken() ? { Authorization: "Bearer " + getToken() } : {},
  });
  if (res.status === 401 && getToken()) {
    localStorage.clear();
    location.reload();
  }
  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.error || "Request failed");
  }
  return res.blob();
}

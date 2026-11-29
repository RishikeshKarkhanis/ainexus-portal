const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

function isJwtExpired(token) {
  try {
    const payload = JSON.parse(atob(token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/")));

    return !payload.exp || Date.now() >= payload.exp * 1000;
  } catch {
    return true;
  }
}

function expireUserSession() {
  localStorage.removeItem("authToken");
  localStorage.removeItem("authUser");

  window.dispatchEvent(new Event("auth:expired"));
}

export async function apiRequest(endpoint, options = {}) {
  const token = localStorage.getItem("authToken");

  if (token && isJwtExpired(token)) {
    expireUserSession();
    throw new Error("Your session has expired. Please log in again.");
  }

  return sendRequest(endpoint, options, token);
}

export async function adminApiRequest(endpoint, options = {}) {
  const token = sessionStorage.getItem("adminToken");

  if (!token || isJwtExpired(token)) {
    sessionStorage.removeItem("adminToken");
    throw new Error("Admin session expired. Please login again.");
  }

  return sendRequest(endpoint, options, token);
}

async function sendRequest(endpoint, options, token) {
  const headers = new Headers(options.headers || {});

  if (options.body instanceof FormData) {
    headers.delete("Content-Type");
  } else if (!headers.has("Content-Type")) {
    headers.set("Content-Type", "application/json");
  }

  if (token) {
    headers.set("Authorization", `Bearer ${token}`);
  }

  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    ...options,
    headers,
  });

  if (response.status === 204) {
    return null;
  }

  const data = await response.json().catch(() => null);

  if (!response.ok) {
    throw new Error(data?.detail || data?.message || data?.error || `Request failed with status ${response.status}`);
  }

  return data;
}

// Toutes les requêtes vers le backend passent par ce fichier.
// L'adresse vient du fichier .env (VITE_API_URL).
export const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

/** Erreur renvoyée par l'API, au format ErrorResponse du backend. */
export class ApiError extends Error {
  constructor(status, message, details) {
    super(message);
    this.status = status;
    this.details = details || [];
  }
}

async function request(method, path, body) {
  let response;
  try {
    response = await fetch(API_URL + path, {
      method,
      headers: body ? { 'Content-Type': 'application/json' } : undefined,
      body: body ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw new ApiError(0, "Impossible de joindre l'API (backend arrêté, mauvais port ou CORS)");
  }
  if (response.status === 204) return null;
  const text = await response.text();
  const data = text ? JSON.parse(text) : null;
  if (!response.ok) {
    throw new ApiError(response.status, data?.message || `Erreur ${response.status}`, data?.details);
  }
  return data;
}

export const api = {
  get: (path) => request('GET', path),
  post: (path, body) => request('POST', path, body),
  put: (path, body) => request('PUT', path, body),
  patch: (path, body) => request('PATCH', path, body),
  del: (path) => request('DELETE', path),
};

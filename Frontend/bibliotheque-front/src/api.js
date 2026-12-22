import keycloak from './keycloak';

const GATEWAY_URL = 'http://localhost:8080';

export async function apiFetch(path, options = {}) {
  await keycloak.updateToken(30);   // renouvelle le token s'il expire dans moins de 30 s

  const response = await fetch(GATEWAY_URL + path, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${keycloak.token}`,
      ...options.headers,
    },
  });

  if (!response.ok) {
    throw new Error(`${response.status} : ${await response.text()}`);
  }
  return response.status === 204 ? null : response.json();
}

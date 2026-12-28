import Keycloak from 'keycloak-js';

const keycloak = new Keycloak({
  url: 'http://localhost:8099',
  realm: 'BibliothequeRealm',
  clientId: 'frontend',
});

export default keycloak;

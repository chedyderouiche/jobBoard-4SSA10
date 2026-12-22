import { createRoot } from 'react-dom/client';
import keycloak from './keycloak';
import App from './App.jsx';

keycloak
  .init({ onLoad: 'login-required', pkceMethod: 'S256' })
  .then(() => {
    createRoot(document.getElementById('root')).render(<App />);
  })
  .catch(() => {
    document.getElementById('root').innerText = 'Erreur de connexion a Keycloak';
  });

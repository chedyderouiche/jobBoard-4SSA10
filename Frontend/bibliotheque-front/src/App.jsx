import { useEffect, useState } from 'react';
import keycloak from './keycloak';
import { apiFetch } from './api';
import LivresPage from './pages/LivresPage';
import EmpruntsPage from './pages/EmpruntsPage';
import NotificationsPage from './pages/NotificationsPage';
import UtilisateursPage from './pages/UtilisateursPage';

// Chaque membre ajoute sa page ici : { id, label, composant }
const PAGES = [
    { id: 'livres', label: 'Livres', composant: LivresPage },
    { id: 'emprunts', label: 'Mes emprunts', composant: EmpruntsPage },
    { id: 'notifications', label: 'Mes notifications', composant: NotificationsPage },
    { id: 'utilisateurs', label: 'Utilisateurs', composant: UtilisateursPage },
];

export default function App() {
  const [page, setPage] = useState('livres');
  const [user, setUser] = useState(null);
  const [error, setError] = useState(null);

  // Utilisateur connecte : email du token Keycloak -> utilisateur de la bibliotheque
  useEffect(() => {
    const email = keycloak.tokenParsed?.email;
    apiFetch('/api/users')
      .then((users) => {
        const u = users.find((x) => x.email === email);
        if (u) setUser(u);
        else setError(`Aucun utilisateur de la bibliotheque avec l'email ${email}`);
      })
      .catch((e) => setError(e.message));
  }, []);

  const Courante = PAGES.find((p) => p.id === page).composant;

  return (
    <div style={{ padding: 20, fontFamily: 'sans-serif' }}>
      <header style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h1>Bibliotheque</h1>
        <div>
          {user ? `${user.firstName} ${user.lastName}` : keycloak.tokenParsed?.preferred_username}{' '}
          <button onClick={() => keycloak.logout({ redirectUri: 'http://localhost:5173' })}>Deconnexion</button>
        </div>
      </header>

      <nav style={{ marginBottom: 20 }}>
        {PAGES.map((p) => (
          <button key={p.id} onClick={() => setPage(p.id)}
                  style={{ marginRight: 8, fontWeight: page === p.id ? 'bold' : 'normal' }}>
            {p.label}
          </button>
        ))}
      </nav>

      {error && <p style={{ color: 'red' }}>{error}</p>}
      {user ? <Courante user={user} /> : !error && <p>Chargement...</p>}
    </div>
  );
}

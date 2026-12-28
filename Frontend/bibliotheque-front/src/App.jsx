import { useEffect, useState } from 'react';
import keycloak from './keycloak';
import { apiFetch } from './api';
import LivresPage from './pages/LivresPage';
import EmpruntsPage from './pages/EmpruntsPage';
import ReservationsPage from './pages/ReservationsPage';
import NotificationsPage from './pages/NotificationsPage';
import ProfilPage from './pages/ProfilPage';
import UtilisateursPage from './pages/UtilisateursPage';
import AmendesPage from './pages/AmendesPage';
// Chaque membre ajoute sa page ici : { id, label, composant }
const PAGES = [
    { id: 'livres', label: 'Livres', composant: LivresPage },
    { id: 'emprunts', label: 'Mes emprunts', composant: EmpruntsPage },
    { id: 'reservations', label: 'Mes reservations', composant: ReservationsPage },
    { id: 'notifications', label: 'Mes notifications', composant: NotificationsPage },
    { id: 'profil', label: 'Mon profil', composant: ProfilPage },
    { id: 'utilisateurs', label: 'Utilisateurs', composant: UtilisateursPage, adminSeulement: true },
    { id: 'amendes', label: 'Mes amendes', composant: AmendesPage },
];

// Keycloak -> users_db : retrouve le profil par email, le cree a la premiere connexion
async function chargerProfil() {
    const token = keycloak.tokenParsed || {};
    const email = token.email;
    if (!email) throw new Error("Le compte Keycloak n'a pas d'email");

    const users = await apiFetch('/api/users');
    const existant = users.find((x) => x.email.toLowerCase() === email.toLowerCase());
    if (existant) return existant;

    return apiFetch('/api/users', {
        method: 'POST',
        body: JSON.stringify({
            firstName: token.given_name || token.preferred_username,
            lastName: token.family_name || '-',
            email,
            password: crypto.randomUUID(), // jamais utilise : la connexion passe par Keycloak
            role: 'ETUDIANT',
        }),
    });
}

export default function App() {
    const [page, setPage] = useState('livres');
    const [user, setUser] = useState(null);
    const [error, setError] = useState(null);

    useEffect(() => {
        chargerProfil().then(setUser).catch((e) => setError(e.message));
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
                {PAGES.filter((p) => !p.adminSeulement || user?.role === 'ADMIN').map((p) => (
                    <button key={p.id} onClick={() => setPage(p.id)}
                            style={{ marginRight: 8, fontWeight: page === p.id ? 'bold' : 'normal' }}>
                        {p.label}
                    </button>
                ))}
            </nav>

            {error && <p style={{ color: 'red' }}>{error}</p>}
            {user ? <Courante user={user} onUserChange={setUser} /> : !error && <p>Chargement...</p>}
        </div>
    );
}

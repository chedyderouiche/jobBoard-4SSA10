import { useEffect, useState } from 'react';
import { apiFetch } from '../api';

const VIDE = { firstName: '', lastName: '', email: '', password: '', role: 'ETUDIANT' };
const ROLES = ['ETUDIANT', 'BIBLIOTHECAIRE', 'ADMIN'];

export default function UtilisateursPage() {
    const [users, setUsers] = useState([]);
    const [form, setForm] = useState(VIDE);
    const [recherche, setRecherche] = useState('');
    const [error, setError] = useState(null);

    const charger = async () => setUsers(await apiFetch('/api/users'));

    useEffect(() => {
        charger().catch((e) => setError(e.message));
    }, []);

    // execute une action puis recharge la liste
    const executer = async (action) => {
        setError(null);
        try {
            await action();
            await charger();
            return true;
        } catch (e) {
            setError(e.message);
            return false;
        }
    };

    const enregistrer = async (e) => {
        e.preventDefault();
        const body = { ...form };
        if (form.id && !body.password) delete body.password; // PUT : mot de passe vide = inchangé
        const ok = await executer(() =>
            apiFetch(form.id ? `/api/users/${form.id}` : '/api/users', {
                method: form.id ? 'PUT' : 'POST',
                body: JSON.stringify(body),
            })
        );
        if (ok) setForm(VIDE);
    };

    const editer = (u) =>
        setForm({ id: u.id, firstName: u.firstName, lastName: u.lastName, email: u.email, password: '', role: u.role });

    const supprimer = (id) => {
        if (window.confirm('Supprimer cet utilisateur ?')) {
            executer(() => apiFetch(`/api/users/${id}`, { method: 'DELETE' }));
        }
    };

    const q = recherche.toLowerCase();
    const visibles = users.filter((u) =>
        [u.firstName, u.lastName, u.email, u.role].some((v) => (v ?? '').toLowerCase().includes(q))
    );

    return (
        <div>
            <h2>Utilisateurs</h2>
            {error && <p style={{ color: 'red' }}>{error}</p>}

            <input placeholder="Rechercher..." value={recherche}
                   onChange={(e) => setRecherche(e.target.value)} style={{ marginBottom: 12 }} />

            <table border="1" cellPadding="6" style={{ width: '100%', marginBottom: 20 }}>
                <thead>
                <tr><th>ID</th><th>Nom</th><th>Email</th><th>Rôle</th><th>Créé le</th><th></th></tr>
                </thead>
                <tbody>
                {visibles.map((u) => (
                    <tr key={u.id}>
                        <td>{u.id}</td>
                        <td>{u.firstName} {u.lastName}</td>
                        <td>{u.email}</td>
                        <td>{u.role}</td>
                        <td>{u.createdAt?.slice(0, 10)}</td>
                        <td>
                            <button onClick={() => editer(u)}>Modifier</button>{' '}
                            <button onClick={() => supprimer(u.id)}>Supprimer</button>
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>

            <h3>{form.id ? `Modifier #${form.id}` : 'Nouvel utilisateur'}</h3>
            <form onSubmit={enregistrer} style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
                <input placeholder="Prénom" value={form.firstName} required
                       onChange={(e) => setForm({ ...form, firstName: e.target.value })} />
                <input placeholder="Nom" value={form.lastName} required
                       onChange={(e) => setForm({ ...form, lastName: e.target.value })} />
                <input type="email" placeholder="Email" value={form.email} required
                       onChange={(e) => setForm({ ...form, email: e.target.value })} />
                <input type="password" placeholder={form.id ? 'Mot de passe (vide = inchangé)' : 'Mot de passe (min 6)'}
                       value={form.password} required={!form.id} minLength={6}
                       onChange={(e) => setForm({ ...form, password: e.target.value })} />
                <select value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value })}>
                    {ROLES.map((r) => <option key={r}>{r}</option>)}
                </select>
                <button type="submit">{form.id ? 'Enregistrer' : 'Créer'}</button>
                {form.id && <button type="button" onClick={() => setForm(VIDE)}>Annuler</button>}
            </form>
        </div>
    );
}
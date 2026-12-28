import { Fragment, useEffect, useState } from 'react';
import { apiFetch } from '../api';

const STATUTS = { UNPAID: 'Non payée', PAID: 'Payée', CANCELLED: 'Annulée' };
const METHODES = { CASH: 'Espèces', CREDIT_CARD: 'Carte', ONLINE_PAYMENT: 'En ligne' };

export default function AmendesPage({ user }) {
    const admin = user.role === 'ADMIN';

    const [amendes, setAmendes] = useState([]);       // amendes de l'utilisateur connecte
    const [toutes, setToutes] = useState([]);         // toutes les amendes (admin)
    const [users, setUsers] = useState([]);           // pour le formulaire admin
    const [methode, setMethode] = useState('CASH');
    const [ouverte, setOuverte] = useState(null);     // id de l'amende dont on affiche les paiements
    const [form, setForm] = useState({ userId: '', bondId: '', amount: '', reason: '' });
    const [jours, setJours] = useState({});           // jours de retard saisis par amende
    const [message, setMessage] = useState(null);
    const [error, setError] = useState(null);

    const charger = async () => {
        setAmendes(await apiFetch(`/api/fines/user/${user.id}`));
        if (admin) {
            setToutes(await apiFetch('/api/fines'));
            setUsers(await apiFetch('/api/users'));
        }
    };

    useEffect(() => {
        charger().catch((e) => setError(e.message));
    }, [user.id]);

    // execute une action puis recharge les listes
    const executer = async (action, succes) => {
        setError(null);
        setMessage(null);
        try {
            await action();
            setMessage(succes);
            await charger();
        } catch (e) {
            setError(e.message);
        }
    };

    const payer = (id) => executer(() => apiFetch(`/api/fines/${id}/pay`, {
        method: 'PUT',
        body: JSON.stringify({ paymentMethod: methode }),
    }), 'Amende payée');

    const annuler = (id) => executer(() => apiFetch(`/api/fines/${id}/cancel`, { method: 'PUT' }),
        'Amende annulée');

    const penalite = (id) => {
        const n = Number(jours[id]);
        if (!n || n < 1) { setError('Saisir un nombre de jours de retard'); return; }
        executer(() => apiFetch(`/api/fines/${id}/late-fee/${n}`, { method: 'PUT' }),
            `Pénalité de ${n} jour(s) appliquée`);
    };

    const creer = (e) => {
        e.preventDefault();
        executer(async () => {
            await apiFetch('/api/fines', {
                method: 'POST',
                body: JSON.stringify({
                    userId: Number(form.userId),
                    bondId: form.bondId ? Number(form.bondId) : null,
                    amount: Number(form.amount),
                    reason: form.reason,
                }),
            });
            setForm({ userId: '', bondId: '', amount: '', reason: '' });
        }, 'Amende créée');
    };

    const nom = (id) => {
        const u = users.find((x) => x.id === id);
        return u ? `${u.firstName} ${u.lastName}` : `#${id}`;
    };

    const totalDu = amendes
        .filter((a) => a.status === 'UNPAID')
        .reduce((s, a) => s + (a.amount || 0), 0);

    // detail des paiements d'une amende (relation Fine 1-N Payment)
    const paiements = (a) => (
        <tr>
            <td colSpan={7}>
                {!a.payments || a.payments.length === 0 ? <i>Aucun paiement</i> : (
                    <ul style={{ margin: 0 }}>
                        {a.payments.map((p) => (
                            <li key={p.id}>
                                Paiement #{p.id} : {p.amountPaid} DT, {METHODES[p.paymentMethod] || p.paymentMethod},
                                le {p.paymentDate?.slice(0, 16).replace('T', ' ')}
                            </li>
                        ))}
                    </ul>
                )}
            </td>
        </tr>
    );

    const ligne = (a, actions) => (
        <Fragment key={`${actions}-${a.id}`}>
            <tr>
                <td>{a.id}</td>
                {admin && actions === 'admin' && <td>{nom(a.userId)}</td>}
                <td>{a.amount} DT</td>
                <td>{a.reason}</td>
                <td>{STATUTS[a.status] || a.status}</td>
                <td>{a.createdAt?.slice(0, 10)}</td>
                <td>
                    {actions === 'user' && a.status === 'UNPAID' && <button onClick={() => payer(a.id)}>Payer</button>}
                    {actions === 'admin' && a.status === 'UNPAID' && (
                        <>
                            <input type="number" min="1" placeholder="jours" style={{ width: 70 }}
                                   value={jours[a.id] || ''}
                                   onChange={(e) => setJours({ ...jours, [a.id]: e.target.value })} />{' '}
                            <button onClick={() => penalite(a.id)}>Pénalité</button>{' '}
                            <button onClick={() => annuler(a.id)}>Annuler</button>{' '}
                        </>
                    )}
                    <button onClick={() => setOuverte(ouverte === `${actions}-${a.id}` ? null : `${actions}-${a.id}`)}>
                        Paiements
                    </button>
                </td>
            </tr>
            {ouverte === `${actions}-${a.id}` && paiements(a)}
        </Fragment>
    );

    return (
        <div>
            <h2>Mes amendes</h2>
            {message && <p><b>{message}</b></p>}
            {error && <p style={{ color: 'red' }}>{error}</p>}

            <p>
                Total à payer : <b>{totalDu.toFixed(2)} DT</b>
                {' — '}Mode de paiement :{' '}
                <select value={methode} onChange={(e) => setMethode(e.target.value)}>
                    {Object.entries(METHODES).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
                </select>
            </p>

            {amendes.length === 0 ? <p>Aucune amende</p> : (
                <table>
                    <thead>
                    <tr><th>Id</th><th>Montant</th><th>Raison</th><th>Statut</th><th>Date</th><th></th></tr>
                    </thead>
                    <tbody>{amendes.map((a) => ligne(a, 'user'))}</tbody>
                </table>
            )}

            {admin && (
                <>
                    <h2>Gestion des amendes (admin)</h2>
                    <form onSubmit={creer}>
                        <select value={form.userId} required
                                onChange={(e) => setForm({ ...form, userId: e.target.value })}>
                            <option value="">-- Utilisateur --</option>
                            {users.map((u) => <option key={u.id} value={u.id}>{u.firstName} {u.lastName}</option>)}
                        </select>{' '}
                        <input type="number" placeholder="Id emprunt" style={{ width: 100 }} value={form.bondId}
                               onChange={(e) => setForm({ ...form, bondId: e.target.value })} />{' '}
                        <input type="number" step="0.5" min="0.5" placeholder="Montant (DT)" style={{ width: 110 }}
                               required value={form.amount}
                               onChange={(e) => setForm({ ...form, amount: e.target.value })} />{' '}
                        <input placeholder="Raison" required value={form.reason}
                               onChange={(e) => setForm({ ...form, reason: e.target.value })} />{' '}
                        <button type="submit">Créer l'amende</button>
                    </form>

                    {toutes.length === 0 ? <p>Aucune amende</p> : (
                        <table style={{ marginTop: 12 }}>
                            <thead>
                            <tr><th>Id</th><th>Utilisateur</th><th>Montant</th><th>Raison</th><th>Statut</th><th>Date</th><th></th></tr>
                            </thead>
                            <tbody>{toutes.map((a) => ligne(a, 'admin'))}</tbody>
                        </table>
                    )}
                </>
            )}
        </div>
    );
}
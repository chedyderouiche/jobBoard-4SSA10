import { useEffect, useState } from 'react';
import { apiFetch } from '../api';

const STATUTS = { UNPAID: 'Non payée', PAID: 'Payée', CANCELLED: 'Annulée' };

export default function AmendesPage({ user }) {
    const [amendes, setAmendes] = useState([]);
    const [methode, setMethode] = useState('CASH');
    const [message, setMessage] = useState(null);
    const [error, setError] = useState(null);

    const charger = async () => {
        const data = await apiFetch(`/api/fines/user/${user.id}`);
        setAmendes(data);
    };

    useEffect(() => {
        charger().catch((e) => setError(e.message));
    }, [user.id]);

    const payer = async (id) => {
        setError(null);
        setMessage(null);
        try {
            await apiFetch(`/api/fines/${id}/pay`, {
                method: 'PUT',
                body: JSON.stringify({ paymentMethod: methode }),
            });
            setMessage('Amende payée');
            await charger();
        } catch (e) {
            setError(e.message);
        }
    };

    return (
        <div>
            <h2>Mes amendes</h2>
            <p>
                Mode de paiement :{' '}
                <select value={methode} onChange={(e) => setMethode(e.target.value)}>
                    <option value="CASH">Espèces</option>
                    <option value="CREDIT_CARD">Carte</option>
                    <option value="ONLINE_PAYMENT">En ligne</option>
                </select>
            </p>
            {message && <p><b>{message}</b></p>}
            {error && <p style={{ color: 'red' }}>{error}</p>}
            {amendes.length === 0 ? <p>Aucune amende</p> : (
                <table>
                    <thead>
                    <tr><th>Id</th><th>Montant</th><th>Raison</th><th>Statut</th><th>Date</th><th></th></tr>
                    </thead>
                    <tbody>
                    {amendes.map((a) => (
                        <tr key={a.id}>
                            <td>{a.id}</td>
                            <td>{a.amount} DT</td>
                            <td>{a.reason}</td>
                            <td>{STATUTS[a.status] || a.status}</td>
                            <td>{a.createdAt?.slice(0, 10)}</td>
                            <td>{a.status === 'UNPAID' && <button onClick={() => payer(a.id)}>Payer</button>}</td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            )}
        </div>
    );
}
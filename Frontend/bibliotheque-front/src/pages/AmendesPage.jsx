import { useEffect, useState, useCallback } from 'react';
import { apiFetch } from '../api';

const STATUTS = { UNPAID: 'Non payée', PAID: 'Payée', CANCELLED: 'Annulée' };
const METHODES = {
    CASH: 'Espèces',
    CREDIT_CARD: 'Carte bancaire',
    ONLINE_PAYMENT: 'Paiement en ligne',
};

const initialFineForm = { userId: '', bondId: '', amount: '', reason: '' };
const initialPayForm = { amountPaid: '', paymentMethod: 'CASH', transactionReference: '' };

export default function AmendesPage({ user }) {
    // creer, annuler, penalite, voir toutes les amendes et gerer les paiements : ADMIN seulement
    const admin = user?.role === 'ADMIN' || user?.role === 'BIBLIOTHECAIRE';
    const [tab, setTab] = useState('fines'); // 'fines' | 'payments'
    const [amendes, setAmendes] = useState([]);
    const [allAmendes, setAllAmendes] = useState(admin);   // l'admin voit toutes les amendes par defaut
    const [statusFilter, setStatusFilter] = useState('ALL');
    const [payments, setPayments] = useState([]);
    const [methodFilter, setMethodFilter] = useState('');

    const [message, setMessage] = useState(null);
    const [error, setError] = useState(null);
    const [loading, setLoading] = useState(false);

    // Formulaires
    const [newFine, setNewFine] = useState(initialFineForm);
    const [payingFineId, setPayingFineId] = useState(null);
    const [payForm, setPayForm] = useState(initialPayForm);
    const [lateDays, setLateDays] = useState({});
    const [editingPayment, setEditingPayment] = useState(null);
    const [editPaymentForm, setEditPaymentForm] = useState(initialPayForm);
    const [selectedFine, setSelectedFine] = useState(null);
    const [finePayments, setFinePayments] = useState([]);
    const [etudiants, setEtudiants] = useState([]); // liste des etudiants (admin)
    const [mesPaiements, setMesPaiements] = useState([]); // paiements de l'etudiant connecte

    const flash = (msg) => {
        setError(null);
        setMessage(msg);
        setTimeout(() => setMessage(null), 4000);
    };

    const handleErr = (e) => {
        setMessage(null);
        setError(e?.message || 'Erreur inconnue');
    };

    // --- CHARGEMENT DES AMENDES ---
    const chargerAmendes = useCallback(async () => {
        setLoading(true);
        try {
            const url = allAmendes ? '/api/fines' : `/api/fines/user/${user.id}`;
            const data = await apiFetch(url);
            setAmendes(Array.isArray(data) ? data : []);
        } catch (e) {
            handleErr(e);
        } finally {
            setLoading(false);
        }
    }, [allAmendes, user?.id]);

    useEffect(() => {
        if (tab === 'fines') chargerAmendes();
    }, [tab, chargerAmendes]);

    // --- CHARGEMENT DES ETUDIANTS (admin, pour affecter une amende) ---
    useEffect(() => {
        if (!admin) return;
        apiFetch('/api/users')
            .then((data) => setEtudiants((Array.isArray(data) ? data : []).filter((u) => u.role === 'ETUDIANT')))
            .catch(handleErr);
    }, [admin]);

    const nomEtudiant = (id) => {
        const u = etudiants.find((x) => x.id === id);
        return u ? `${u.firstName} ${u.lastName}` : `#${id}`;
    };

    // --- PAIEMENTS DE L'ETUDIANT (relation Fine 1-N Payment : GET /api/payments/fine/{id}) ---
    useEffect(() => {
        if (admin) return;
        Promise.all(amendes.map((a) =>
            apiFetch(`/api/payments/fine/${a.id}`)
                .then((ps) => (Array.isArray(ps) ? ps : []).map((p) => ({ ...p, fineId: a.id, reason: a.reason })))))
            .then((listes) => setMesPaiements(listes.flat()))
            .catch(handleErr);
    }, [amendes, admin]);

    // --- CHARGEMENT DES PAIEMENTS ---
    const chargerPaiements = useCallback(async () => {
        setLoading(true);
        try {
            const url = methodFilter
                ? `/api/payments/method/${methodFilter}`
                : '/api/payments';
            const data = await apiFetch(url);
            setPayments(Array.isArray(data) ? data : []);
        } catch (e) {
            handleErr(e);
        } finally {
            setLoading(false);
        }
    }, [methodFilter]);

    useEffect(() => {
        if (tab === 'payments') chargerPaiements();
    }, [tab, chargerPaiements]);

    // --- CREER UNE AMENDE ---
    const creerAmende = async (e) => {
        e.preventDefault();
        setError(null);
        setMessage(null);
        try {
            const body = {
                userId: Number(newFine.userId),
                bondId: newFine.bondId ? Number(newFine.bondId) : null,
                amount: Number(newFine.amount),
                reason: newFine.reason,
            };
            await apiFetch('/api/fines', {
                method: 'POST',
                body: JSON.stringify(body),
            });
            flash('Amende créée avec succès');
            setNewFine(initialFineForm);
            await chargerAmendes();
        } catch (e) {
            handleErr(e);
        }
    };

    // --- PAYER UNE AMENDE ---
    const ouvrirPaiement = (fine) => {
        setPayingFineId(fine.id);
        setPayForm({
            amountPaid: fine.amount,
            paymentMethod: 'CASH',
            transactionReference: '',
        });
    };

    const payerAmende = async (e) => {
        e.preventDefault();
        setError(null);
        setMessage(null);
        try {
            const body = {
                amountPaid: payForm.amountPaid ? Number(payForm.amountPaid) : null,
                paymentMethod: payForm.paymentMethod,
                transactionReference: payForm.transactionReference || null,
            };
            await apiFetch(`/api/fines/${payingFineId}/pay`, {
                method: 'PUT',
                body: JSON.stringify(body),
            });
            flash('Amende payée avec succès');
            setPayingFineId(null);
            setPayForm(initialPayForm);
            await chargerAmendes();
            if (tab === 'payments') await chargerPaiements();
        } catch (e) {
            handleErr(e);
        }
    };

// --- ANNULER UNE AMENDE ---
    const annulerAmende = async (id) => {
        if (!window.confirm(`Annuler l'amende #${id} ?`)) return;
        try {
            await apiFetch(`/api/fines/${id}/cancel`, { method: 'PUT' });
            flash(`Amende #${id} annulée`);
            await chargerAmendes();
        } catch (e) {
            handleErr(e);
        }
    };

// --- SUPPRIMER UNE AMENDE (et ses paiements) ---
    const supprimerAmende = async (id) => {
        if (!window.confirm(`Supprimer définitivement l'amende #${id} et ses paiements ?`)) return;
        try {
            await apiFetch(`/api/fines/${id}`, { method: 'DELETE' });
            flash(`Amende #${id} supprimée`);
            if (selectedFine?.id === id) setSelectedFine(null);
            if (payingFineId === id) setPayingFineId(null);
            await chargerAmendes();
        } catch (e) {
            handleErr(e);
        }
    };

// --- APPLIQUER PENALITE DE RETARD ---
    const appliquerRetard = async (id) => {
        const days = Number(lateDays[id]);
        if (!days || days <= 0) {
            setError('Entrez un nombre de jours > 0');
            return;
        }
        try {
            await apiFetch(`/api/fines/${id}/late-fee/${days}`, { method: 'PUT' });
            flash(`Pénalité de ${days} jour(s) appliquée à l'amende #${id}`);
            setLateDays((prev) => ({ ...prev, [id]: '' }));
            await chargerAmendes();
        } catch (e) {
            handleErr(e);
        }
    };

// --- DETAILS AMENDE + PAIEMENTS ---
    const voirDetails = async (id) => {
        try {
            const [fine, pays] = await Promise.all([
                apiFetch(`/api/fines/${id}`),
                apiFetch(`/api/payments/fine/${id}`),
            ]);
            setSelectedFine(fine);
            setFinePayments(Array.isArray(pays) ? pays : []);
        } catch (e) {
            handleErr(e);
        }
    };

// --- MODIFIER UN PAIEMENT ---
    const commencerEditionPaiement = (p) => {
        setEditingPayment(p.id);
        setEditPaymentForm({
            amountPaid: p.amountPaid ?? '',
            paymentMethod: p.paymentMethod ?? 'CASH',
            transactionReference: p.transactionReference ?? '',
        });
    };

    const sauvegarderPaiement = async (id) => {
        try {
            const body = {
                amountPaid: editPaymentForm.amountPaid ? Number(editPaymentForm.amountPaid) : null,
                paymentMethod: editPaymentForm.paymentMethod,
                transactionReference: editPaymentForm.transactionReference || null,
            };
            await apiFetch(`/api/payments/${id}`, {
                method: 'PUT',
                body: JSON.stringify(body),
            });
            flash(`Paiement #${id} mis à jour`);
            setEditingPayment(null);
            await chargerPaiements();
        } catch (e) {
            handleErr(e);
        }
    };

// --- SUPPRIMER UN PAIEMENT ---
    const supprimerPaiement = async (id) => {
        if (!window.confirm(`Supprimer le paiement #${id} ? (L'amende repassera en Non payée)`)) return;
        try {
            await apiFetch(`/api/payments/${id}`, { method: 'DELETE' });
            flash(`Paiement #${id} supprimé`);
            await chargerPaiements();
            if (tab === 'fines') await chargerAmendes();
        } catch (e) {
            handleErr(e);
        }
    };

    const totalAPayer = amendes
        .filter((a) => a.status === 'UNPAID')
        .reduce((s, a) => s + (a.amount || 0), 0);

    const amendesFiltrees =
        statusFilter === 'ALL'
            ? amendes
            : amendes.filter((a) => a.status === statusFilter);

    return (
        <div style={{ padding: '1rem', maxWidth: '1100px', margin: '0 auto' }}>
            <h2>{admin ? 'Gestion des Amendes & Paiements' : 'Mes amendes'}</h2>

            {/* Navigation onglets (admin) */}
            {admin && <div style={{ marginBottom: '1rem', display: 'flex', gap: '0.5rem' }}>
                <button
                    onClick={() => setTab('fines')}
                    style={{
                        fontWeight: tab === 'fines' ? 'bold' : 'normal',
                        padding: '0.5rem 1rem',
                        cursor: 'pointer',
                    }}
                >
                    Amendes
                </button>
                <button
                    onClick={() => setTab('payments')}
                    style={{
                        fontWeight: tab === 'payments' ? 'bold' : 'normal',
                        padding: '0.5rem 1rem',
                        cursor: 'pointer',
                    }}
                >
                    Paiements
                </button>
            </div>}

            {message && (
                <p style={{ color: 'green', fontWeight: 'bold', background: '#e8f5e9', padding: '0.5rem' }}>
                    {message}
                </p>
            )}
            {error && (
                <p style={{ color: 'red', fontWeight: 'bold', background: '#ffebee', padding: '0.5rem' }}>
                    {error}
                </p>
            )}

            {/* ================= ONGLET AMENDES ================= */}
            {tab === 'fines' && (
                <>
                    {/* Formulaire création amende (admin) */}
                    {admin && <form
                        onSubmit={creerAmende}
                        style={{
                            border: '1px solid #ccc',
                            padding: '1rem',
                            marginBottom: '1.5rem',
                            borderRadius: '6px',
                            display: 'flex',
                            flexWrap: 'wrap',
                            gap: '0.75rem',
                            alignItems: 'flex-end',
                        }}
                    >
                        <h3 style={{ width: '100%', margin: 0 }}>Affecter une amende à un étudiant</h3>
                        <label>
                            Étudiant :
                            <select
                                required
                                value={newFine.userId}
                                onChange={(e) => setNewFine({ ...newFine, userId: e.target.value })}
                                style={{ marginLeft: '0.3rem' }}
                            >
                                <option value="">-- Choisir --</option>
                                {etudiants.map((u) => (
                                    <option key={u.id} value={u.id}>{u.firstName} {u.lastName} ({u.email})</option>
                                ))}
                            </select>
                        </label>
                        <label>
                            Bond ID (emprunt) :
                            <input
                                type="number"
                                value={newFine.bondId}
                                onChange={(e) => setNewFine({ ...newFine, bondId: e.target.value })}
                                style={{ width: '90px', marginLeft: '0.3rem' }}
                            />
                        </label>
                        <label>
                            Montant (DT) :
                            <input
                                type="number"
                                step="0.01"
                                required
                                value={newFine.amount}
                                onChange={(e) => setNewFine({ ...newFine, amount: e.target.value })}
                                style={{ width: '100px', marginLeft: '0.3rem' }}
                            />
                        </label>
                        <label>
                            Raison :
                            <input
                                type="text"
                                required
                                value={newFine.reason}
                                onChange={(e) => setNewFine({ ...newFine, reason: e.target.value })}
                                style={{ width: '200px', marginLeft: '0.3rem' }}
                            />
                        </label>
                        <button type="submit">Affecter l'amende</button>
                    </form>}

                    {/* Filtres */}
                    <div style={{ marginBottom: '1rem', display: 'flex', gap: '1rem', alignItems: 'center' }}>
                        {admin && <label>
                            <input
                                type="checkbox"
                                checked={allAmendes}
                                onChange={(e) => setAllAmendes(e.target.checked)}
                            />{' '}
                            Voir toutes les amendes (tous utilisateurs)
                        </label>}

                        <label>
                            Statut :{' '}
                            <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
                                <option value="ALL">Tous</option>
                                <option value="UNPAID">Non payée</option>
                                <option value="PAID">Payée</option>
                                <option value="CANCELLED">Annulée</option>
                            </select>
                        </label>

                        <button onClick={chargerAmendes}>Rafraîchir</button>
                    </div>

                    {loading ? (
                        <p>Chargement...</p>
                    ) : amendesFiltrees.length === 0 ? (
                        <p>Aucune amende trouvée.</p>
                    ) : (
                        <table border="1" cellPadding="6" style={{ width: '100%', borderCollapse: 'collapse' }}>
                            <thead>
                            <tr>
                                <th>ID</th>
                                <th>User</th>
                                <th>Bond</th>
                                <th>Montant</th>
                                <th>Raison</th>
                                <th>Statut</th>
                                <th>Date</th>
                                <th>Actions</th>
                            </tr>
                            </thead>
                            <tbody>
                            {amendesFiltrees.map((a) => (
                                <tr key={a.id}>
                                    <td>{a.id}</td>
                                    <td>{admin ? nomEtudiant(a.userId) : a.userId}</td>
                                    <td>{a.bondId || '-'}</td>
                                    <td>{a.amount} DT</td>
                                    <td>{a.reason}</td>
                                    <td><b>{STATUTS[a.status] || a.status}</b></td>
                                    <td>{a.createdAt ? new Date(a.createdAt).toLocaleString() : '-'}</td>
                                    <td>
                                        <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.3rem' }}>
                                            {a.status === 'UNPAID' && (
                                                <>
                                                    <button onClick={() => ouvrirPaiement(a)}>Payer</button>
                                                    {admin && <>
                                                        <button onClick={() => annulerAmende(a.id)}>Annuler</button>
                                                        <input
                                                            type="number"
                                                            min="1"
                                                            placeholder="Jours"
                                                            value={lateDays[a.id] || ''}
                                                            onChange={(e) =>
                                                                setLateDays({ ...lateDays, [a.id]: e.target.value })
                                                            }
                                                            style={{ width: '55px' }}
                                                        />
                                                        <button onClick={() => appliquerRetard(a.id)}>+ Retard</button>
                                                    </>}
                                                </>
                                            )}
                                            <button onClick={() => voirDetails(a.id)}>Détails</button>
                                            {admin && <button onClick={() => supprimerAmende(a.id)}>Supprimer</button>}
                                        </div>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    )}

                    {/* Section paiement de l'etudiant */}
                    {!admin && (
                        <div style={{ marginTop: '1.5rem' }}>
                            <h3>Mes paiements</h3>
                            <p>Total restant à payer : <b>{totalAPayer.toFixed(2)} DT</b></p>
                            {mesPaiements.length === 0 ? (
                                <p>Aucun paiement</p>
                            ) : (
                                <table border="1" cellPadding="6" style={{ width: '100%', borderCollapse: 'collapse' }}>
                                    <thead>
                                    <tr>
                                        <th>Paiement</th>
                                        <th>Amende</th>
                                        <th>Montant payé</th>
                                        <th>Méthode</th>
                                        <th>Réf. transaction</th>
                                        <th>Date</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    {mesPaiements.map((p) => (
                                        <tr key={p.id}>
                                            <td>#{p.id}</td>
                                            <td>#{p.fineId} — {p.reason}</td>
                                            <td>{p.amountPaid} DT</td>
                                            <td>{METHODES[p.paymentMethod] || p.paymentMethod}</td>
                                            <td>{p.transactionReference || '-'}</td>
                                            <td>{p.paymentDate ? new Date(p.paymentDate).toLocaleString() : '-'}</td>
                                        </tr>
                                    ))}
                                    </tbody>
                                </table>
                            )}
                        </div>
                    )}

                    {/* Formulaire de paiement inline */}
                    {payingFineId && (
                        <div
                            style={{
                                marginTop: '1.5rem',
                                border: '2px solid #1976d2',
                                padding: '1rem',
                                borderRadius: '6px',
                                background: '#f5f9ff',
                            }}
                        >
                            <h3>Payer l'amende #{payingFineId}</h3>
                            <form onSubmit={payerAmende} style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap' }}>
                                <label>
                                    Montant payé :
                                    <input
                                        type="number"
                                        step="0.01"
                                        required
                                        value={payForm.amountPaid}
                                        onChange={(e) => setPayForm({ ...payForm, amountPaid: e.target.value })}
                                        style={{ width: '100px', marginLeft: '0.3rem' }}
                                    />
                                </label>
                                <label>
                                    Méthode :
                                    <select
                                        value={payForm.paymentMethod}
                                        onChange={(e) => setPayForm({ ...payForm, paymentMethod: e.target.value })}
                                        style={{ marginLeft: '0.3rem' }}
                                    >
                                        {Object.entries(METHODES).map(([k, v]) => (
                                            <option key={k} value={k}>{v}</option>
                                        ))}
                                    </select>
                                </label>
                                <label>
                                    Réf. transaction :
                                    <input
                                        type="text"
                                        placeholder="ex: TXN-1001"
                                        value={payForm.transactionReference}
                                        onChange={(e) =>
                                            setPayForm({ ...payForm, transactionReference: e.target.value })
                                        }
                                        style={{ marginLeft: '0.3rem' }}
                                    />
                                </label>
                                <button type="submit">Confirmer le paiement</button>
                                <button type="button" onClick={() => setPayingFineId(null)}>Annuler</button>
                            </form>
                        </div>
                    )}

                    {/* Détails d'une amende */}
                    {selectedFine && (
                        <div
                            style={{
                                marginTop: '1.5rem',
                                border: '1px solid #888',
                                padding: '1rem',
                                borderRadius: '6px',
                            }}
                        >
                            <h3>Détails de l'amende #{selectedFine.id}</h3>
                            <p>
                                <b>Utilisateur :</b> {admin ? nomEtudiant(selectedFine.userId) : selectedFine.userId} | <b>Montant :</b> {selectedFine.amount} DT |{' '}
                                <b>Statut :</b> {STATUTS[selectedFine.status] || selectedFine.status}
                            </p>
                            <p><b>Raison :</b> {selectedFine.reason}</p>
                            <h4>Paiements associés ({finePayments.length})</h4>
                            {finePayments.length === 0 ? (
                                <p>Aucun paiement</p>
                            ) : (
                                <ul>
                                    {finePayments.map((p) => (
                                        <li key={p.id}>
                                            #{p.id} — {p.amountPaid} DT — {METHODES[p.paymentMethod] || p.paymentMethod} —{' '}
                                            {p.transactionReference || 'Sans réf.'} —{' '}
                                            {p.paymentDate ? new Date(p.paymentDate).toLocaleString() : ''}
                                        </li>
                                    ))}
                                </ul>
                            )}
                            <button onClick={() => setSelectedFine(null)}>Fermer</button>
                        </div>
                    )}
                </>
            )}

            {/* ================= ONGLET PAIEMENTS ================= */}
            {admin && tab === 'payments' && (
                <>
                    <div style={{ marginBottom: '1rem', display: 'flex', gap: '1rem', alignItems: 'center' }}>
                        <label>
                            Filtrer par méthode :{' '}
                            <select value={methodFilter} onChange={(e) => setMethodFilter(e.target.value)}>
                                <option value="">Toutes</option>
                                {Object.entries(METHODES).map(([k, v]) => (
                                    <option key={k} value={k}>{v}</option>
                                ))}
                            </select>
                        </label>
                        <button onClick={chargerPaiements}>Rafraîchir</button>
                    </div>

                    {loading ? (
                        <p>Chargement...</p>
                    ) : payments.length === 0 ? (
                        <p>Aucun paiement trouvé.</p>
                    ) : (
                        <table border="1" cellPadding="6" style={{ width: '100%', borderCollapse: 'collapse' }}>
                            <thead>
                            <tr>
                                <th>ID</th>
                                <th>Amende ID</th>
                                <th>Montant payé</th>
                                <th>Méthode</th>
                                <th>Réf. transaction</th>
                                <th>Date paiement</th>
                                <th>Actions</th>
                            </tr>
                            </thead>
                            <tbody>
                            {payments.map((p) => (
                                <tr key={p.id}>
                                    <td>{p.id}</td>
                                    <td>{p.fineId}</td>
                                    <td>
                                        {editingPayment === p.id ? (
                                            <input
                                                type="number"
                                                step="0.01"
                                                value={editPaymentForm.amountPaid}
                                                onChange={(e) =>
                                                    setEditPaymentForm({ ...editPaymentForm, amountPaid: e.target.value })
                                                }
                                                style={{ width: '80px' }}
                                            />
                                        ) : (
                                            `${p.amountPaid} DT`
                                        )}
                                    </td>
                                    <td>
                                        {editingPayment === p.id ? (
                                            <select
                                                value={editPaymentForm.paymentMethod}
                                                onChange={(e) =>
                                                    setEditPaymentForm({
                                                        ...editPaymentForm,
                                                        paymentMethod: e.target.value,
                                                    })
                                                }
                                            >
                                                {Object.entries(METHODES).map(([k, v]) => (
                                                    <option key={k} value={k}>{v}</option>
                                                ))}
                                            </select>
                                        ) : (
                                            METHODES[p.paymentMethod] || p.paymentMethod
                                        )}
                                    </td>
                                    <td>
                                        {editingPayment === p.id ? (
                                            <input
                                                type="text"
                                                value={editPaymentForm.transactionReference}
                                                onChange={(e) =>
                                                    setEditPaymentForm({
                                                        ...editPaymentForm,
                                                        transactionReference: e.target.value,
                                                    })
                                                }
                                            />
                                        ) : (
                                            p.transactionReference || '-'
                                        )}
                                    </td>
                                    <td>{p.paymentDate ? new Date(p.paymentDate).toLocaleString() : '-'}</td>
                                    <td>
                                        {editingPayment === p.id ? (
                                            <>
                                                <button onClick={() => sauvegarderPaiement(p.id)}>Enregistrer</button>{' '}
                                                <button onClick={() => setEditingPayment(null)}>Annuler</button>
                                            </>
                                        ) : (
                                            <>
                                                <button onClick={() => commencerEditionPaiement(p)}>Modifier</button>{' '}
                                                <button onClick={() => supprimerPaiement(p.id)}>Supprimer</button>
                                            </>
                                        )}
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    )}
                </>
            )}
        </div>
    );
}
import { Fragment, useEffect, useState } from 'react';
import { apiFetch } from '../api';

export default function EmpruntsPage({ user }) {
  // l'admin / le bibliothecaire gere les emprunts de tous les etudiants, il n'emprunte pas pour lui
  const gestionnaire = user?.role === 'ADMIN' || user?.role === 'BIBLIOTHECAIRE';

  const [loans, setLoans] = useState([]);
  const [books, setBooks] = useState([]);
  const [etudiants, setEtudiants] = useState([]);
  const [bookId, setBookId] = useState('');
  const [etudiantId, setEtudiantId] = useState('');
  const [filtre, setFiltre] = useState('ALL');
  const [history, setHistory] = useState({});   // loanId -> liste des prolongations
  const [message, setMessage] = useState(null);

  const load = () => {
    apiFetch(gestionnaire ? '/api/loans' : `/api/loans/user/${user.id}`)
        .then(setLoans).catch((e) => setMessage(e.message));
    apiFetch('/api/books').then(setBooks).catch((e) => setMessage(e.message));
    if (gestionnaire) {
      apiFetch('/api/users')
          .then(setEtudiants)
          .catch((e) => setMessage(e.message));
    }
  };
  useEffect(load, [user.id, gestionnaire]);

  const titre = (id) => books.find((b) => b.id === id)?.title || id;
  const nom = (id) => {
    const u = etudiants.find((x) => x.id === id);
    return u ? `${u.firstName} ${u.lastName}` : `Utilisateur ${id}`;
  };

  const action = (promise, succes) =>
      promise.then(() => { setMessage(succes); load(); }).catch((e) => setMessage(e.message));

  const emprunter = () => {
    if (!bookId) return;
    if (gestionnaire && !etudiantId) { setMessage('Choisir un etudiant'); return; }
    const userId = gestionnaire ? Number(etudiantId) : user.id;
    action(
        apiFetch('/api/loans', { method: 'POST', body: JSON.stringify({ userId, bookId }) }),
        'Emprunt enregistre (une notification a ete envoyee)'
    );
    setBookId('');
  };
  const retourner = (id) => action(apiFetch(`/api/loans/${id}/return`, { method: 'PUT' }), 'Livre retourne');
  const prolonger = (id) => action(apiFetch(`/api/loans/${id}/extend`, { method: 'PUT' }), 'Emprunt prolonge de 7 jours');
  const supprimer = (id) => {
    if (window.confirm(`Supprimer l'emprunt #${id} et ses prolongations ?`)) {
      action(apiFetch(`/api/loans/${id}`, { method: 'DELETE' }), `Emprunt #${id} supprime`);
    }
  };

  const voirHistorique = (id) => {
    if (history[id]) { setHistory({ ...history, [id]: null }); return; }
    apiFetch(`/api/loans/${id}/extensions`)
        .then((list) => setHistory({ ...history, [id]: list }))
        .catch((e) => setMessage(e.message));
  };

  const visibles = filtre === 'ALL' ? loans : loans.filter((l) => l.status === filtre);
  const colonnes = gestionnaire ? 8 : 6;

  return (
      <div>
        <h2>{gestionnaire ? 'Gestion des emprunts' : 'Mes emprunts'}</h2>

        {!gestionnaire && (
            <div style={{ marginBottom: 16 }}>
              <select value={bookId} onChange={(e) => setBookId(e.target.value)}>
                <option value="">-- Choisir un livre disponible --</option>
                {books.filter((b) => b.available).map((b) => (
                    <option key={b.id} value={b.id}>{b.title} ({b.author})</option>
                ))}
              </select>{' '}
              <button onClick={emprunter}>Emprunter</button>
            </div>
        )}

        {gestionnaire && (
            <p>
              Statut :{' '}
              <select value={filtre} onChange={(e) => setFiltre(e.target.value)}>
                <option value="ALL">Tous</option>
                <option value="ACTIVE">En cours</option>
                <option value="RETURNED">Retournes</option>
              </select>
            </p>
        )}

        {message && <p><b>{message}</b></p>}

        {visibles.length === 0 ? <p>Aucun emprunt</p> : (
            <table border="1" cellPadding="6">
              <thead>
              <tr>
                {gestionnaire && <th>Id</th>}
                {gestionnaire && <th>Etudiant</th>}
                <th>Livre</th><th>Date d'emprunt</th><th>Retour prevu</th><th>Retourne le</th><th>Statut</th><th>Actions</th>
              </tr>
              </thead>
              <tbody>
              {visibles.map((l) => (
                  <Fragment key={l.id}>
                    <tr>
                      {gestionnaire && <td>{l.id}</td>}
                      {gestionnaire && <td>{nom(l.userId)}</td>}
                      <td>{titre(l.bookId)}</td>
                      <td>{l.loanDate}</td>
                      <td>{l.dueDate}</td>
                      <td>{l.returnDate || '-'}</td>
                      <td>{l.status}</td>
                      <td>
                        {l.status === 'ACTIVE' && (
                            <>
                              <button onClick={() => retourner(l.id)}>Retourner</button>{' '}
                              <button onClick={() => prolonger(l.id)}>Prolonger</button>{' '}
                            </>
                        )}
                        <button onClick={() => voirHistorique(l.id)}>Historique</button>
                        {gestionnaire && l.status === 'RETURNED' && (
                            <>{' '}<button onClick={() => supprimer(l.id)}>Supprimer</button></>
                        )}
                      </td>
                    </tr>
                    {history[l.id] && (
                        <tr>
                          <td colSpan={colonnes}>
                            {history[l.id].length === 0 ? 'Aucune prolongation' :
                                history[l.id].map((p) => (
                                    <div key={p.id}>Le {p.extensionDate} : {p.oldDueDate} → {p.newDueDate}</div>
                                ))}
                          </td>
                        </tr>
                    )}
                  </Fragment>
              ))}
              </tbody>
            </table>
        )}
      </div>
  );
}
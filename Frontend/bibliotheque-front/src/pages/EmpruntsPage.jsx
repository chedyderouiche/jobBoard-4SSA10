import { useEffect, useState } from 'react';
import { apiFetch } from '../api';

export default function EmpruntsPage({ user }) {
  const [loans, setLoans] = useState([]);
  const [books, setBooks] = useState([]);
  const [bookId, setBookId] = useState('');
  const [history, setHistory] = useState({});   // loanId -> liste des prolongations
  const [message, setMessage] = useState(null);

  const load = () => {
    apiFetch(`/api/loans/user/${user.id}`).then(setLoans).catch((e) => setMessage(e.message));
    apiFetch('/api/books').then(setBooks).catch((e) => setMessage(e.message));
  };
  useEffect(load, [user.id]);

  const titre = (id) => books.find((b) => b.id === id)?.title || id;

  const action = (promise, succes) =>
    promise.then(() => { setMessage(succes); load(); }).catch((e) => setMessage(e.message));

  const emprunter = () => {
    if (!bookId) return;
    action(
      apiFetch('/api/loans', { method: 'POST', body: JSON.stringify({ userId: user.id, bookId }) }),
      'Emprunt enregistre (une notification a ete envoyee)'
    );
  };
  const retourner = (id) => action(apiFetch(`/api/loans/${id}/return`, { method: 'PUT' }), 'Livre retourne');
  const prolonger = (id) => action(apiFetch(`/api/loans/${id}/extend`, { method: 'PUT' }), 'Emprunt prolonge de 7 jours');

  const voirHistorique = (id) => {
    if (history[id]) { setHistory({ ...history, [id]: null }); return; }
    apiFetch(`/api/loans/${id}/extensions`)
      .then((list) => setHistory({ ...history, [id]: list }))
      .catch((e) => setMessage(e.message));
  };

  return (
    <div>
      <h2>Mes emprunts</h2>

      <div style={{ marginBottom: 16 }}>
        <select value={bookId} onChange={(e) => setBookId(e.target.value)}>
          <option value="">-- Choisir un livre disponible --</option>
          {books.filter((b) => b.available).map((b) => (
            <option key={b.id} value={b.id}>{b.title} ({b.author})</option>
          ))}
        </select>{' '}
        <button onClick={emprunter}>Emprunter</button>
      </div>

      {message && <p><b>{message}</b></p>}

      <table border="1" cellPadding="6">
        <thead>
          <tr><th>Livre</th><th>Date d'emprunt</th><th>Retour prevu</th><th>Retourne le</th><th>Statut</th><th>Actions</th></tr>
        </thead>
        <tbody>
          {loans.map((l) => (
            <>
              <tr key={l.id}>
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
                </td>
              </tr>
              {history[l.id] && (
                <tr key={`h${l.id}`}>
                  <td colSpan="6">
                    {history[l.id].length === 0 ? 'Aucune prolongation' :
                      history[l.id].map((p) => (
                        <div key={p.id}>Le {p.extensionDate} : {p.oldDueDate} → {p.newDueDate}</div>
                      ))}
                  </td>
                </tr>
              )}
            </>
          ))}
        </tbody>
      </table>
    </div>
  );
}

import { useEffect, useState } from 'react';
import { apiFetch } from '../api';

const STATUTS = { WAITING: 'En attente', NOTIFIED: 'Disponible pour vous', CANCELLED: 'Annulee' };

export default function ReservationsPage({ user }) {
  const [reservations, setReservations] = useState([]);
  const [books, setBooks] = useState([]);
  const [files, setFiles] = useState([]);
  const [bookId, setBookId] = useState('');
  const [message, setMessage] = useState(null);
  const [error, setError] = useState(null);

  const gestionnaire = user.role === 'ADMIN' || user.role === 'BIBLIOTHECAIRE';

  const charger = async () => {
    setReservations(await apiFetch(`/api/reservations/user/${user.id}`));
    setBooks(await apiFetch('/api/books'));
    if (gestionnaire) setFiles(await apiFetch('/api/reservations/waiting-lists'));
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

  const titre = (id) => books.find((b) => b.id === id)?.title || id;

  // seuls les livres indisponibles et pas encore reserves peuvent etre choisis
  const reservables = books.filter((b) => !b.available && !reservations.some((r) => r.bookId === b.id));

  const reserver = async (e) => {
    e.preventDefault();
    await executer(() => apiFetch('/api/reservations', {
      method: 'POST',
      body: JSON.stringify({ userId: user.id, bookId }),
    }), 'Reservation enregistree');
    setBookId('');
  };

  const annuler = (id) => {
    if (window.confirm('Annuler cette reservation ?')) {
      executer(() => apiFetch(`/api/reservations/${id}`, { method: 'DELETE' }), 'Reservation annulee');
    }
  };

  const attribuer = (id) =>
    executer(() => apiFetch(`/api/reservations/waiting-lists/${id}/next`, { method: 'PUT' }),
      'Livre attribue au premier de la file');

  return (
    <div>
      <h2>Mes reservations</h2>

      <form onSubmit={reserver} style={{ marginBottom: 16 }}>
        <select value={bookId} required onChange={(e) => setBookId(e.target.value)}>
          <option value="">-- Choisir un livre indisponible --</option>
          {reservables.map((b) => (
            <option key={b.id} value={b.id}>{b.title} ({b.author})</option>
          ))}
        </select>{' '}
        <button type="submit">Reserver</button>
      </form>

      {message && <p><b>{message}</b></p>}
      {error && <p style={{ color: 'red' }}>{error}</p>}

      {reservations.length === 0 ? <p>Aucune reservation</p> : (
        <table border="1" cellPadding="6">
          <thead>
            <tr><th>Livre</th><th>Date</th><th>Position</th><th>Statut</th><th>Actions</th></tr>
          </thead>
          <tbody>
            {reservations.map((r) => (
              <tr key={r.id}>
                <td>{titre(r.bookId)}</td>
                <td>{r.reservationDate?.replace('T', ' ').slice(0, 16)}</td>
                <td>{r.position ?? '-'}</td>
                <td>{STATUTS[r.status] || r.status}</td>
                <td><button onClick={() => annuler(r.id)}>Annuler</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      {gestionnaire && (
        <>
          <h3>Files d'attente</h3>
          {files.length === 0 ? <p>Aucune file d'attente</p> : (
            <table border="1" cellPadding="6">
              <thead>
                <tr><th>Livre</th><th>Taille max</th><th>Actions</th></tr>
              </thead>
              <tbody>
                {files.map((f) => (
                  <tr key={f.id}>
                    <td>{f.bookTitle}</td>
                    <td>{f.maxSize}</td>
                    <td><button onClick={() => attribuer(f.id)}>Attribuer au suivant</button></td>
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

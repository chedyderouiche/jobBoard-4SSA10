import { useEffect, useState } from 'react';
import { apiFetch } from '../api';

export default function NotificationsPage({ user }) {
  const [notifications, setNotifications] = useState([]);
  const [error, setError] = useState(null);

  const load = () => {
    apiFetch(`/api/notifications/user/${user.id}`)
      .then((list) => setNotifications([...list].sort((a, b) => b.sentAt.localeCompare(a.sentAt))))
      .catch((e) => setError(e.message));
  };
  useEffect(load, [user.id]);

  const supprimer = (id) =>
    apiFetch(`/api/notifications/${id}`, { method: 'DELETE' }).then(load).catch((e) => setError(e.message));

  return (
    <div>
      <h2>Mes notifications</h2>
      <button onClick={load}>Actualiser</button>
      {error && <p style={{ color: 'red' }}>{error}</p>}

      {notifications.length === 0 ? <p>Aucune notification</p> : (
        <table border="1" cellPadding="6" style={{ marginTop: 12 }}>
          <thead>
            <tr><th>Date</th><th>Type</th><th>Message</th><th></th></tr>
          </thead>
          <tbody>
            {notifications.map((n) => (
              <tr key={n.id}>
                <td>{n.sentAt?.replace('T', ' ').slice(0, 16)}</td>
                <td>{n.type}</td>
                <td>{n.message}</td>
                <td><button onClick={() => supprimer(n.id)}>Supprimer</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

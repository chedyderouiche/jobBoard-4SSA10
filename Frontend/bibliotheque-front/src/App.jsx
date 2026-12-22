import { useEffect, useState } from 'react';
import keycloak from './keycloak';
import { apiFetch } from './api';

function BooksPage() {
  const [books, setBooks] = useState([]);
  const [error, setError] = useState(null);

  useEffect(() => {
    apiFetch('/api/books')
      .then(setBooks)
      .catch((e) => setError(e.message));
  }, []);

  if (error) return <p>Erreur : {error}</p>;

  return (
    <div>
      <h2>Livres</h2>
      <table border="1" cellPadding="6">
        <thead>
          <tr><th>Titre</th><th>Auteur</th><th>Categorie</th><th>Disponible</th></tr>
        </thead>
        <tbody>
          {books.map((b) => (
            <tr key={b.id}>
              <td>{b.title}</td>
              <td>{b.author}</td>
              <td>{b.category}</td>
              <td>{b.available ? 'Oui' : 'Non'}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default function App() {
  return (
    <div style={{ padding: 20 }}>
      <header>
        <h1>Bibliotheque</h1>
        <p>
          Connecte : <b>{keycloak.tokenParsed?.preferred_username}</b>{' '}
          <button onClick={() => keycloak.logout({ redirectUri: 'http://localhost:5173' })}>
            Deconnexion
          </button>
        </p>
      </header>
      <BooksPage />
    </div>
  );
}

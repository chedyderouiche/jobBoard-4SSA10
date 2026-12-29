import { useEffect, useState } from 'react';
import { apiFetch } from '../api';

const VIDE = { isbn: '', title: '', author: '', categoryId: '', publicationYear: '', totalCopies: 1 };

export default function LivresPage({ user }) {
  // ajouter / modifier / supprimer : reserve a l'admin et au bibliothecaire
  const gestionnaire = user?.role === 'ADMIN' || user?.role === 'BIBLIOTHECAIRE';  const [books, setBooks] = useState([]);
  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState(VIDE);
  const [categorie, setCategorie] = useState('');
  const [recherche, setRecherche] = useState('');
  const [error, setError] = useState(null);

  const charger = async () => {
    setBooks(await apiFetch('/api/books'));
    setCategories(await apiFetch('/api/categories'));
  };

  useEffect(() => {
    charger().catch((e) => setError(e.message));
  }, []);

  // execute une action puis recharge les listes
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

  const champ = (nom, label, type = 'text') => (
    <input type={type} placeholder={label} value={form[nom] ?? ''} required={nom === 'title' || nom === 'totalCopies'}
           min={nom === 'totalCopies' ? 0 : undefined}
           onChange={(e) => setForm({ ...form, [nom]: e.target.value })} />
  );

  const enregistrer = async (e) => {
    e.preventDefault();
    const ok = await executer(() => apiFetch(form.id ? `/api/books/${form.id}` : '/api/books', {
      method: form.id ? 'PUT' : 'POST',
      body: JSON.stringify(form),
    }));
    if (ok) setForm(VIDE);
  };

  const supprimer = (url) => {
    if (window.confirm('Supprimer ?')) executer(() => apiFetch(url, { method: 'DELETE' }));
  };

  const ajouterCategorie = async (e) => {
    e.preventDefault();
    const ok = await executer(() => apiFetch('/api/categories', {
      method: 'POST',
      body: JSON.stringify({ name: categorie }),
    }));
    if (ok) setCategorie('');
  };

  const q = recherche.toLowerCase();
  const visibles = books.filter((b) =>
    [b.title, b.author, b.category, b.isbn].some((v) => (v ?? '').toLowerCase().includes(q)));

  return (
    <div>
      <h2>Livres</h2>
      {error && <p style={{ color: 'red' }}>Erreur : {error}</p>}
      {gestionnaire && (

      <form onSubmit={enregistrer}>
        {champ('title', 'Titre')}
        {champ('author', 'Auteur')}
        {champ('isbn', 'ISBN')}
        {champ('publicationYear', 'Annee', 'number')}
        {champ('totalCopies', 'Exemplaires', 'number')}
        <select value={form.categoryId ?? ''} onChange={(e) => setForm({ ...form, categoryId: e.target.value, category: null })}>
          <option value="">Sans categorie</option>
          {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
        </select>
        <button type="submit">{form.id ? 'Modifier' : 'Ajouter'}</button>
        {form.id && <button type="button" onClick={() => setForm(VIDE)}>Annuler</button>}
      </form>
      )}
      <p><input placeholder="Rechercher..." value={recherche} onChange={(e) => setRecherche(e.target.value)} /></p>

      <table border="1" cellPadding="6">
        <thead>
          <tr><th>Titre</th><th>Auteur</th><th>Categorie</th><th>Disponible</th>{gestionnaire && <th>Actions</th>}</tr>
        </thead>
        <tbody>
          {visibles.map((b) => (
            <tr key={b.id}>
              <td>{b.title}</td><td>{b.author}</td><td>{b.category}</td>
              <td>{b.availableCopies} / {b.totalCopies}</td>
              {gestionnaire && (
                  <td>
                    <button onClick={() => setForm(b)}>Modifier</button>
                    <button onClick={() => supprimer(`/api/books/${b.id}`)}>Supprimer</button>
                  </td>
              )}
            </tr>
          ))}
        </tbody>
      </table>

      {gestionnaire && (
          <>
            <h3>Categories</h3>
            <form onSubmit={ajouterCategorie}>
              <input placeholder="Nouvelle categorie" value={categorie} required onChange={(e) => setCategorie(e.target.value)} />
              <button type="submit">Ajouter</button>
            </form>
            <ul>
              {categories.map((c) => (
                  <li key={c.id}>{c.name} <button onClick={() => supprimer(`/api/categories/${c.id}`)}>Supprimer</button></li>
              ))}
            </ul>
          </>
      )}
    </div>
  );
}

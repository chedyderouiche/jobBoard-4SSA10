import { useState } from 'react';
import { apiFetch } from '../api';

export default function ProfilPage({ user, onUserChange }) {
    const [firstName, setFirstName] = useState(user.firstName);
    const [lastName, setLastName] = useState(user.lastName);
    const [message, setMessage] = useState(null);

    const enregistrer = (e) => {
        e.preventDefault();
        // Ni mot de passe ni role : l'API garde les valeurs actuelles
        const body = { firstName, lastName, email: user.email };
        apiFetch(`/api/users/${user.id}`, { method: 'PUT', body: JSON.stringify(body) })
            .then((u) => { onUserChange(u); setMessage('Profil enregistre'); })
            .catch((err) => setMessage(err.message));
    };

    return (
        <form onSubmit={enregistrer}>
            <h2>Mon profil</h2>
            <p>Email : {user.email} <br /> Role : {user.role}</p>
            <input value={firstName} onChange={(e) => setFirstName(e.target.value)} required />{' '}
            <input value={lastName} onChange={(e) => setLastName(e.target.value)} required />{' '}
            <button type="submit">Enregistrer</button>
            {message && <p><b>{message}</b></p>}
        </form>
    );
}
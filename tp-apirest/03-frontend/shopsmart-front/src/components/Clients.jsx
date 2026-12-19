import { useEffect, useState } from 'react';
import { api } from '../api.js';
import Message from './Message.jsx';

const VIDE = { nom: '', prenom: '', email: '', telephone: '' };

export default function Clients() {
  const [clients, setClients] = useState([]);
  const [form, setForm] = useState(VIDE);
  const [enEdition, setEnEdition] = useState(null);
  const [erreur, setErreur] = useState(null);
  const [succes, setSucces] = useState(null);

  const charger = () => api.get('/clients').then(setClients).catch(setErreur);
  useEffect(() => { charger(); }, []);

  const changer = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const enregistrer = async (e) => {
    e.preventDefault();
    setErreur(null); setSucces(null);
    const corps = { ...form, telephone: form.telephone || null };
    try {
      if (enEdition) {
        await api.put(`/clients/${enEdition}`, corps);
        setSucces('Client modifié.');
      } else {
        const cree = await api.post('/clients', corps);
        setSucces(`Client n°${cree.id} créé.`);
      }
      setForm(VIDE); setEnEdition(null); charger();
    } catch (err) { setErreur(err); }
  };

  const modifier = (c) => {
    setEnEdition(c.id);
    setForm({ nom: c.nom, prenom: c.prenom, email: c.email, telephone: c.telephone || '' });
    setErreur(null); setSucces(null);
  };

  const supprimer = async (c) => {
    if (!window.confirm(`Supprimer ${c.prenom} ${c.nom} ?`)) return;
    setErreur(null); setSucces(null);
    try { await api.del(`/clients/${c.id}`); setSucces('Client supprimé.'); charger(); }
    catch (err) { setErreur(err); }
  };

  return (
    <section className="grille">
      <div className="carte">
        <h2>{enEdition ? `Modifier le client n°${enEdition}` : 'Nouveau client'}</h2>
        <form onSubmit={enregistrer} className="formulaire">
          <label>Nom<input name="nom" value={form.nom} onChange={changer} /></label>
          <label>Prénom<input name="prenom" value={form.prenom} onChange={changer} /></label>
          <label>Email<input name="email" value={form.email} onChange={changer} /></label>
          <label>Téléphone<input name="telephone" value={form.telephone} onChange={changer} /></label>
          <div className="actions">
            <button type="submit" className="principal">{enEdition ? 'Enregistrer' : 'Ajouter'}</button>
            {enEdition && (
              <button type="button" onClick={() => { setEnEdition(null); setForm(VIDE); }}>Annuler</button>
            )}
          </div>
        </form>
        <Message erreur={erreur} succes={succes} />
      </div>

      <div className="carte large">
        <h2>Clients <span className="compteur">{clients.length}</span></h2>
        <table>
          <thead><tr><th>Id</th><th>Nom</th><th>Prénom</th><th>Email</th><th>Téléphone</th><th></th></tr></thead>
          <tbody>
            {clients.map((c) => (
              <tr key={c.id}>
                <td>{c.id}</td><td>{c.nom}</td><td>{c.prenom}</td><td>{c.email}</td>
                <td>{c.telephone || '—'}</td>
                <td className="boutons">
                  <button onClick={() => modifier(c)}>Modifier</button>
                  <button className="danger" onClick={() => supprimer(c)}>Supprimer</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}

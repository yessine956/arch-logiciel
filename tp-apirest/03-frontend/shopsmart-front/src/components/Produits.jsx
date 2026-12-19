import { useEffect, useState } from 'react';
import { api } from '../api.js';
import Message from './Message.jsx';

const CATEGORIES = ['Livre', 'Sport', 'Électronique', 'Maison'];
const VIDE = { reference: '', nom: '', description: '', prix: '', stock: '', categorie: 'Livre' };

export default function Produits() {
  const [produits, setProduits] = useState([]);
  const [filtre, setFiltre] = useState('');
  const [form, setForm] = useState(VIDE);
  const [enEdition, setEnEdition] = useState(null);
  const [erreur, setErreur] = useState(null);
  const [succes, setSucces] = useState(null);

  const charger = () => {
    const chemin = filtre ? `/produits?categorie=${encodeURIComponent(filtre)}` : '/produits';
    return api.get(chemin).then(setProduits).catch(setErreur);
  };
  useEffect(() => { charger(); }, [filtre]);

  const changer = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const enregistrer = async (e) => {
    e.preventDefault();
    setErreur(null); setSucces(null);
    const corps = {
      ...form,
      prix: form.prix === '' ? null : Number(form.prix),
      stock: form.stock === '' ? null : Number(form.stock),
    };
    try {
      if (enEdition) {
        await api.put(`/produits/${enEdition}`, corps);
        setSucces('Produit modifié.');
      } else {
        const cree = await api.post('/produits', corps);
        setSucces(`Produit n°${cree.id} créé.`);
      }
      setForm(VIDE); setEnEdition(null); charger();
    } catch (err) { setErreur(err); }
  };

  const modifier = (p) => {
    setEnEdition(p.id);
    setForm({ reference: p.reference, nom: p.nom, description: p.description || '',
              prix: p.prix, stock: p.stock, categorie: p.categorie || 'Livre' });
    setErreur(null); setSucces(null);
  };

  const supprimer = async (p) => {
    if (!window.confirm(`Supprimer « ${p.nom} » ?`)) return;
    setErreur(null); setSucces(null);
    try { await api.del(`/produits/${p.id}`); setSucces('Produit supprimé.'); charger(); }
    catch (err) { setErreur(err); }
  };

  return (
    <section className="grille">
      <div className="carte">
        <h2>{enEdition ? `Modifier le produit n°${enEdition}` : 'Nouveau produit'}</h2>
        <form onSubmit={enregistrer} className="formulaire">
          <label>Référence<input name="reference" value={form.reference} onChange={changer} /></label>
          <label>Nom<input name="nom" value={form.nom} onChange={changer} /></label>
          <label>Description<input name="description" value={form.description} onChange={changer} /></label>
          <div className="deux">
            <label>Prix (€)<input name="prix" type="number" step="0.01" value={form.prix} onChange={changer} /></label>
            <label>Stock<input name="stock" type="number" value={form.stock} onChange={changer} /></label>
          </div>
          <label>Catégorie
            <select name="categorie" value={form.categorie} onChange={changer}>
              {CATEGORIES.map((c) => <option key={c}>{c}</option>)}
            </select>
          </label>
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
        <div className="titre-ligne">
          <h2>Produits <span className="compteur">{produits.length}</span></h2>
          <select value={filtre} onChange={(e) => setFiltre(e.target.value)} className="filtre">
            <option value="">Toutes les catégories</option>
            {CATEGORIES.map((c) => <option key={c}>{c}</option>)}
          </select>
        </div>
        <table>
          <thead><tr><th>Id</th><th>Réf.</th><th>Nom</th><th>Catégorie</th><th className="num">Prix</th><th className="num">Stock</th><th></th></tr></thead>
          <tbody>
            {produits.map((p) => (
              <tr key={p.id}>
                <td>{p.id}</td><td className="mono">{p.reference}</td><td>{p.nom}</td>
                <td>{p.categorie || '—'}</td>
                <td className="num">{Number(p.prix).toFixed(2)} €</td>
                <td className={p.stock < 5 ? 'num faible' : 'num'}>{p.stock}</td>
                <td className="boutons">
                  <button onClick={() => modifier(p)}>Modifier</button>
                  <button className="danger" onClick={() => supprimer(p)}>Supprimer</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}

import { useEffect, useState } from 'react';
import { api } from '../api.js';
import Message from './Message.jsx';

// Mêmes transitions que StatutCommande.peutPasserA côté backend (pour n'afficher que les boutons utiles ;
// la règle reste vérifiée par le backend)
const TRANSITIONS = {
  EN_ATTENTE: ['VALIDEE', 'ANNULEE'],
  VALIDEE: ['EXPEDIEE', 'ANNULEE'],
  EXPEDIEE: ['LIVREE'],
  LIVREE: [],
  ANNULEE: [],
};

const euros = (v) => `${Number(v).toFixed(2)} €`;

export default function Commandes() {
  const [commandes, setCommandes] = useState([]);
  const [clients, setClients] = useState([]);
  const [produits, setProduits] = useState([]);
  const [clientId, setClientId] = useState('');
  const [lignes, setLignes] = useState([{ produitId: '', quantite: 1 }]);
  const [erreur, setErreur] = useState(null);
  const [succes, setSucces] = useState(null);

  const charger = () =>
    Promise.all([api.get('/commandes'), api.get('/clients'), api.get('/produits')])
      .then(([cmd, cli, pro]) => { setCommandes(cmd); setClients(cli); setProduits(pro); })
      .catch(setErreur);
  useEffect(() => { charger(); }, []);

  const changerLigne = (i, champ, valeur) =>
    setLignes(lignes.map((l, j) => (j === i ? { ...l, [champ]: valeur } : l)));

  const passerCommande = async (e) => {
    e.preventDefault();
    setErreur(null); setSucces(null);
    const corps = {
      clientId: clientId ? Number(clientId) : null,
      lignes: lignes
        .filter((l) => l.produitId)
        .map((l) => ({ produitId: Number(l.produitId), quantite: Number(l.quantite) })),
    };
    try {
      const c = await api.post('/commandes', corps);
      setSucces(`Commande n°${c.id} créée — total ${euros(c.total)}.`);
      setLignes([{ produitId: '', quantite: 1 }]);
      charger();
    } catch (err) { setErreur(err); }
  };

  const changerStatut = async (c, statut) => {
    setErreur(null); setSucces(null);
    try {
      await api.patch(`/commandes/${c.id}/statut`, { statut });
      setSucces(`Commande n°${c.id} : ${c.statut} → ${statut}.`);
      charger();
    } catch (err) { setErreur(err); }
  };

  return (
    <section className="grille">
      <div className="carte">
        <h2>Passer une commande</h2>
        <form onSubmit={passerCommande} className="formulaire">
          <label>Client
            <select value={clientId} onChange={(e) => setClientId(e.target.value)}>
              <option value="">— choisir —</option>
              {clients.map((c) => <option key={c.id} value={c.id}>{c.prenom} {c.nom}</option>)}
            </select>
          </label>
          {lignes.map((l, i) => (
            <div className="ligne-cmd" key={i}>
              <select value={l.produitId} onChange={(e) => changerLigne(i, 'produitId', e.target.value)}>
                <option value="">— produit —</option>
                {produits.map((p) => (
                  <option key={p.id} value={p.id}>{p.nom} ({euros(p.prix)}, stock {p.stock})</option>
                ))}
              </select>
              <input type="number" min="1" value={l.quantite}
                     onChange={(e) => changerLigne(i, 'quantite', e.target.value)} />
              {lignes.length > 1 && (
                <button type="button" className="danger"
                        onClick={() => setLignes(lignes.filter((_, j) => j !== i))}>×</button>
              )}
            </div>
          ))}
          <div className="actions">
            <button type="button" onClick={() => setLignes([...lignes, { produitId: '', quantite: 1 }])}>
              + Ligne
            </button>
            <button type="submit" className="principal">Commander</button>
          </div>
        </form>
        <Message erreur={erreur} succes={succes} />
      </div>

      <div className="carte large">
        <h2>Commandes <span className="compteur">{commandes.length}</span></h2>
        {commandes.map((c) => (
          <div className="commande" key={c.id}>
            <div className="commande-tete">
              <div>
                <strong>Commande n°{c.id}</strong> · {c.clientNom}
                <div className="date">{new Date(c.dateCommande).toLocaleString('fr-FR')}</div>
              </div>
              <span className={`statut statut-${c.statut}`}>{c.statut}</span>
            </div>
            <table className="lignes">
              <tbody>
                {c.lignes.map((l, i) => (
                  <tr key={i}>
                    <td>{l.produitNom}</td>
                    <td className="num">{l.quantite} × {euros(l.prixUnitaire)}</td>
                    <td className="num">{euros(l.sousTotal)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
            <div className="commande-pied">
              <div className="boutons">
                {TRANSITIONS[c.statut].map((s) => (
                  <button key={s} className={s === 'ANNULEE' ? 'danger' : ''}
                          onClick={() => changerStatut(c, s)}>→ {s}</button>
                ))}
              </div>
              <strong>Total : {euros(c.total)}</strong>
            </div>
          </div>
        ))}
      </div>
    </section>
  );
}

import { useEffect, useState } from 'react';
import { api, API_URL } from './api.js';
import Clients from './components/Clients.jsx';
import Produits from './components/Produits.jsx';
import Commandes from './components/Commandes.jsx';

const ONGLETS = [
  { id: 'clients', label: 'Clients' },
  { id: 'produits', label: 'Produits' },
  { id: 'commandes', label: 'Commandes' },
];

export default function App() {
  const [onglet, setOnglet] = useState('clients');
  const [etatApi, setEtatApi] = useState('verification');

  // Badge « API : ok » : on appelle l'API toutes les 10 secondes
  useEffect(() => {
    const verifier = () =>
      api.get('/produits').then(() => setEtatApi('ok')).catch(() => setEtatApi('ko'));
    verifier();
    const timer = setInterval(verifier, 10000);
    return () => clearInterval(timer);
  }, []);

  return (
    <div className="app">
      <header className="entete">
        <div className="marque">
          <span className="logo">S</span>
          <div>
            <h1>ShopSmart</h1>
            <p className="sous-titre">Back-office · {API_URL}</p>
          </div>
        </div>
        <span className={`badge badge-${etatApi}`}>
          API : {etatApi === 'ok' ? 'ok' : etatApi === 'ko' ? 'injoignable' : '…'}
        </span>
      </header>

      <nav className="onglets">
        {ONGLETS.map((o) => (
          <button
            key={o.id}
            className={onglet === o.id ? 'onglet actif' : 'onglet'}
            onClick={() => setOnglet(o.id)}
          >
            {o.label}
          </button>
        ))}
      </nav>

      <main>
        {onglet === 'clients' && <Clients />}
        {onglet === 'produits' && <Produits />}
        {onglet === 'commandes' && <Commandes />}
      </main>
    </div>
  );
}

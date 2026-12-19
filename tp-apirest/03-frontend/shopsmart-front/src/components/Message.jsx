/** Affiche une erreur de l'API (message + détails de validation) ou un succès. */
export default function Message({ erreur, succes }) {
  if (erreur) {
    return (
      <div className="message erreur">
        <strong>{erreur.status ? `Erreur ${erreur.status} — ` : ''}{erreur.message}</strong>
        {erreur.details?.length > 0 && (
          <ul>{erreur.details.map((d) => <li key={d}>{d}</li>)}</ul>
        )}
      </div>
    );
  }
  if (succes) return <div className="message succes">{succes}</div>;
  return null;
}

import { useState } from 'react'
import { NavLink, Outlet } from 'react-router'
import { deconnecter } from '../api/index.js'
import Icone from './Icone.jsx'

// Cadre commun à un espace : en-tête, menu, puis la page choisie (Outlet).
export default function Espace({ liens, utilisateur, onDeconnexion }) {
  const [erreur, setErreur] = useState(null)
  const [envoiEnCours, setEnvoiEnCours] = useState(false)

  // On ne revient à la connexion que si le serveur a bien fermé la session.
  async function quitter() {
    setErreur(null)
    setEnvoiEnCours(true)
    try {
      await deconnecter()
      onDeconnexion()
    } catch (e) {
      setErreur(e)
      setEnvoiEnCours(false)
    }
  }

  return (
    <>
      <header className="entete">
        <strong>Gestion des stages</strong>
        <div className="compte">
          <span>
            {utilisateur.prenom} {utilisateur.nom}
          </span>
          <button type="button" onClick={quitter} disabled={envoiEnCours}>
            {envoiEnCours ? 'Déconnexion…' : 'Se déconnecter'}
          </button>
        </div>
      </header>
      <nav className="menu" aria-label="Menu principal">
        {liens.map((lien) => (
          <NavLink key={lien.adresse} to={lien.adresse}>
            <Icone nom={lien.icone} />
            {lien.libelle}
          </NavLink>
        ))}
      </nav>
      <main className="contenu">
        {erreur && (
          <p className="message message-erreur" role="alert">
            La déconnexion n’a pas abouti. {erreur.message}
          </p>
        )}
        <Outlet />
      </main>
    </>
  )
}

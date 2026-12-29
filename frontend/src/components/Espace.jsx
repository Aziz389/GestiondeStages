import { NavLink, Outlet } from 'react-router'
import Icone from './Icone.jsx'

// Cadre commun à un espace : en-tête, menu, puis la page choisie (Outlet).
export default function Espace({ liens, utilisateur, onChangerCompte }) {
  return (
    <>
      <header className="entete">
        <strong>Gestion des stages</strong>
        <div className="compte">
          <span>
            {utilisateur.prenom} {utilisateur.nom}
          </span>
          <button type="button" onClick={onChangerCompte}>
            Changer de compte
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
        <Outlet />
      </main>
    </>
  )
}

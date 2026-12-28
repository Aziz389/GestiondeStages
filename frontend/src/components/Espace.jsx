import { NavLink, Outlet } from 'react-router'
import Icone from './Icone.jsx'

// Cadre commun à un espace : en-tête, menu, puis la page choisie (Outlet).
export default function Espace({ liens }) {
  return (
    <>
      <header className="entete">
        <strong>Gestion des stages</strong>
        {/* Provisoire : après l'issue #6, le rôle viendra du login */}
        <nav className="choix-espace" aria-label="Choix de l’espace">
          <NavLink to="/etudiant">Étudiant</NavLink>
          <NavLink to="/enseignant">Enseignant</NavLink>
        </nav>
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

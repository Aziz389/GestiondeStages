import { Link, NavLink, Outlet } from 'react-router'

// Cadre commun à un espace : en-tête, menu, puis la page choisie (Outlet).
export default function Espace({ titre, liens, autreEspace }) {
  return (
    <>
      <header className="entete">
        <strong>Gestion des stages</strong>
        <span>
          {titre}
          {/* Provisoire : après l'issue #6, le rôle viendra du login */}
          <Link className="entete-lien" to={autreEspace.adresse}>
            {autreEspace.libelle}
          </Link>
        </span>
      </header>
      <nav className="menu" aria-label="Menu principal">
        {liens.map((lien) => (
          <NavLink key={lien.adresse} to={lien.adresse}>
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

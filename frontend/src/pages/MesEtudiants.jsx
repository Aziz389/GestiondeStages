import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { getMesEtudiants } from '../api/index.js'
import BadgeStatut from '../components/BadgeStatut.jsx'
import TitrePage from '../components/TitrePage.jsx'

export default function MesEtudiants() {
  const [etudiants, setEtudiants] = useState(null)
  const [erreur, setErreur] = useState(null)
  const [recherche, setRecherche] = useState('')

  useEffect(() => {
    getMesEtudiants()
      .then(setEtudiants)
      .catch((e) => setErreur(e.message))
  }, [])

  if (erreur) return <p role="alert">Impossible de charger les étudiants : {erreur}</p>
  if (!etudiants) return <p>Chargement…</p>

  // Filtre sur la liste déjà chargée : pas de nouvel appel à l'API.
  const trouves = etudiants.filter((e) =>
    simplifier(`${e.prenom} ${e.nom} ${e.matricule}`).includes(simplifier(recherche.trim())),
  )

  return (
    <>
      <TitrePage titre="Mes étudiants">
        Ouvrez un stage pour valider ses étapes, planifier une réunion ou écrire une observation.
      </TitrePage>

      <section className="carte">
        {etudiants.length === 0 ? (
          <p className="discret">Aucun étudiant ne vous est affecté pour le moment.</p>
        ) : (
          <>
            <div className="champ">
              <label htmlFor="recherche">Chercher un étudiant</label>
              <input
                id="recherche"
                type="search"
                placeholder="Nom ou matricule"
                value={recherche}
                onChange={(evenement) => setRecherche(evenement.target.value)}
              />
            </div>
            {trouves.length === 0 && <p role="status">Aucun étudiant trouvé.</p>}
            <ul className="etapes">
              {trouves.map((etudiant) => (
                <LigneEtudiant key={etudiant.id} etudiant={etudiant} />
              ))}
            </ul>
          </>
        )}
      </section>
    </>
  )
}

function LigneEtudiant({ etudiant }) {
  const { stage } = etudiant
  const nomComplet = `${etudiant.prenom} ${etudiant.nom}`
  return (
    <li className="etape etudiant">
      <span className="initiales" aria-hidden="true">
        {etudiant.prenom[0]}
        {etudiant.nom[0]}
      </span>
      <div className="etape-corps">
        <h2>{nomComplet}</h2>
        <p>{stage ? `${stage.sujet} – ${stage.entrepriseNom}` : 'Pas encore de stage'}</p>
        {/* filter(Boolean) retire les valeurs vides avant d'assembler */}
        <p className="discret">
          {[etudiant.matricule, etudiant.filiere, etudiant.niveau].filter(Boolean).join(' · ')}
        </p>
      </div>
      {stage && (
        <>
          <BadgeStatut statut={stage.statut} />
          <Link
            className="bouton"
            to={`/enseignant/stages/${stage.id}`}
            aria-label={`Ouvrir le stage de ${nomComplet}`}
          >
            Ouvrir le stage
          </Link>
        </>
      )}
    </li>
  )
}

// 'Inès' -> 'ines' : on trouve le nom avec ou sans accent, en majuscules ou non.
function simplifier(texte) {
  return texte.normalize('NFD').replace(/\p{Diacritic}/gu, '').toLowerCase()
}

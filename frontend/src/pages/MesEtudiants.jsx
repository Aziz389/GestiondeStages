import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { getMesEtudiants } from '../api/enseignantApi.js'
import BadgeStatut from '../components/BadgeStatut.jsx'

export default function MesEtudiants() {
  const [etudiants, setEtudiants] = useState(null)
  const [erreur, setErreur] = useState(null)

  useEffect(() => {
    getMesEtudiants()
      .then(setEtudiants)
      .catch((e) => setErreur(e.message))
  }, [])

  if (erreur) return <p role="alert">Impossible de charger les étudiants : {erreur}</p>
  if (!etudiants) return <p>Chargement…</p>

  return (
    <>
      <h1>Mes étudiants</h1>

      <section className="carte">
        <div className="carte-titre">
          <h2>Étudiants encadrés</h2>
          <span className="discret">Total : {etudiants.length}</span>
        </div>
        {etudiants.length === 0 ? (
          <p className="discret">Aucun étudiant ne vous est affecté pour le moment.</p>
        ) : (
          <ul className="etapes">
            {etudiants.map((etudiant) => (
              <li key={etudiant.id} className="etape">
                <div className="etape-corps">
                  <h3>
                    {etudiant.prenom} {etudiant.nom}
                  </h3>
                  {/* filter(Boolean) retire les valeurs vides avant d'assembler */}
                  <p className="discret">
                    {[etudiant.matricule, etudiant.filiere, etudiant.niveau]
                      .filter(Boolean)
                      .join(' · ')}
                  </p>
                  {etudiant.stage ? (
                    <p>
                      <Link to={`/enseignant/stages/${etudiant.stage.id}`}>{etudiant.stage.sujet}</Link>
                      {' – '}
                      {etudiant.stage.entrepriseNom}
                    </p>
                  ) : (
                    <p className="discret">Pas encore de stage</p>
                  )}
                </div>
                {etudiant.stage && <BadgeStatut statut={etudiant.stage.statut} />}
              </li>
            ))}
          </ul>
        )}
      </section>
    </>
  )
}

import { useEffect, useState } from 'react'
import { getMesObservations } from '../api/observationApi.js'
import BadgeStatut from '../components/BadgeStatut.jsx'
import { formaterDate } from '../utils/format.js'

// Lecture seule : c'est l'encadrant qui écrit les observations.
export default function Observations() {
  const [observations, setObservations] = useState(null)
  const [erreur, setErreur] = useState(null)

  useEffect(() => {
    getMesObservations()
      .then(setObservations)
      .catch((e) => setErreur(e.message))
  }, [])

  if (erreur) return <p role="alert">Impossible de charger les observations : {erreur}</p>
  if (!observations) return <p>Chargement…</p>

  const plusRecentesDAbord = [...observations].sort((a, b) => b.id - a.id)

  return (
    <>
      <h1>Observations</h1>

      <section className="carte">
        <h2>Retours de mon encadrant</h2>
        {observations.length === 0 ? (
          <p className="discret">Aucune observation pour le moment.</p>
        ) : (
          <ul className="etapes">
            {plusRecentesDAbord.map((observation) => (
              <li key={observation.id} className="etape">
                <div className="etape-corps">
                  <p>{observation.contenu}</p>
                  <p className="discret">
                    {observation.auteurNom} · {formaterDate(observation.date)}
                    {observation.reunionDate &&
                      ` · Réunion du ${formaterDate(observation.reunionDate)}`}
                  </p>
                </div>
                <BadgeStatut statut={observation.type} />
              </li>
            ))}
          </ul>
        )}
      </section>
    </>
  )
}

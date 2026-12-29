import { useEffect, useState } from 'react'
import { getMesObservations } from '../api/index.js'
import ListeObservations from '../components/ListeObservations.jsx'
import TitrePage from '../components/TitrePage.jsx'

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

  return (
    <>
      <TitrePage titre="Observations">Les remarques et conseils de votre encadrant.</TitrePage>
      <section className="carte">
        <h2>Retours de mon encadrant</h2>
        <ListeObservations observations={observations} />
      </section>
    </>
  )
}

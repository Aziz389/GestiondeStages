import { useEffect, useState } from 'react'
import { getMonStage } from '../api/stageApi.js'
import CarteStage from '../components/CarteStage.jsx'
import ListeEtapes from '../components/ListeEtapes.jsx'

export default function MonStage() {
  const [stage, setStage] = useState(null)
  const [erreur, setErreur] = useState(null)

  // [] : le chargement se fait une fois, à l'ouverture de l'écran.
  useEffect(() => {
    getMonStage()
      .then(setStage)
      .catch((e) => setErreur(e.message))
  }, [])

  if (erreur) return <p role="alert">Impossible de charger le stage : {erreur}</p>
  if (!stage) return <p>Chargement…</p>

  return (
    <>
      <h1>Mon stage</h1>
      <CarteStage stage={stage} />
      <ListeEtapes etapes={stage.etapes} />
    </>
  )
}

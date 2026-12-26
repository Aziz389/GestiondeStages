import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { getStage } from '../api/stageApi.js'
import CarteStage from '../components/CarteStage.jsx'
import DecisionEtape from '../components/DecisionEtape.jsx'
import ListeEtapes from '../components/ListeEtapes.jsx'
import ObservationsStage from '../components/ObservationsStage.jsx'
import Reunions from '../components/Reunions.jsx'

export default function DetailStage() {
  const { id } = useParams() // le « 1 » de /enseignant/stages/1, sous forme de texte
  const [stage, setStage] = useState(null)
  const [erreur, setErreur] = useState(null)
  const [message, setMessage] = useState(null)

  useEffect(() => {
    getStage(Number(id))
      .then(setStage)
      .catch((e) => setErreur(e.message))
  }, [id])

  // L'API renvoie seulement l'étape modifiée, mais le statut du stage a pu
  // changer aussi (règle métier 6) : on recharge donc tout le stage.
  async function apresDecision(etape) {
    const resultat = etape.statut === 'VALIDEE' ? 'validée' : 'rejetée'
    setMessage(`Étape « ${etape.titre} » ${resultat}.`)
    try {
      setStage(await getStage(Number(id)))
    } catch (e) {
      setErreur(e.message)
    }
  }

  const retour = <Link to="/enseignant/etudiants">← Retour à mes étudiants</Link>

  if (erreur) {
    return (
      <>
        {retour}
        <p role="alert">Impossible de charger le stage : {erreur}</p>
      </>
    )
  }
  if (!stage) return <p>Chargement…</p>

  return (
    <>
      {retour}
      <h1>Stage : {stage.etudiantNom}</h1>
      {message && (
        <p className="message message-succes" role="status">
          {message}
        </p>
      )}
      <CarteStage stage={stage} />
      <ListeEtapes
        etapes={stage.etapes}
        actions={(etape) =>
          etape.statut === 'SOUMISE' && (
            <DecisionEtape etape={etape} onDecision={apresDecision} />
          )
        }
      />
      <Reunions stageId={stage.id} />
      <ObservationsStage stageId={stage.id} />
    </>
  )
}

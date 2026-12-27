import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { getStage } from '../api/index.js'
import CarteStage from '../components/CarteStage.jsx'
import DecisionEtape from '../components/DecisionEtape.jsx'
import ListeEtapes from '../components/ListeEtapes.jsx'
import ObservationsStage from '../components/ObservationsStage.jsx'
import Reunions from '../components/Reunions.jsx'
import TitrePage from '../components/TitrePage.jsx'

const ONGLETS = ['Étapes', 'Réunions', 'Observations', 'Informations']

export default function DetailStage() {
  const { id } = useParams() // le « 1 » de /enseignant/stages/1, sous forme de texte
  const [stage, setStage] = useState(null)
  const [erreur, setErreur] = useState(null)
  const [message, setMessage] = useState(null)
  const [onglet, setOnglet] = useState('Étapes')

  useEffect(() => {
    getStage(Number(id))
      .then(setStage)
      .catch((e) => setErreur(e.message))
  }, [id])

  // L'API renvoie seulement l'étape modifiée, mais le statut du stage a pu
  // changer aussi (règle métier 6) : on recharge donc tout le stage.
  async function apresDecision(etape) {
    const resultat = etape.statut === 'VALIDEE' ? 'validée' : 'renvoyée à l’étudiant pour correction'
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

  const aValider = stage.etapes.filter((e) => e.statut === 'SOUMISE').map((e) => e.titre)

  return (
    <>
      {retour}
      <TitrePage titre={stage.etudiantNom}>{stage.sujet}</TitrePage>
      {message && (
        <p className="message message-succes" role="status">
          {message}
        </p>
      )}
      {aValider.length > 0 ? (
        <section className="a-faire a-faire-orange" aria-label="À faire maintenant">
          <strong>À vérifier : {aValider.join(', ')}</strong>
          <p>L’étudiant attend votre réponse : validez l’étape ou demandez une correction.</p>
        </section>
      ) : (
        <section className="a-faire a-faire-vert" aria-label="À faire maintenant">
          <strong>Rien à valider pour le moment</strong>
        </section>
      )}

      <div className="onglets" role="group" aria-label="Parties du stage">
        {ONGLETS.map((nom) => (
          <button
            key={nom}
            type="button"
            aria-pressed={onglet === nom}
            onClick={() => setOnglet(nom)}
          >
            {nom}
          </button>
        ))}
      </div>

      {/* « hidden » cache sans effacer : un texte en cours de saisie n'est pas perdu. */}
      <div hidden={onglet !== 'Étapes'}>
        <ListeEtapes
          etapes={stage.etapes}
          actions={(etape) =>
            etape.statut === 'SOUMISE' && (
              <DecisionEtape etape={etape} onDecision={apresDecision} />
            )
          }
        />
      </div>
      <div hidden={onglet !== 'Réunions'}>
        <Reunions stageId={stage.id} />
      </div>
      <div hidden={onglet !== 'Observations'}>
        <ObservationsStage stageId={stage.id} />
      </div>
      <div hidden={onglet !== 'Informations'}>
        <CarteStage stage={stage} />
      </div>
    </>
  )
}

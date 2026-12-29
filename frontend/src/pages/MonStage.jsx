import { useEffect, useState } from 'react'
import { getMonStage } from '../api/index.js'
import CarteStage from '../components/CarteStage.jsx'
import ListeEtapes from '../components/ListeEtapes.jsx'
import ProchaineAction from '../components/ProchaineAction.jsx'
import SoumettreEtape from '../components/SoumettreEtape.jsx'
import TitrePage from '../components/TitrePage.jsx'

// Statuts à partir desquels l'étudiant peut soumettre une étape.
const A_SOUMETTRE = ['A_FAIRE', 'EN_COURS', 'REJETEE']

export default function MonStage() {
  const [stage, setStage] = useState(null)
  const [erreur, setErreur] = useState(null)
  const [message, setMessage] = useState(null)

  // [] : le chargement se fait une fois, à l'ouverture de l'écran.
  useEffect(() => {
    getMonStage()
      .then(setStage)
      .catch((e) => setErreur(e.message))
  }, [])

  // Soumettre ne change que l'étape : on remplace celle-ci dans le stage affiché.
  function apresSoumission(etapeModifiee) {
    setMessage(`Étape « ${etapeModifiee.titre} » soumise à votre encadrant.`)
    setStage({
      ...stage,
      etapes: stage.etapes.map((e) => (e.id === etapeModifiee.id ? etapeModifiee : e)),
    })
  }

  if (erreur) return <p role="alert">Impossible de charger le stage : {erreur}</p>
  if (!stage) return <p>Chargement…</p>

  // Même ordre que ProchaineAction : corriger d'abord, sinon attendre la réponse de
  // l'encadrant, sinon faire l'étape suivante. Le bouton plein suit donc le bandeau.
  const enAttente = stage.etapes.some((e) => e.statut === 'SOUMISE')
  const prochaine =
    stage.etapes.find((e) => e.statut === 'REJETEE') ??
    (enAttente ? null : stage.etapes.find((e) => A_SOUMETTRE.includes(e.statut)))

  return (
    <>
      <TitrePage titre="Mon stage">
        Suivez vos étapes et soumettez-les à votre encadrant.
      </TitrePage>
      {message && (
        <p className="message message-succes" role="status">
          {message}
        </p>
      )}
      <ProchaineAction etapes={stage.etapes} />
      <ListeEtapes
        etapes={stage.etapes}
        actions={(etape) =>
          A_SOUMETTRE.includes(etape.statut) && (
            <SoumettreEtape
              etape={etape}
              principale={etape === prochaine}
              onSoumission={apresSoumission}
            />
          )
        }
      />
      <CarteStage stage={stage} />
    </>
  )
}

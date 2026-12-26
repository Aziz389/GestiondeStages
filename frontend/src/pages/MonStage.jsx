import { useEffect, useState } from 'react'
import { getMonStage } from '../api/stageApi.js'
import BadgeStatut from '../components/BadgeStatut.jsx'
import ListeEtapes from '../components/ListeEtapes.jsx'
import { formaterDate } from '../utils/format.js'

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

  const nbValidees = stage.etapes.filter((etape) => etape.statut === 'VALIDEE').length

  return (
    <>
      <h1>Mon stage</h1>

      <section className="carte">
        <div className="carte-titre">
          <h2>{stage.sujet}</h2>
          <BadgeStatut statut={stage.statut} />
        </div>
        <p>{stage.description}</p>
        <dl className="infos">
          <div>
            <dt>Entreprise</dt>
            <dd>{stage.entrepriseNom}</dd>
          </div>
          <div>
            <dt>Tuteur en entreprise</dt>
            <dd>{stage.tuteurEntreprise ?? '—'}</dd>
          </div>
          <div>
            <dt>Encadrant</dt>
            <dd>{stage.encadrantNom ?? 'Pas encore affecté'}</dd>
          </div>
          <div>
            <dt>Période</dt>
            <dd>
              {formaterDate(stage.dateDebut)} – {formaterDate(stage.dateFin)}
            </dd>
          </div>
        </dl>
      </section>

      <section className="carte">
        <div className="carte-titre">
          <h2>Étapes du stage</h2>
          <span className="discret">
            Étapes validées : {nbValidees} sur {stage.etapes.length}
          </span>
        </div>
        <ListeEtapes etapes={stage.etapes} />
      </section>
    </>
  )
}

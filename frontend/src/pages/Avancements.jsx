import { useEffect, useState } from 'react'
import { getAvancements, getMonStage } from '../api/index.js'
import FormulaireAvancement from '../components/FormulaireAvancement.jsx'
import TitrePage from '../components/TitrePage.jsx'
import { formaterDate } from '../utils/format.js'

export default function Avancements() {
  const [etapes, setEtapes] = useState([])
  const [avancements, setAvancements] = useState(null)
  const [erreur, setErreur] = useState(null)
  const [formulaireOuvert, setFormulaireOuvert] = useState(false)
  const [message, setMessage] = useState(null)

  useEffect(() => {
    // Les deux appels partent en même temps ; on attend que les deux finissent.
    Promise.all([getMonStage(), getAvancements()])
      .then(([stage, liste]) => {
        setEtapes(stage.etapes)
        setAvancements(liste)
      })
      .catch((e) => setErreur(e.message))
  }, [])

  function ouvrir() {
    setMessage(null)
    setFormulaireOuvert(true)
  }

  function ajouter(nouveau) {
    setAvancements([...avancements, nouveau])
    setFormulaireOuvert(false)
    setMessage('Avancement enregistré.')
  }

  if (erreur) return <p role="alert">Impossible de charger les avancements : {erreur}</p>
  if (!avancements) return <p>Chargement…</p>

  // Le pourcentage ne baisse jamais (règle métier 7) : le plus grand est l'actuel.
  const actuel = Math.max(0, ...avancements.map((a) => a.pourcentage))
  const plusRecentsDAbord = [...avancements].sort((a, b) => b.id - a.id)

  return (
    <>
      <TitrePage titre="Avancements">Dites à votre encadrant où vous en êtes.</TitrePage>

      <section className="carte">
        <div className="carte-titre">
          <h2>Avancement actuel</h2>
          <strong className="pourcentage">{actuel} %</strong>
        </div>
        <progress max="100" value={actuel} aria-label="Avancement actuel du stage" />
      </section>

      {message && (
        <p className="message message-succes" role="status">
          {message}
        </p>
      )}

      {formulaireOuvert ? (
        <section className="carte">
          <h2>Déclarer un avancement</h2>
          <FormulaireAvancement
            etapes={etapes}
            actuel={actuel}
            onAjout={ajouter}
            onFermer={() => setFormulaireOuvert(false)}
          />
        </section>
      ) : (
        <button type="button" className="bouton-ajout" onClick={ouvrir}>
          + Déclarer un avancement
        </button>
      )}

      <section className="carte">
        <h2>Historique</h2>
        {avancements.length === 0 ? (
          <p className="discret">Aucun avancement déclaré pour le moment.</p>
        ) : (
          <ul className="etapes">
            {plusRecentsDAbord.map((avancement) => (
              <li key={avancement.id} className="etape">
                <div className="etape-corps">
                  <p>{avancement.description}</p>
                  <p className="discret">
                    {formaterDate(avancement.date)}
                    {avancement.etapeTitre && ` · ${avancement.etapeTitre}`}
                  </p>
                </div>
                <strong>{avancement.pourcentage} %</strong>
              </li>
            ))}
          </ul>
        )}
      </section>
    </>
  )
}

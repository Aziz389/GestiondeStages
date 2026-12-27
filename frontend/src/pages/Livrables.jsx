import { useEffect, useState } from 'react'
import { getLivrables, getMonStage } from '../api/index.js'
import FormulaireLivrable from '../components/FormulaireLivrable.jsx'
import TitrePage from '../components/TitrePage.jsx'
import { formaterDate } from '../utils/format.js'

export default function Livrables() {
  const [etapes, setEtapes] = useState([])
  const [livrables, setLivrables] = useState(null)
  const [erreur, setErreur] = useState(null)

  useEffect(() => {
    Promise.all([getMonStage(), getLivrables()])
      .then(([stage, liste]) => {
        setEtapes(stage.etapes)
        setLivrables(liste)
      })
      .catch((e) => setErreur(e.message))
  }, [])

  if (erreur) return <p role="alert">Impossible de charger les livrables : {erreur}</p>
  if (!livrables) return <p>Chargement…</p>

  const plusRecentsDAbord = [...livrables].sort((a, b) => b.id - a.id)

  return (
    <>
      <TitrePage titre="Livrables">Partagez vos documents avec un lien.</TitrePage>

      <div className="deux-colonnes">
        <section className="carte">
          <h2>Déposer un livrable</h2>
          <FormulaireLivrable
            etapes={etapes}
            onAjout={(nouveau) => setLivrables([...livrables, nouveau])}
          />
        </section>

        <section className="carte">
          <h2>Livrables déposés</h2>
          {livrables.length === 0 ? (
            <p className="discret">Aucun livrable déposé pour le moment.</p>
          ) : (
            <ul className="etapes">
              {plusRecentsDAbord.map((livrable) => (
                <li key={livrable.id} className="etape">
                  <div className="etape-corps">
                    {/* Nouvel onglet ; noreferrer : le site ouvert ne sait pas d'où l'on vient */}
                    <a href={livrable.lien} target="_blank" rel="noreferrer">
                      {livrable.titre}
                    </a>
                    {livrable.description && <p>{livrable.description}</p>}
                    <p className="discret">
                      Déposé le {formaterDate(livrable.dateDepot)}
                      {livrable.etapeTitre && ` · ${livrable.etapeTitre}`}
                    </p>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </section>
      </div>
    </>
  )
}

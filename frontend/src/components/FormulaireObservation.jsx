import { useEffect, useState } from 'react'
import { ajouterObservation } from '../api/observationApi.js'
import { getReunions } from '../api/reunionApi.js'
import { formaterDateHeure } from '../utils/format.js'

export default function FormulaireObservation({ stageId, onAjout, onFermer }) {
  const [valeurs, setValeurs] = useState({ type: 'OBSERVATION', contenu: '', reunionId: '' })
  const [reunions, setReunions] = useState([])
  const [erreur, setErreur] = useState(null)
  const [envoiEnCours, setEnvoiEnCours] = useState(false)

  // Chargées à l'ouverture du formulaire : une réunion tout juste planifiée y est.
  useEffect(() => {
    getReunions(stageId)
      .then((liste) => setReunions(liste.filter((r) => r.statut !== 'ANNULEE')))
      .catch(setErreur)
  }, [stageId])

  function modifier(evenement) {
    const { name, value } = evenement.target
    setValeurs({ ...valeurs, [name]: value })
  }

  async function envoyer(evenement) {
    evenement.preventDefault()
    setErreur(null)
    setEnvoiEnCours(true)
    try {
      onAjout(
        await ajouterObservation(stageId, {
          ...valeurs,
          reunionId: valeurs.reunionId ? Number(valeurs.reunionId) : null,
        }),
      )
    } catch (e) {
      setErreur(e)
    } finally {
      setEnvoiEnCours(false)
    }
  }

  return (
    <form className="formulaire" onSubmit={envoyer}>
      {erreur && (
        <p className="message message-erreur" role="alert">
          {erreur.message}
        </p>
      )}
      <div className="champs-ligne">
        <div className="champ">
          <label htmlFor="type">Type</label>
          <select id="type" name="type" value={valeurs.type} onChange={modifier}>
            <option value="OBSERVATION">Observation</option>
            <option value="RECOMMANDATION">Recommandation</option>
          </select>
        </div>
        <div className="champ">
          <label htmlFor="reunionId">Réunion concernée (facultatif)</label>
          <select
            id="reunionId"
            name="reunionId"
            value={valeurs.reunionId}
            onChange={modifier}
          >
            <option value="">Aucune</option>
            {reunions.map((reunion) => (
              <option key={reunion.id} value={reunion.id}>
                {formaterDateHeure(reunion.dateHeure)}
              </option>
            ))}
          </select>
        </div>
      </div>
      <div className="champ">
        <label htmlFor="contenu">Contenu</label>
        <textarea
          id="contenu"
          name="contenu"
          rows="4"
          maxLength={2000}
          required
          value={valeurs.contenu}
          onChange={modifier}
        />
        {erreur?.champs?.contenu && (
          <span className="champ-erreur">Ce champ {erreur.champs.contenu}</span>
        )}
      </div>
      <div className="boutons">
        <button type="submit" disabled={envoiEnCours}>
          {envoiEnCours ? 'Envoi…' : 'Ajouter'}
        </button>
        <button type="button" className="bouton-secondaire" onClick={onFermer}>
          Fermer
        </button>
      </div>
    </form>
  )
}

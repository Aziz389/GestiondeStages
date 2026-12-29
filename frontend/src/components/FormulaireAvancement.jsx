import { useState } from 'react'
import { declarerAvancement } from '../api/index.js'

// « actuel » : dernier pourcentage déclaré. On part de lui, car il ne peut pas baisser.
export default function FormulaireAvancement({ etapes, actuel, onAjout }) {
  const [valeurs, setValeurs] = useState({ description: '', pourcentage: actuel, etapeId: '' })
  const [erreur, setErreur] = useState(null)
  const [succes, setSucces] = useState(false)
  const [envoiEnCours, setEnvoiEnCours] = useState(false)

  // Un seul gestionnaire pour tous les champs : « name » dit lequel a changé.
  function modifier(evenement) {
    const { name, value } = evenement.target
    setValeurs({ ...valeurs, [name]: value })
    setSucces(false)
  }

  async function envoyer(evenement) {
    evenement.preventDefault() // empêche le navigateur de recharger la page
    setErreur(null)
    setSucces(false)
    setEnvoiEnCours(true)
    try {
      // Un champ HTML donne toujours du texte : on convertit en nombres.
      const nouveau = await declarerAvancement({
        description: valeurs.description,
        pourcentage: Number(valeurs.pourcentage),
        etapeId: valeurs.etapeId ? Number(valeurs.etapeId) : null,
      })
      onAjout(nouveau)
      setValeurs({ description: '', pourcentage: nouveau.pourcentage, etapeId: '' })
      setSucces(true)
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
      {succes && (
        <p className="message message-succes" role="status">
          Avancement enregistré.
        </p>
      )}

      <div className="champ">
        <label htmlFor="description">Qu’avez-vous fait ?</label>
        <textarea
          id="description"
          name="description"
          rows="4"
          maxLength={2000}
          required
          value={valeurs.description}
          onChange={modifier}
        />
        {erreur?.champs?.description && (
          <span className="champ-erreur">Ce champ {erreur.champs.description}</span>
        )}
      </div>

      <div className="champ">
        <label htmlFor="pourcentage">Où en est votre stage au total ?</label>
        {/* Le curseur et la case modifient la même valeur : au choix. */}
        <div className="curseur">
          <input
            name="pourcentage"
            type="range"
            aria-label="Avancement total, avec le curseur"
            min={actuel}
            max="100"
            value={valeurs.pourcentage === '' ? actuel : valeurs.pourcentage}
            onChange={modifier}
          />
          <input
            id="pourcentage"
            name="pourcentage"
            type="number"
            min={actuel}
            max="100"
            required
            value={valeurs.pourcentage}
            onChange={modifier}
          />
          <span>%</span>
        </div>
        {erreur?.champs?.pourcentage && (
          <span className="champ-erreur">Ce champ {erreur.champs.pourcentage}</span>
        )}
      </div>

      <div className="champ">
        <label htmlFor="etapeId">Étape concernée (facultatif)</label>
        <select id="etapeId" name="etapeId" value={valeurs.etapeId} onChange={modifier}>
          <option value="">Aucune en particulier</option>
          {etapes.map((etape) => (
            <option key={etape.id} value={etape.id}>
              {etape.titre}
            </option>
          ))}
        </select>
      </div>

      <button type="submit" disabled={envoiEnCours}>
        {envoiEnCours ? 'Envoi…' : "Déclarer l'avancement"}
      </button>
    </form>
  )
}

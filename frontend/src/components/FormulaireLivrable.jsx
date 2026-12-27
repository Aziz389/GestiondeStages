import { useState } from 'react'
import { deposerLivrable } from '../api/index.js'

const VIDE = { titre: '', lien: '', description: '', etapeId: '' }

// Même fonctionnement que FormulaireAvancement.
export default function FormulaireLivrable({ etapes, onAjout }) {
  const [valeurs, setValeurs] = useState(VIDE)
  const [erreur, setErreur] = useState(null)
  const [succes, setSucces] = useState(false)
  const [envoiEnCours, setEnvoiEnCours] = useState(false)

  function modifier(evenement) {
    const { name, value } = evenement.target
    setValeurs({ ...valeurs, [name]: value })
    setSucces(false)
  }

  async function envoyer(evenement) {
    evenement.preventDefault()
    setErreur(null)
    setSucces(false)
    setEnvoiEnCours(true)
    try {
      const nouveau = await deposerLivrable({
        ...valeurs,
        etapeId: valeurs.etapeId ? Number(valeurs.etapeId) : null,
      })
      onAjout(nouveau)
      setValeurs(VIDE)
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
          Livrable déposé.
        </p>
      )}

      <div className="champs-ligne">
        <div className="champ">
          <label htmlFor="titre">Nom du document</label>
          <input
            id="titre"
            name="titre"
            maxLength={255}
            required
            value={valeurs.titre}
            onChange={modifier}
          />
          {erreur?.champs?.titre && (
            <span className="champ-erreur">Ce champ {erreur.champs.titre}</span>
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
      </div>

      <div className="champ">
        <label htmlFor="lien">Lien du document</label>
        <input
          id="lien"
          name="lien"
          type="url"
          placeholder="https://…"
          maxLength={1000}
          required
          aria-describedby="aide-lien"
          value={valeurs.lien}
          onChange={modifier}
        />
        <span id="aide-lien" className="discret">
          Copiez le lien de partage (Google Drive, GitHub…) et collez-le ici.
        </span>
        {erreur?.champs?.lien && (
          <span className="champ-erreur">Ce champ {erreur.champs.lien}</span>
        )}
      </div>

      <div className="champ">
        <label htmlFor="description">Description (facultatif)</label>
        <textarea
          id="description"
          name="description"
          rows="3"
          maxLength={2000}
          value={valeurs.description}
          onChange={modifier}
        />
      </div>

      <button type="submit" disabled={envoiEnCours}>
        {envoiEnCours ? 'Envoi…' : 'Déposer le livrable'}
      </button>
    </form>
  )
}

import { useId, useState } from 'react'

const VIDE = { dateHeure: '', lieu: '', ordreDuJour: '' }

// Sert à planifier (sans « reunion ») et à modifier (avec « reunion »).
// « onEnvoyer » fait l'appel à l'API ; s'il échoue, l'erreur s'affiche ici.
export default function FormulaireReunion({ reunion, libelleBouton, onEnvoyer, onFermer }) {
  const [valeurs, setValeurs] = useState(
    reunion
      ? {
          // Le champ datetime-local attend 'AAAA-MM-JJTHH:mm', sans les secondes.
          dateHeure: reunion.dateHeure.slice(0, 16),
          lieu: reunion.lieu ?? '',
          ordreDuJour: reunion.ordreDuJour ?? '',
        }
      : VIDE,
  )
  const [erreur, setErreur] = useState(null)
  const [envoiEnCours, setEnvoiEnCours] = useState(false)
  const id = useId() // identifiant unique : plusieurs formulaires peuvent être ouverts

  function modifier(evenement) {
    const { name, value } = evenement.target
    setValeurs({ ...valeurs, [name]: value })
  }

  async function envoyer(evenement) {
    evenement.preventDefault()
    setErreur(null)
    setEnvoiEnCours(true)
    try {
      await onEnvoyer(valeurs)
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
          <label htmlFor={`${id}-date`}>Date et heure</label>
          <input
            id={`${id}-date`}
            name="dateHeure"
            type="datetime-local"
            required
            value={valeurs.dateHeure}
            onChange={modifier}
          />
          {erreur?.champs?.dateHeure && (
            <span className="champ-erreur">Ce champ {erreur.champs.dateHeure}</span>
          )}
        </div>
        <div className="champ">
          <label htmlFor={`${id}-lieu`}>Lieu (facultatif)</label>
          <input
            id={`${id}-lieu`}
            name="lieu"
            maxLength={255}
            value={valeurs.lieu}
            onChange={modifier}
          />
        </div>
      </div>
      <div className="champ">
        <label htmlFor={`${id}-ordre`}>Ordre du jour (facultatif)</label>
        <textarea
          id={`${id}-ordre`}
          name="ordreDuJour"
          rows="3"
          maxLength={2000}
          value={valeurs.ordreDuJour}
          onChange={modifier}
        />
      </div>
      <div className="boutons">
        <button type="submit" disabled={envoiEnCours}>
          {envoiEnCours ? 'Envoi…' : libelleBouton}
        </button>
        <button type="button" className="bouton-secondaire" onClick={onFermer}>
          Fermer
        </button>
      </div>
    </form>
  )
}

// Erreur renvoyée par l'API, au format JSON prévu pour l'issue #12 :
// { status, erreur, message, champs: { nomDuChamp: 'explication' } }
export class ErreurApi extends Error {
  constructor({ status, erreur, message, champs = {} }) {
    super(message)
    this.status = status
    this.erreur = erreur
    this.champs = champs
  }
}

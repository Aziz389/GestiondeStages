import { ErreurApi } from './erreurApi.js'

let quandSessionExpiree = () => {}

// App indique ici quoi faire quand l'API répond « pas connecté » : revenir à la connexion.
export function surSessionExpiree(action) {
  quandSessionExpiree = action
}

// Seul endroit du front qui utilise fetch. Renvoie le JSON de la réponse,
// ou lève une ErreurApi : les écrans traitent toutes les erreurs de la même façon.
export async function appeler(methode, url, corps) {
  const options = { method: methode, headers: { Accept: 'application/json' } }
  if (corps !== undefined) {
    options.headers['Content-Type'] = 'application/json'
    options.body = JSON.stringify(corps)
  }

  let reponse
  try {
    reponse = await fetch(url, options)
  } catch {
    throw injoignable(0) // aucune réponse : réseau coupé, serveur arrêté...
  }

  // fetch ne lève pas d'erreur pour un 404 ou un 409 : il faut vérifier « ok ».
  if (!reponse.ok) {
    const erreur = await lireErreur(reponse)
    if (erreur.erreur === 'NON_CONNECTE') quandSessionExpiree()
    throw erreur
  }
  return reponse.status === 204 ? null : reponse.json()
}

// Normalement un ErreurDTO. Sinon (page HTML du proxy, par exemple), message général.
async function lireErreur(reponse) {
  const erreur = await reponse.json().catch(() => null)
  return erreur?.erreur && erreur.message
    ? new ErreurApi({ ...erreur, status: reponse.status, champs: erreur.champs ?? {} })
    : injoignable(reponse.status)
}

function injoignable(status) {
  return new ErreurApi({
    status,
    erreur: 'SERVEUR_INDISPONIBLE',
    message: 'Le serveur ne répond pas correctement. Réessayez dans un moment.',
  })
}

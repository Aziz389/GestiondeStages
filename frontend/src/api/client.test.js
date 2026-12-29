// Lancer avec : npm test (outil de test intégré à Node, sans dépendance)
import assert from 'node:assert/strict'
import { afterEach, test } from 'node:test'
import { appeler, surSessionExpiree } from './client.js'
import * as fictive from './fictive/index.js'
import * as reelle from './reelle.js'

const fetchOriginal = globalThis.fetch
afterEach(() => {
  globalThis.fetch = fetchOriginal
})

// Remplace fetch par une réponse préparée et note l'appel reçu.
function simuler(corps, status = 200) {
  const appel = {}
  globalThis.fetch = async (url, options) => {
    Object.assign(appel, { url, ...options })
    return new Response(corps, { status })
  }
  return appel
}

test('envoie et lit du JSON', async () => {
  const appel = simuler('{"id": 7}', 201)

  const resultat = await reelle.declarerAvancement({ description: 'Travail', pourcentage: 40 })

  assert.deepEqual(resultat, { id: 7 })
  assert.equal(appel.method, 'POST')
  assert.equal(appel.url, '/api/etudiant/avancements')
  assert.equal(appel.headers['Content-Type'], 'application/json')
  assert.deepEqual(JSON.parse(appel.body), { description: 'Travail', pourcentage: 40 })
})

test('garde le message et les champs d’un ErreurDTO', async () => {
  simuler(
    JSON.stringify({
      status: 400,
      erreur: 'VALIDATION',
      message: 'Certains champs sont invalides',
      champs: { titre: 'ne doit pas être vide' },
    }),
    400,
  )

  await assert.rejects(appeler('POST', '/api/x', {}), {
    status: 400,
    erreur: 'VALIDATION',
    message: 'Certains champs sont invalides',
    champs: { titre: 'ne doit pas être vide' },
  })
})

test('une erreur qui n’est pas du JSON donne un message clair', async () => {
  simuler('<html>Bad Gateway</html>', 502)
  await assert.rejects(appeler('GET', '/api/x'), { status: 502, erreur: 'SERVEUR_INDISPONIBLE' })
})

test('un serveur arrêté donne un message clair', async () => {
  globalThis.fetch = async () => {
    throw new TypeError('fetch failed')
  }
  await assert.rejects(appeler('GET', '/api/x'), { status: 0, erreur: 'SERVEUR_INDISPONIBLE' })
})

test('une réponse 204 sans contenu donne null', async () => {
  globalThis.fetch = async () => new Response(null, { status: 204 })
  assert.equal(await appeler('DELETE', '/api/x'), null)
})

test('une session expirée prévient l’application, pas un mauvais mot de passe', async () => {
  let expirations = 0
  surSessionExpiree(() => expirations++)

  simuler('{"erreur": "IDENTIFIANTS_INVALIDES", "message": "Email ou mot de passe incorrect"}', 401)
  await assert.rejects(reelle.connecter({}), { message: 'Email ou mot de passe incorrect' })
  assert.equal(expirations, 0)

  simuler('{"erreur": "NON_CONNECTE", "message": "Vous devez être connecté"}', 401)
  await assert.rejects(reelle.getMonStage(), { status: 401 })
  assert.equal(expirations, 1)
  assert.equal(await reelle.getMoi(), null)
})

test('la déconnexion réussit aussi si la session était déjà fermée, pas si le serveur est arrêté', async () => {
  const appel = {}
  globalThis.fetch = async (url, options) => {
    Object.assign(appel, { url, ...options })
    return new Response(null, { status: 204 })
  }
  await reelle.deconnecter()
  assert.equal(appel.method, 'POST')
  assert.equal(appel.url, '/api/auth/logout')

  simuler('{"erreur": "NON_CONNECTE", "message": "Vous devez être connecté"}', 401)
  await reelle.deconnecter()

  simuler('<html>Bad Gateway</html>', 502)
  await assert.rejects(reelle.deconnecter(), { erreur: 'SERVEUR_INDISPONIBLE' })
})

test('les versions fictive et réelle ont les mêmes fonctions', () => {
  assert.deepEqual(Object.keys(reelle).sort(), Object.keys(fictive).sort())
})

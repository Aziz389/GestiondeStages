import { ErreurApi } from '../erreurApi.js'

const COMPTES = [
  { id: 1, prenom: 'Amine', nom: 'Exemple', email: 'etudiant@exemple.tn', role: 'ETUDIANT' },
  { id: 2, prenom: 'Leila', nom: 'Exemple', email: 'enseignant@exemple.tn', role: 'ENSEIGNANT' },
]

export const AIDE_CONNEXION =
  'Données fictives : utilisez etudiant@exemple.tn ou enseignant@exemple.tn, avec n’importe quel mot de passe.'

// Comme au premier passage : personne n'est connecté.
export async function getMoi() {
  return null
}

// Rien à fermer : il n'y a pas de serveur.
export async function deconnecter() {}

export async function connecter({ email }) {
  const compte = COMPTES.find((c) => c.email === email.trim().toLowerCase())
  if (!compte) {
    throw new ErreurApi({
      status: 401,
      erreur: 'IDENTIFIANTS_INVALIDES',
      message: 'Email ou mot de passe incorrect',
    })
  }
  return compte
}

import { useEffect, useState } from 'react'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router'
import { getMoi, surSessionExpiree } from './api/index.js'
import Espace from './components/Espace.jsx'
import Avancements from './pages/Avancements.jsx'
import Connexion from './pages/Connexion.jsx'
import DetailStage from './pages/DetailStage.jsx'
import Livrables from './pages/Livrables.jsx'
import MesEtudiants from './pages/MesEtudiants.jsx'
import MonStage from './pages/MonStage.jsx'
import Observations from './pages/Observations.jsx'

const LIENS_ETUDIANT = [
  { adresse: '/etudiant/stage', libelle: 'Mon stage', icone: 'stage' },
  { adresse: '/etudiant/avancements', libelle: 'Avancements', icone: 'avancement' },
  { adresse: '/etudiant/livrables', libelle: 'Livrables', icone: 'livrable' },
  { adresse: '/etudiant/observations', libelle: 'Observations', icone: 'observation' },
]

const LIENS_ENSEIGNANT = [
  { adresse: '/enseignant/etudiants', libelle: 'Mes étudiants', icone: 'etudiants' },
]

export default function App() {
  // undefined : on ne sait pas encore ; null : personne n'est connecté.
  const [utilisateur, setUtilisateur] = useState(undefined)
  const [erreur, setErreur] = useState(null)

  useEffect(() => {
    surSessionExpiree(() => setUtilisateur(null))
    // Après un rechargement de la page, la session du serveur existe peut-être encore.
    getMoi().then(setUtilisateur).catch(setErreur)
  }, [])

  if (erreur) return <p role="alert">{erreur.message}</p>
  if (utilisateur === undefined) return <p>Chargement…</p>
  if (utilisateur === null) return <Connexion onConnexion={setUtilisateur} />

  const cadre = (liens) => (
    <Espace liens={liens} utilisateur={utilisateur} onChangerCompte={() => setUtilisateur(null)} />
  )

  // On ne déclare que les pages du rôle connecté. C'est un confort d'affichage :
  // la vraie protection est dans l'API, qui répond 401 ou 403.
  return (
    <BrowserRouter>
      <Routes>
        {utilisateur.role === 'ETUDIANT' && (
          <Route path="/etudiant" element={cadre(LIENS_ETUDIANT)}>
            <Route path="stage" element={<MonStage />} />
            <Route path="avancements" element={<Avancements />} />
            <Route path="livrables" element={<Livrables />} />
            <Route path="observations" element={<Observations />} />
          </Route>
        )}

        {utilisateur.role === 'ENSEIGNANT' && (
          <Route path="/enseignant" element={cadre(LIENS_ENSEIGNANT)}>
            <Route path="etudiants" element={<MesEtudiants />} />
            <Route path="stages/:id" element={<DetailStage />} />
          </Route>
        )}

        {utilisateur.role === 'ADMIN' && (
          <Route path="/admin" element={cadre([])}>
            <Route
              index
              element={
                <p className="carte">
                  L’administration se fait dans les pages web de l’application, pas dans cette
                  interface.
                </p>
              }
            />
          </Route>
        )}

        {/* Toute autre adresse ramène à l'accueil du rôle connecté */}
        <Route path="*" element={<Navigate to={ACCUEIL[utilisateur.role]} replace />} />
      </Routes>
    </BrowserRouter>
  )
}

const ACCUEIL = {
  ETUDIANT: '/etudiant/stage',
  ENSEIGNANT: '/enseignant/etudiants',
  ADMIN: '/admin',
}

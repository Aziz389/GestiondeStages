import { BrowserRouter, Navigate, Route, Routes } from 'react-router'
import Espace from './components/Espace.jsx'
import Avancements from './pages/Avancements.jsx'
import DetailStage from './pages/DetailStage.jsx'
import Livrables from './pages/Livrables.jsx'
import MesEtudiants from './pages/MesEtudiants.jsx'
import MonStage from './pages/MonStage.jsx'
import Observations from './pages/Observations.jsx'

const LIENS_ETUDIANT = [
  { adresse: '/etudiant/stage', libelle: 'Mon stage' },
  { adresse: '/etudiant/avancements', libelle: 'Avancements' },
  { adresse: '/etudiant/livrables', libelle: 'Livrables' },
  { adresse: '/etudiant/observations', libelle: 'Observations' },
]

const LIENS_ENSEIGNANT = [{ adresse: '/enseignant/etudiants', libelle: 'Mes étudiants' }]

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route
          path="/etudiant"
          element={
            <Espace
              titre="Espace étudiant"
              liens={LIENS_ETUDIANT}
              autreEspace={{ adresse: '/enseignant/etudiants', libelle: 'Voir l’espace enseignant' }}
            />
          }
        >
          <Route path="stage" element={<MonStage />} />
          <Route path="avancements" element={<Avancements />} />
          <Route path="livrables" element={<Livrables />} />
          <Route path="observations" element={<Observations />} />
        </Route>

        <Route
          path="/enseignant"
          element={
            <Espace
              titre="Espace enseignant"
              liens={LIENS_ENSEIGNANT}
              autreEspace={{ adresse: '/etudiant/stage', libelle: 'Voir l’espace étudiant' }}
            />
          }
        >
          <Route path="etudiants" element={<MesEtudiants />} />
          <Route path="stages/:id" element={<DetailStage />} />
        </Route>

        {/* Toute autre adresse ramène à « Mon stage » */}
        <Route path="*" element={<Navigate to="/etudiant/stage" replace />} />
      </Routes>
    </BrowserRouter>
  )
}

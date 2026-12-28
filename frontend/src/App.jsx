import { BrowserRouter, Navigate, Route, Routes } from 'react-router'
import Espace from './components/Espace.jsx'
import Avancements from './pages/Avancements.jsx'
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
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/etudiant" element={<Espace liens={LIENS_ETUDIANT} />}>
          {/* index : la page ouverte quand l'adresse est juste /etudiant */}
          <Route index element={<Navigate to="stage" replace />} />
          <Route path="stage" element={<MonStage />} />
          <Route path="avancements" element={<Avancements />} />
          <Route path="livrables" element={<Livrables />} />
          <Route path="observations" element={<Observations />} />
        </Route>

        <Route path="/enseignant" element={<Espace liens={LIENS_ENSEIGNANT} />}>
          <Route index element={<Navigate to="etudiants" replace />} />
          <Route path="etudiants" element={<MesEtudiants />} />
          <Route path="stages/:id" element={<DetailStage />} />
        </Route>

        {/* Toute autre adresse ramène à « Mon stage » */}
        <Route path="*" element={<Navigate to="/etudiant/stage" replace />} />
      </Routes>
    </BrowserRouter>
  )
}

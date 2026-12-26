import { BrowserRouter, Navigate, NavLink, Route, Routes } from 'react-router'
import Avancements from './pages/Avancements.jsx'
import Livrables from './pages/Livrables.jsx'
import MonStage from './pages/MonStage.jsx'
import Observations from './pages/Observations.jsx'

export default function App() {
  return (
    <BrowserRouter>
      <header className="entete">
        <strong>Gestion des stages</strong>
        <span>Espace étudiant</span>
      </header>
      <nav className="menu" aria-label="Menu principal">
        <NavLink to="/etudiant/stage">Mon stage</NavLink>
        <NavLink to="/etudiant/avancements">Avancements</NavLink>
        <NavLink to="/etudiant/livrables">Livrables</NavLink>
        <NavLink to="/etudiant/observations">Observations</NavLink>
      </nav>
      <main className="contenu">
        <Routes>
          <Route path="/etudiant/stage" element={<MonStage />} />
          <Route path="/etudiant/avancements" element={<Avancements />} />
          <Route path="/etudiant/livrables" element={<Livrables />} />
          <Route path="/etudiant/observations" element={<Observations />} />
          {/* Toute autre adresse ramène à « Mon stage » */}
          <Route path="*" element={<Navigate to="/etudiant/stage" replace />} />
        </Routes>
      </main>
    </BrowserRouter>
  )
}

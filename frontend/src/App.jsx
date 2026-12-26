import { BrowserRouter, Navigate, NavLink, Route, Routes } from 'react-router'
import Avancements from './pages/Avancements.jsx'
import MonStage from './pages/MonStage.jsx'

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
      </nav>
      <main className="contenu">
        <Routes>
          <Route path="/etudiant/stage" element={<MonStage />} />
          <Route path="/etudiant/avancements" element={<Avancements />} />
          {/* Toute autre adresse ramène à « Mon stage » */}
          <Route path="*" element={<Navigate to="/etudiant/stage" replace />} />
        </Routes>
      </main>
    </BrowserRouter>
  )
}

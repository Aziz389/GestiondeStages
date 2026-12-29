// Petites icônes du menu, dessinées en SVG : pas de bibliothèque à installer.
const DESSINS = {
  stage: 'M4 8h16v11H4zM9 8V5h6v3M4 13h16',
  avancement: 'M4 20h16M7 16v-4M12 16V8M17 16V4',
  livrable: 'M7 3h7l4 4v14H7zM14 3v4h4M10 12h5M10 16h5',
  observation: 'M4 5h16v11H10l-4 4v-4H4zM8 9h8M8 12h5',
  etudiants: 'M9 11a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7M3 20c0-4 2.5-6 6-6s6 2 6 6M16 4.5a3.5 3.5 0 0 1 0 6.5M18 14.5c2 .8 3 2.7 3 5.5',
}

// aria-hidden : le texte du lien suffit aux lecteurs d'écran.
export default function Icone({ nom }) {
  return (
    <svg className="icone" viewBox="0 0 24 24" aria-hidden="true">
      <path d={DESSINS[nom]} />
    </svg>
  )
}

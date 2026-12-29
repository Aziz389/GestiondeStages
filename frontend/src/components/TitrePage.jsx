// Titre d'une page et une phrase qui dit à quoi elle sert.
export default function TitrePage({ titre, children }) {
  return (
    <div className="titre-page">
      <h1>{titre}</h1>
      <p className="discret">{children}</p>
    </div>
  )
}

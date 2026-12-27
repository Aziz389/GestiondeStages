const DATE_LONGUE = new Intl.DateTimeFormat('fr-FR', { dateStyle: 'long' })

// '2026-10-05' (LocalDate envoyé par Java) -> '5 octobre 2026'
// Accepte aussi un LocalDateTime ('2026-10-05T10:00:00') : on garde la date.
export function formaterDate(date) {
  if (!date) return '—'
  const [annee, mois, jour] = date.slice(0, 10).split('-').map(Number)
  return DATE_LONGUE.format(new Date(annee, mois - 1, jour)) // en JavaScript, janvier = 0
}

// '2026-11-18T10:00:00' (LocalDateTime envoyé par Java) -> '18 novembre 2026 à 10:00'
export function formaterDateHeure(dateHeure) {
  return `${formaterDate(dateHeure)} à ${dateHeure.slice(11, 16)}`
}

// Vrai si la date est avant aujourd'hui. 'en-CA' donne AAAA-MM-JJ, qui se compare comme du texte.
export function estPassee(date) {
  return date < new Date().toLocaleDateString('en-CA')
}

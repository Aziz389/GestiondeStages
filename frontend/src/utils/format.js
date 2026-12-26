// '2026-10-05' (LocalDate envoyé par Java) -> '05/10/2026'
// Accepte aussi un LocalDateTime ('2026-10-05T10:00:00') : on garde la date.
export function formaterDate(date) {
  if (!date) return '—'
  const [annee, mois, jour] = date.slice(0, 10).split('-')
  return `${jour}/${mois}/${annee}`
}

// '2026-11-18T10:00:00' (LocalDateTime envoyé par Java) -> '18/11/2026 à 10:00'
export function formaterDateHeure(dateHeure) {
  return `${formaterDate(dateHeure)} à ${dateHeure.slice(11, 16)}`
}

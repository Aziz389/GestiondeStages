// '2026-10-05' (LocalDate envoyé par Java) -> '05/10/2026'
// Accepte aussi un LocalDateTime ('2026-10-05T10:00:00') : on garde la date.
export function formaterDate(date) {
  if (!date) return '—'
  const [annee, mois, jour] = date.slice(0, 10).split('-')
  return `${jour}/${mois}/${annee}`
}

// '2026-10-05' (LocalDate envoyé par Java) -> '05/10/2026'
export function formaterDate(date) {
  if (!date) return '—'
  const [annee, mois, jour] = date.split('-')
  return `${jour}/${mois}/${annee}`
}

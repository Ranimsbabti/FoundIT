// petits outils d'affichage

export const TYPES = { PERDU: 'Perdu', TROUVE: 'Trouvé' }

export const STATUTS = { ACTIVE: 'Active', RESOLU: 'Résolue' }

export const TYPES_CONTACT = {
  TELEPHONE: 'Téléphone',
  WHATSAPP: 'WhatsApp',
  INSTAGRAM: 'Instagram',
  FACEBOOK: 'Facebook',
}

// rôles qu'on peut choisir a l'inscription (pas ADMIN ni VISITEUR)
export const ROLES = {
  ETUDIANT: 'Étudiant',
  ENSEIGNANT: 'Enseignant',
  PERSONNEL: 'Personnel',
}

// "2026-12-10" -> "10/12/2026" (sans passer par Date pour eviter les decalages de fuseau)
export function formatDate(date) {
  if (!date) return ''
  const [a, m, j] = date.substring(0, 10).split('-')
  return `${j}/${m}/${a}`
}

// "2026-12-10T14:32:00" -> "10/12/2026 à 14:32"
export function formatDateHeure(dateHeure) {
  if (!dateHeure) return ''
  return formatDate(dateHeure) + ' à ' + dateHeure.substring(11, 16)
}

export function aujourdhui() {
  const d = new Date()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const j = String(d.getDate()).padStart(2, '0')
  return `${d.getFullYear()}-${m}-${j}`
}

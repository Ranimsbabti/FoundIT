import { TYPES } from '../utils'

// le "coup de tampon" PERDU (encre rouge) ou TROUVE (encre bleue)
export default function Tampon({ type, className = '' }) {
  const couleur = type === 'PERDU' ? 'tampon-perdu' : 'tampon-trouve'
  return <span className={`tampon ${couleur} ${className}`}>{TYPES[type]}</span>
}

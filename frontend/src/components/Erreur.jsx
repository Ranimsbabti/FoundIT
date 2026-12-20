// affiche un message d'erreur (ou rien)
export default function Erreur({ message }) {
  if (!message) return null
  return <div className="alerte">{message}</div>
}

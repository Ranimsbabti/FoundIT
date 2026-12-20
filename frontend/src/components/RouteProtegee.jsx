import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../AuthContext'

// redirige vers /connexion si on n'est pas connecte (et vers l'accueil si la page est admin)
export default function RouteProtegee({ children, admin = false }) {
  const { user, chargement, estAdmin } = useAuth()
  const location = useLocation()

  if (chargement) return <p>Chargement...</p>

  if (!user) {
    return <Navigate to="/connexion" state={{ from: location.pathname }} replace />
  }
  if (admin && !estAdmin) {
    return <Navigate to="/" replace />
  }
  return children
}

import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext'
import Logo from './Logo'

export default function Navbar() {
  const { user, logout, estAdmin } = useAuth()
  const navigate = useNavigate()

  async function seDeconnecter() {
    await logout()
    navigate('/')
  }

  return (
    <header className="navbar">
      <div className="container navbar-contenu">
        <Link to="/" className="logo-lien"><Logo /></Link>

        <nav className="liens">
          <NavLink to="/" end>Annonces</NavLink>
          {user && <NavLink to="/publier">Déclarer un objet</NavLink>}
          {user && <NavLink to="/mes-annonces">Mes annonces</NavLink>}
          {estAdmin && <NavLink to="/administration">Administration</NavLink>}
        </nav>

        <div className="liens">
          {user ? (
            <>
              <NavLink to="/profil">{user.prenom} {user.nom}</NavLink>
              <button className="btn-lien" onClick={seDeconnecter}>Déconnexion</button>
            </>
          ) : (
            <>
              <NavLink to="/connexion">Connexion</NavLink>
              <NavLink to="/inscription">Inscription</NavLink>
            </>
          )}
        </div>
      </div>
    </header>
  )
}

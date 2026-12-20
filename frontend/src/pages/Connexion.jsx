import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext'
import Erreur from '../components/Erreur'

export default function Connexion() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  // page demandee avant d'etre redirige ici
  const apres = location.state && location.state.from ? location.state.from : '/'

  const [email, setEmail] = useState('')
  const [motDePasse, setMotDePasse] = useState('')
  const [erreur, setErreur] = useState('')

  async function envoyer(e) {
    e.preventDefault()
    try {
      await login(email, motDePasse)
      navigate(apres, { replace: true })
    } catch (err) {
      setErreur(err.message)
    }
  }

  return (
    <form className="formulaire" onSubmit={envoyer}>
      <h1>Connexion</h1>
      <Erreur message={erreur} />

      <label>Email</label>
      <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />

      <label>Mot de passe</label>
      <input type="password" value={motDePasse} onChange={(e) => setMotDePasse(e.target.value)} required />

      <div className="actions">
        <button type="submit" className="btn btn-principal">Se connecter</button>
      </div>
      <p className="petit">Pas encore de compte ? <Link to="/inscription">Inscrivez-vous</Link></p>
    </form>
  )
}

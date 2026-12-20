import { useState } from 'react'
import { api } from '../api'
import { useAuth } from '../AuthContext'
import Erreur from '../components/Erreur'
import { ROLES } from '../utils'

export default function Profil() {
  const { user, setUser } = useAuth()
  const [form, setForm] = useState({
    nom: user.nom || '',
    prenom: user.prenom || '',
    faculte: user.faculte || '',
    departement: user.departement || '',
  })
  const [erreur, setErreur] = useState('')
  const [message, setMessage] = useState('')

  function changer(e) {
    setForm({ ...form, [e.target.name]: e.target.value })
    setMessage('')
  }

  async function envoyer(e) {
    e.preventDefault()
    try {
      const u = await api.put('/api/utilisateurs/me', form)
      setUser(u)
      setErreur('')
      setMessage('Profil mis à jour.')
    } catch (err) {
      setErreur(err.message)
    }
  }

  return (
    <form className="formulaire" onSubmit={envoyer}>
      <h1>Mon profil</h1>
      <p className="gris">{user.email} - {ROLES[user.role] || user.role}</p>

      <Erreur message={erreur} />
      {message && <div className="succes">{message}</div>}

      <div className="deux-colonnes">
        <div>
          <label>Prénom</label>
          <input name="prenom" value={form.prenom} onChange={changer} />
        </div>
        <div>
          <label>Nom</label>
          <input name="nom" value={form.nom} onChange={changer} />
        </div>
      </div>

      <div className="deux-colonnes">
        <div>
          <label>Faculté</label>
          <input name="faculte" value={form.faculte} onChange={changer} />
        </div>
        <div>
          <label>Département</label>
          <input name="departement" value={form.departement} onChange={changer} />
        </div>
      </div>

      <div className="actions">
        <button type="submit" className="btn btn-principal">Enregistrer</button>
      </div>
    </form>
  )
}

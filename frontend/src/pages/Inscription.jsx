import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../AuthContext'
import Erreur from '../components/Erreur'
import { ROLES } from '../utils'

export default function Inscription() {
  const { login } = useAuth()
  const navigate = useNavigate()

  const [form, setForm] = useState({
    nom: '', prenom: '', email: '', motDePasse: '', faculte: '', departement: '', role: 'ETUDIANT',
  })
  const [erreur, setErreur] = useState('')
  const [erreursChamps, setErreursChamps] = useState({})

  function changer(e) {
    setForm({ ...form, [e.target.name]: e.target.value })
    // on enleve l'erreur du champ des qu'on le modifie
    setErreursChamps({ ...erreursChamps, [e.target.name]: undefined })
  }

  async function envoyer(e) {
    e.preventDefault()
    setErreur('')
    setErreursChamps({})
    try {
      await api.post('/api/auth/register', form)
      // on connecte directement le nouvel utilisateur
      await login(form.email, form.motDePasse)
      navigate('/')
    } catch (err) {
      setErreur(err.message)
      setErreursChamps(err.errors || {})
    }
  }

  const erreurChamp = (nom) => erreursChamps[nom] && <span className="erreur-champ">{erreursChamps[nom]}</span>

  return (
    <form className="formulaire" onSubmit={envoyer}>
      <h1>Inscription</h1>
      <Erreur message={erreur} />

      <div className="deux-colonnes">
        <div>
          <label>Prénom *</label>
          <input name="prenom" value={form.prenom} onChange={changer} />
          {erreurChamp('prenom')}
        </div>
        <div>
          <label>Nom *</label>
          <input name="nom" value={form.nom} onChange={changer} />
          {erreurChamp('nom')}
        </div>
      </div>

      <label>Email *</label>
      <input type="email" name="email" value={form.email} onChange={changer} />
      {erreurChamp('email')}

      <label>Mot de passe * (6 caractères minimum)</label>
      <input type="password" name="motDePasse" value={form.motDePasse} onChange={changer} />
      {erreurChamp('motDePasse')}

      <label>Je suis *</label>
      <select name="role" value={form.role} onChange={changer}>
        {Object.entries(ROLES).map(([code, libelle]) => <option key={code} value={code}>{libelle}</option>)}
      </select>

      <div className="deux-colonnes">
        <div>
          <label>Faculté *</label>
          <input name="faculte" value={form.faculte} onChange={changer} />
          {erreurChamp('faculte')}
        </div>
        <div>
          <label>Département</label>
          <input name="departement" value={form.departement} onChange={changer} />
        </div>
      </div>

      <div className="actions">
        <button type="submit" className="btn btn-principal">Créer mon compte</button>
      </div>
      <p className="petit">Déjà inscrit ? <Link to="/connexion">Connectez-vous</Link></p>
    </form>
  )
}

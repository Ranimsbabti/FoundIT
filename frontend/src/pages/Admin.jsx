import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'
import Erreur from '../components/Erreur'
import { TYPES, STATUTS, ROLES, formatDate, formatDateHeure } from '../utils'

// page admin avec 4 onglets
export default function Admin() {
  const [onglet, setOnglet] = useState('stats')

  return (
    <div>
      <h1>Administration</h1>
      <div className="onglets">
        <button className={onglet === 'stats' ? 'actif' : ''} onClick={() => setOnglet('stats')}>Statistiques</button>
        <button className={onglet === 'signalements' ? 'actif' : ''} onClick={() => setOnglet('signalements')}>Signalements</button>
        <button className={onglet === 'annonces' ? 'actif' : ''} onClick={() => setOnglet('annonces')}>Annonces</button>
        <button className={onglet === 'utilisateurs' ? 'actif' : ''} onClick={() => setOnglet('utilisateurs')}>Utilisateurs</button>
      </div>

      {onglet === 'stats' && <Statistiques />}
      {onglet === 'signalements' && <Signalements />}
      {onglet === 'annonces' && <Annonces />}
      {onglet === 'utilisateurs' && <Utilisateurs />}
    </div>
  )
}

function Statistiques() {
  const [stats, setStats] = useState(null)
  const [erreur, setErreur] = useState('')

  useEffect(() => {
    api.get('/admin/statistiques').then(setStats).catch((e) => setErreur(e.message))
  }, [])

  if (erreur) return <Erreur message={erreur} />
  if (!stats) return <p>Chargement...</p>

  return (
    <div>
      <div className="chiffres">
        <div className="chiffre"><b>{stats.totalAnnonces}</b><span>annonces</span></div>
        <div className="chiffre"><b>{stats.parType.PERDU || 0}</b><span>perdues</span></div>
        <div className="chiffre"><b>{stats.parType.TROUVE || 0}</b><span>trouvées</span></div>
        <div className="chiffre"><b>{stats.tauxResolution} %</b><span>résolues</span></div>
      </div>

      <h3>Annonces par catégorie</h3>
      <table className="tableau">
        <thead><tr><th>Catégorie</th><th>Nombre</th></tr></thead>
        <tbody>
          {Object.entries(stats.parCategorie).map(([cat, nb]) => (
            <tr key={cat}><td>{cat}</td><td>{nb}</td></tr>
          ))}
        </tbody>
      </table>

      <h3>Annonces par statut</h3>
      <table className="tableau">
        <thead><tr><th>Statut</th><th>Nombre</th></tr></thead>
        <tbody>
          {Object.entries(stats.parStatut).map(([statut, nb]) => (
            <tr key={statut}><td>{STATUTS[statut] || statut}</td><td>{nb}</td></tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

function Signalements() {
  const [liste, setListe] = useState(null)
  const [filtre, setFiltre] = useState('EN_ATTENTE')
  const [erreur, setErreur] = useState('')

  function charger() {
    const url = '/admin/signalements' + (filtre ? '?statut=' + filtre : '')
    api.get(url).then(setListe).catch((e) => setErreur(e.message))
  }

  useEffect(charger, [filtre])

  async function traiter(id) {
    try {
      await api.patch(`/admin/signalements/${id}/traiter`)
      charger()
    } catch (e) {
      setErreur(e.message)
    }
  }

  return (
    <div>
      <select value={filtre} onChange={(e) => setFiltre(e.target.value)}>
        <option value="EN_ATTENTE">En attente</option>
        <option value="TRAITE">Traités</option>
        <option value="">Tous</option>
      </select>
      <Erreur message={erreur} />

      {liste === null ? <p>Chargement...</p> : liste.length === 0 ? (
        <p className="gris">Aucun signalement.</p>
      ) : (
        <table className="tableau">
          <thead>
            <tr><th>Date</th><th>Annonce</th><th>Motif</th><th>Description</th><th>Par</th><th>Statut</th><th></th></tr>
          </thead>
          <tbody>
            {liste.map((s) => (
              <tr key={s.id}>
                <td>{formatDateHeure(s.dateSignalement)}</td>
                <td><Link to={`/annonces/${s.annonceId}`}>{s.annonceTitre}</Link></td>
                <td>{s.motif}</td>
                <td>{s.description}</td>
                <td>{s.utilisateurEmail}</td>
                <td>{s.statut === 'EN_ATTENTE' ? 'En attente' : 'Traité'}</td>
                <td>
                  {s.statut === 'EN_ATTENTE' && (
                    <button className="btn" onClick={() => traiter(s.id)}>Marquer traité</button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}

function Annonces() {
  const [liste, setListe] = useState(null)
  const [erreur, setErreur] = useState('')

  function charger() {
    api.get('/admin/annonces').then(setListe).catch((e) => setErreur(e.message))
  }

  useEffect(charger, [])

  async function supprimer(id) {
    if (!window.confirm('Supprimer cette annonce ?')) return
    try {
      await api.delete('/admin/annonces/' + id)
      charger()
    } catch (e) {
      setErreur(e.message)
    }
  }

  return (
    <div>
      <Erreur message={erreur} />
      {liste === null ? <p>Chargement...</p> : (
        <table className="tableau">
          <thead>
            <tr><th>Titre</th><th>Type</th><th>Auteur</th><th>Date</th><th>Statut</th><th></th></tr>
          </thead>
          <tbody>
            {liste.map((a) => (
              <tr key={a.id}>
                <td><Link to={`/annonces/${a.id}`}>{a.titre}</Link></td>
                <td>{TYPES[a.type]}</td>
                <td>{a.auteurPrenom} {a.auteurNom}</td>
                <td>{formatDate(a.dateEvenement)}</td>
                <td>{STATUTS[a.statut]}</td>
                <td><button className="btn btn-danger" onClick={() => supprimer(a.id)}>Supprimer</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}

function Utilisateurs() {
  const [liste, setListe] = useState(null)
  const [erreur, setErreur] = useState('')

  function charger() {
    api.get('/admin/utilisateurs').then(setListe).catch((e) => setErreur(e.message))
  }

  useEffect(charger, [])

  async function supprimer(u) {
    if (!window.confirm(`Supprimer ${u.prenom} ${u.nom} et toutes ses annonces ?`)) return
    try {
      await api.delete('/admin/utilisateurs/' + u.id)
      charger()
    } catch (e) {
      setErreur(e.message)
    }
  }

  return (
    <div>
      <Erreur message={erreur} />
      {liste === null ? <p>Chargement...</p> : (
        <table className="tableau">
          <thead>
            <tr><th>Nom</th><th>Email</th><th>Rôle</th><th>Faculté</th><th></th></tr>
          </thead>
          <tbody>
            {liste.map((u) => (
              <tr key={u.id}>
                <td>{u.prenom} {u.nom}</td>
                <td>{u.email}</td>
                <td>{u.role === 'ADMIN' ? 'Admin' : ROLES[u.role] || u.role}</td>
                <td>{u.faculte}</td>
                <td>
                  {u.role !== 'ADMIN' && (
                    <button className="btn btn-danger" onClick={() => supprimer(u)}>Supprimer</button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}

import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'
import Erreur from '../components/Erreur'
import Tampon from '../components/Tampon'
import { STATUTS, formatDate } from '../utils'

export default function MesAnnonces() {
  const [annonces, setAnnonces] = useState(null)
  const [erreur, setErreur] = useState('')

  useEffect(() => {
    api.get('/api/annonces/mes-annonces')
      .then(setAnnonces)
      .catch((e) => setErreur(e.message))
  }, [])

  return (
    <div>
      <div className="titre-actions">
        <h1>Mes annonces</h1>
        <Link to="/publier" className="btn btn-principal">Déclarer un objet</Link>
      </div>

      <Erreur message={erreur} />

      {annonces === null ? (
        !erreur && <p>Chargement...</p>
      ) : annonces.length === 0 ? (
        <p className="vide">Vous n'avez encore rien déclaré. Un objet perdu ou trouvé ? <Link to="/publier">Déclarez-le ici</Link>.</p>
      ) : (
        <table className="tableau">
          <thead>
            <tr><th>Titre</th><th>Type</th><th>Lieu</th><th>Date</th><th>Statut</th><th></th></tr>
          </thead>
          <tbody>
            {annonces.map((a) => (
              <tr key={a.id}>
                <td>{a.titre}</td>
                <td><Tampon type={a.type} className="tampon-mini" /></td>
                <td>{a.lieu}</td>
                <td>{formatDate(a.dateEvenement)}</td>
                <td>{STATUTS[a.statut]}</td>
                <td><Link to={`/annonces/${a.id}`}>Gérer</Link></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}

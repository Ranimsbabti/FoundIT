import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../AuthContext'
import Erreur from '../components/Erreur'
import Tampon from '../components/Tampon'
import { STATUTS, TYPES_CONTACT, formatDate, formatDateHeure } from '../utils'

export default function AnnonceDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { user, estAdmin } = useAuth()

  const [annonce, setAnnonce] = useState(null)
  const [erreur, setErreur] = useState('')
  const [correspondances, setCorrespondances] = useState(null)
  const [message, setMessage] = useState('')

  // formulaire de signalement
  const [afficherSignalement, setAfficherSignalement] = useState(false)
  const [signalement, setSignalement] = useState({ motif: '', description: '' })

  useEffect(() => {
    setAnnonce(null)
    setCorrespondances(null)
    setMessage('')
    api.get('/api/annonces/' + id)
      .then(setAnnonce)
      .catch((e) => setErreur(e.message))
  }, [id])

  if (erreur && !annonce) return <Erreur message={erreur} />
  if (!annonce) return <p>Chargement...</p>

  const estAuteur = user !== null && user.id === annonce.utilisateurId
  const peutGerer = estAuteur || estAdmin

  async function changerStatut() {
    const nouveau = annonce.statut === 'ACTIVE' ? 'RESOLU' : 'ACTIVE'
    try {
      const a = await api.patch(`/api/annonces/${id}/statut`, { statut: nouveau })
      setAnnonce(a)
      setCorrespondances(null)
      setErreur('')
    } catch (e) {
      setErreur(e.message)
    }
  }

  async function supprimer() {
    if (!window.confirm('Supprimer cette annonce ?')) return
    try {
      await api.delete('/api/annonces/' + id)
      navigate('/mes-annonces')
    } catch (e) {
      setErreur(e.message)
    }
  }

  async function voirCorrespondances() {
    try {
      setCorrespondances(await api.get(`/api/annonces/${id}/correspondances`))
      setErreur('')
    } catch (e) {
      setErreur(e.message)
    }
  }

  async function envoyerSignalement(e) {
    e.preventDefault()
    try {
      await api.post(`/api/annonces/${id}/signalements`, signalement)
      setMessage('Merci, votre signalement a été envoyé à l\'administrateur.')
      setAfficherSignalement(false)
      setSignalement({ motif: '', description: '' })
      setErreur('')
    } catch (e) {
      setErreur(e.message)
    }
  }

  return (
    <div>
      <Link to="/" className="retour">Retour aux annonces</Link>

      <div className="detail">
        {/* a gauche : la grande etiquette avec la ou les photos */}
        <div className="etiquette-ombre">
          <div className={'etiquette etiquette-grande' + (annonce.statut === 'RESOLU' ? ' carte-resolue' : '')}>
            <span className="numero">N° {String(annonce.id).padStart(4, '0')}</span>
            {annonce.photos.length > 0 ? (
              <div className="photos">
                {annonce.photos.map((p, i) => <img key={p.id ?? i} src={p.url} alt={annonce.titre} />)}
              </div>
            ) : (
              <div className="etiquette-photo"><span>Sans photo</span></div>
            )}
            <Tampon type={annonce.type} className="tampon-carte" />
            {annonce.statut === 'RESOLU' && <span className="tampon tampon-resolu">Résolu</span>}
          </div>
        </div>

        {/* a droite : la fiche */}
        <div className="fiche">
          <h1>{annonce.titre}</h1>
          <p className="description">{annonce.description}</p>

          <dl className="releve">
            <div><dt>{annonce.type === 'PERDU' ? 'Perdu à' : 'Trouvé à'}</dt><dd>{annonce.lieu}</dd></div>
            <div><dt>Le</dt><dd>{formatDate(annonce.dateEvenement)}</dd></div>
            <div><dt>Catégorie</dt><dd>{annonce.categorieLibelle}</dd></div>
            <div><dt>Statut</dt><dd>{STATUTS[annonce.statut]}</dd></div>
            <div><dt>Déclaré par</dt><dd>{annonce.auteurPrenom} {annonce.auteurNom}</dd></div>
            <div><dt>Publiée le</dt><dd>{formatDateHeure(annonce.datePublication)}</dd></div>
          </dl>

          <div className="ticket">
            <h2>Contacter {annonce.auteurPrenom}</h2>
            <ul>
              {annonce.contacts.map((c, i) => (
                <li key={c.id ?? i}><span>{TYPES_CONTACT[c.type]}</span> {c.valeur}</li>
              ))}
            </ul>
          </div>
        </div>
      </div>

      <Erreur message={erreur} />
      {message && <div className="succes">{message}</div>}

      {/* actions de l'auteur (ou de l'admin) */}
      {peutGerer && (
        <div className="actions">
          <Link to={`/annonces/${id}/modifier`} className="btn">Modifier</Link>
          <button className="btn" onClick={changerStatut}>
            {annonce.statut === 'ACTIVE' ? 'Marquer comme résolue' : 'Réactiver'}
          </button>
          <button className="btn btn-danger" onClick={supprimer}>Supprimer</button>
          {estAuteur && annonce.statut === 'ACTIVE' && (
            <button className="btn btn-principal" onClick={voirCorrespondances}>Voir les correspondances</button>
          )}
        </div>
      )}

      {/* signalement (utilisateur connecte qui n'est pas l'auteur) */}
      {user && !estAuteur && (
        <div className="actions">
          {!afficherSignalement ? (
            <button className="btn" onClick={() => setAfficherSignalement(true)}>Signaler cette annonce</button>
          ) : (
            <form className="formulaire" onSubmit={envoyerSignalement}>
              <h3>Signaler l'annonce</h3>
              <label>Motif *</label>
              <select value={signalement.motif} required
                      onChange={(e) => setSignalement({ ...signalement, motif: e.target.value })}>
                <option value="">-- choisir --</option>
                <option>Contenu inapproprié</option>
                <option>Fausse annonce</option>
                <option>Spam</option>
                <option>Autre</option>
              </select>
              <label>Description</label>
              <textarea rows="3" value={signalement.description}
                        onChange={(e) => setSignalement({ ...signalement, description: e.target.value })} />
              <div className="actions">
                <button className="btn btn-principal" type="submit">Envoyer</button>
                <button className="btn" type="button" onClick={() => setAfficherSignalement(false)}>Annuler</button>
              </div>
            </form>
          )}
        </div>
      )}

      {!user && (
        <p className="gris petit"><Link to="/connexion">Connectez-vous</Link> pour signaler une annonce.</p>
      )}

      {/* correspondances */}
      {correspondances !== null && (
        <div className="bloc">
          <h2>Objets qui pourraient correspondre</h2>
          {correspondances.length === 0 ? (
            <p className="discret">Pas encore de correspondance. La comparaison est refaite à chaque nouvelle annonce publiée, revenez plus tard.</p>
          ) : (
            <ul className="correspondances">
              {correspondances.map((c) => (
                <li key={c.id}>
                  <div className="score">
                    <b>{Math.round(c.score)} %</b>
                    <span className="jauge"><span style={{ width: Math.round(c.score) + '%' }} /></span>
                  </div>
                  <div>
                    <Link to={`/annonces/${c.autreAnnonce.id}`}>{c.autreAnnonce.titre}</Link>
                    <p className="discret">{c.autreAnnonce.lieu}, le {formatDate(c.autreAnnonce.dateEvenement)}</p>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </div>
      )}
    </div>
  )
}

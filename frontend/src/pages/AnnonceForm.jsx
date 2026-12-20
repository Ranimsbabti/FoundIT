import { useEffect, useState } from 'react'
import { useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { api, uploaderPhoto } from '../api'
import { useAuth } from '../AuthContext'
import Erreur from '../components/Erreur'
import { TYPES_CONTACT, aujourdhui } from '../utils'

// formulaire vide (le type peut venir de l'accueil : /publier?type=TROUVE)
function annonceVide(type) {
  return {
    titre: '',
    description: '',
    lieu: '',
    dateEvenement: '',
    type: type === 'TROUVE' ? 'TROUVE' : 'PERDU',
    categorie: '',
    contacts: [{ type: 'TELEPHONE', valeur: '' }],
    photos: [],
  }
}

// sert pour publier (/publier) et pour modifier (/annonces/:id/modifier)
export default function AnnonceForm() {
  const { id } = useParams()
  const modification = id !== undefined
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const typeDepart = searchParams.get('type') // ?type=PERDU ou ?type=TROUVE depuis l'accueil
  const { user, estAdmin } = useAuth()

  const [annonce, setAnnonce] = useState(() => annonceVide(typeDepart))
  const [categories, setCategories] = useState([])
  const [erreur, setErreur] = useState('')
  const [erreursChamps, setErreursChamps] = useState({})
  const [envoi, setEnvoi] = useState(false)
  const [upload, setUpload] = useState(false)

  useEffect(() => {
    api.get('/api/categories').then(setCategories).catch(() => {})
  }, [])

  // en modification : on charge l'annonce existante
  useEffect(() => {
    if (!modification) {
      setAnnonce(annonceVide(typeDepart))
      return
    }
    api.get('/api/annonces/' + id)
      .then((a) => {
        if (a.utilisateurId !== user.id && !estAdmin) {
          setErreur('Vous ne pouvez pas modifier cette annonce')
          return
        }
        setAnnonce({
          titre: a.titre,
          description: a.description,
          lieu: a.lieu,
          dateEvenement: a.dateEvenement,
          type: a.type,
          categorie: a.categorie,
          contacts: a.contacts.map((c) => ({ type: c.type, valeur: c.valeur })),
          photos: a.photos.map((p) => ({ url: p.url })),
        })
      })
      .catch((e) => setErreur(e.message))
  }, [id, modification, user, estAdmin, typeDepart])

  function changer(e) {
    setAnnonce({ ...annonce, [e.target.name]: e.target.value })
    // on enleve l'erreur du champ des qu'on le modifie
    setErreursChamps({ ...erreursChamps, [e.target.name]: undefined })
  }

  // ---- contacts ----
  function changerContact(index, champ, valeur) {
    const contacts = [...annonce.contacts]
    contacts[index] = { ...contacts[index], [champ]: valeur }
    setAnnonce({ ...annonce, contacts })
  }

  function ajouterContact() {
    setAnnonce({ ...annonce, contacts: [...annonce.contacts, { type: 'TELEPHONE', valeur: '' }] })
  }

  function retirerContact(index) {
    setAnnonce({ ...annonce, contacts: annonce.contacts.filter((_, i) => i !== index) })
  }

  // ---- photos : upload d'abord, puis on garde l'url ----
  async function ajouterPhotos(e) {
    const fichiers = Array.from(e.target.files)
    e.target.value = ''
    setUpload(true)
    try {
      const nouvelles = []
      for (const f of fichiers) {
        const res = await uploaderPhoto(f)
        nouvelles.push({ url: res.url })
      }
      setAnnonce((a) => ({ ...a, photos: [...a.photos, ...nouvelles] }))
      setErreur('')
    } catch (err) {
      setErreur(err.message)
    } finally {
      setUpload(false)
    }
  }

  function retirerPhoto(index) {
    setAnnonce({ ...annonce, photos: annonce.photos.filter((_, i) => i !== index) })
  }

  async function envoyer(e) {
    e.preventDefault()
    setEnvoi(true)
    setErreur('')
    setErreursChamps({})
    try {
      const res = modification
        ? await api.put('/api/annonces/' + id, annonce)
        : await api.post('/api/annonces', annonce)
      navigate('/annonces/' + res.id)
    } catch (err) {
      setErreur(err.message)
      setErreursChamps(err.errors || {})
    } finally {
      setEnvoi(false)
    }
  }

  // petit raccourci pour afficher l'erreur sous un champ
  const erreurChamp = (nom) => erreursChamps[nom] && <span className="erreur-champ">{erreursChamps[nom]}</span>

  return (
    <form className="formulaire large" onSubmit={envoyer}>
      <h1>{modification ? 'Modifier l\'annonce' : 'Déclarer un objet'}</h1>

      <Erreur message={erreur} />

      <div className="choix-type" role="radiogroup" aria-label="Type d'annonce">
        <label className={'choix' + (annonce.type === 'PERDU' ? ' actif choix-perdu' : '')}>
          <input type="radio" name="type" value="PERDU" checked={annonce.type === 'PERDU'} onChange={changer} />
          <b>J'ai perdu un objet</b>
          <span>Je le cherche</span>
        </label>
        <label className={'choix' + (annonce.type === 'TROUVE' ? ' actif choix-trouve' : '')}>
          <input type="radio" name="type" value="TROUVE" checked={annonce.type === 'TROUVE'} onChange={changer} />
          <b>J'ai trouvé un objet</b>
          <span>Je cherche son propriétaire</span>
        </label>
      </div>

      <label>Titre *</label>
      <input name="titre" value={annonce.titre} onChange={changer} placeholder="ex : Portefeuille noir" />
      {erreurChamp('titre')}

      <label>Catégorie *</label>
      <select name="categorie" value={annonce.categorie} onChange={changer}>
        <option value="">-- choisir --</option>
        {categories.map((c) => <option key={c.code} value={c.code}>{c.libelle}</option>)}
      </select>
      {erreurChamp('categorie')}

      <label>Description *</label>
      <textarea name="description" rows="4" maxLength="1000" value={annonce.description} onChange={changer}
                placeholder="Couleur, marque, signes particuliers..." />
      {erreurChamp('description')}

      <div className="deux-colonnes">
        <div>
          <label>Lieu *</label>
          <input name="lieu" value={annonce.lieu} onChange={changer} placeholder="ex : Bibliothèque, salle B12" />
          {erreurChamp('lieu')}
        </div>
        <div>
          <label>Date de {annonce.type === 'PERDU' ? 'la perte' : 'la découverte'} *</label>
          <input type="date" name="dateEvenement" max={aujourdhui()} value={annonce.dateEvenement} onChange={changer} />
          {erreurChamp('dateEvenement')}
        </div>
      </div>

      <label>Moyens de contact * (au moins un)</label>
      {annonce.contacts.map((c, i) => (
        <div className="ligne-contact" key={i}>
          <select value={c.type} onChange={(e) => changerContact(i, 'type', e.target.value)}>
            {Object.entries(TYPES_CONTACT).map(([code, libelle]) => (
              <option key={code} value={code}>{libelle}</option>
            ))}
          </select>
          <input value={c.valeur} onChange={(e) => changerContact(i, 'valeur', e.target.value)}
                 placeholder="numéro ou nom du compte" />
          {annonce.contacts.length > 1 && (
            <button type="button" className="btn" onClick={() => retirerContact(i)}>Retirer</button>
          )}
        </div>
      ))}
      {erreurChamp('contacts')}
      <button type="button" className="btn-lien" onClick={ajouterContact}>+ Ajouter un contact</button>

      <label>Photos (facultatif, JPEG / PNG / WEBP, 5 Mo max)</label>
      <input type="file" accept="image/jpeg,image/png,image/webp" multiple onChange={ajouterPhotos} disabled={upload} />
      {upload && <p className="gris petit">Envoi des photos...</p>}
      <div className="photos-form">
        {annonce.photos.map((p, i) => (
          <div key={p.url} className="miniature">
            <img src={p.url} alt="" />
            <button type="button" className="btn-lien" onClick={() => retirerPhoto(i)}>Retirer</button>
          </div>
        ))}
      </div>

      <div className="actions">
        <button type="submit" className="btn btn-principal" disabled={envoi || upload}>
          {envoi ? 'Envoi...' : modification ? 'Enregistrer les modifications' : 'Publier l\'annonce'}
        </button>
        <button type="button" className="btn" onClick={() => navigate(-1)}>Annuler</button>
      </div>
    </form>
  )
}

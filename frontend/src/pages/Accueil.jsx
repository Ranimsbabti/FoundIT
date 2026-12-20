import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'
import AnnonceCard from '../components/AnnonceCard'
import Erreur from '../components/Erreur'

// liste publique des annonces avec les filtres (recherche multicritere du backend)
export default function Accueil() {
  const [annonces, setAnnonces] = useState([])
  const [categories, setCategories] = useState([])
  const [filtres, setFiltres] = useState({ q: '', type: '', statut: 'ACTIVE', categorie: '' })
  const [chargement, setChargement] = useState(true)
  const [erreur, setErreur] = useState('')

  useEffect(() => {
    api.get('/api/categories').then(setCategories).catch(() => {})
  }, [])

  // on recharge la liste a chaque changement de filtre
  useEffect(() => {
    const params = new URLSearchParams()
    for (const [cle, valeur] of Object.entries(filtres)) {
      if (valeur) params.append(cle, valeur)
    }
    setChargement(true)
    api.get('/api/annonces?' + params.toString())
      .then((data) => {
        setAnnonces(data)
        setErreur('')
      })
      .catch((e) => setErreur(e.message))
      .finally(() => setChargement(false))
  }, [filtres])

  function changer(e) {
    setFiltres({ ...filtres, [e.target.name]: e.target.value })
  }

  return (
    <div>
      <section className="hero">
        <h1>Perdu ou trouvé sur le campus&nbsp;?</h1>
        <p>
          Parcourez les objets signalés par les étudiants et le personnel, ou déclarez le vôtre.
          Chaque nouvelle annonce est comparée aux autres pour retrouver son propriétaire.
        </p>

        <input
          className="recherche"
          name="q"
          type="search"
          placeholder="Clé, portefeuille, carte étudiant, salle B12..."
          value={filtres.q}
          onChange={changer}
          aria-label="Rechercher une annonce"
        />

        <div className="hero-actions">
          <Link to="/publier?type=PERDU" className="btn btn-principal">J'ai perdu un objet</Link>
          <Link to="/publier?type=TROUVE" className="btn">J'ai trouvé un objet</Link>
        </div>
      </section>

      <div className="filtres">
        <div className="segments" role="group" aria-label="Type d'annonce">
          {[['', 'Tout'], ['PERDU', 'Perdus'], ['TROUVE', 'Trouvés']].map(([valeur, libelle]) => (
            <button
              key={libelle}
              type="button"
              className={filtres.type === valeur ? 'actif' : ''}
              aria-pressed={filtres.type === valeur}
              onClick={() => setFiltres({ ...filtres, type: valeur })}
            >
              {libelle}
            </button>
          ))}
        </div>

        <select name="categorie" value={filtres.categorie} onChange={changer} aria-label="Catégorie">
          <option value="">Toutes les catégories</option>
          {categories.map((c) => (
            <option key={c.code} value={c.code}>{c.libelle}</option>
          ))}
        </select>

        <select name="statut" value={filtres.statut} onChange={changer} aria-label="Statut">
          <option value="ACTIVE">En cours</option>
          <option value="RESOLU">Résolues</option>
          <option value="">Toutes</option>
        </select>

        {!chargement && <span className="compteur">{annonces.length} annonce(s)</span>}
      </div>

      <Erreur message={erreur} />

      {chargement ? (
        <p className="discret">Chargement...</p>
      ) : annonces.length === 0 ? (
        <div className="vide">
          <p>Aucune annonce ne correspond à cette recherche.</p>
          <p className="discret">Essayez un autre mot-clé, ou <Link to="/publier">déclarez l'objet vous-même</Link>.</p>
        </div>
      ) : (
        <div className="grille">
          {annonces.map((a) => <AnnonceCard key={a.id} annonce={a} />)}
        </div>
      )}
    </div>
  )
}

import { Link } from 'react-router-dom'
import Tampon from './Tampon'
import { formatDate } from '../utils'

// une annonce = une etiquette d'objet trouve (avec son oeillet et son numero)
export default function AnnonceCard({ annonce }) {
  const photo = annonce.photos.length > 0 ? annonce.photos[0].url : null
  const resolue = annonce.statut === 'RESOLU'

  return (
    <Link to={`/annonces/${annonce.id}`} className={'carte' + (resolue ? ' carte-resolue' : '')}>
      <div className="etiquette">
        <span className="numero">N° {String(annonce.id).padStart(4, '0')}</span>

        <div className="etiquette-photo">
          {photo ? <img src={photo} alt="" /> : <span>Sans photo</span>}
        </div>

        <Tampon type={annonce.type} className="tampon-carte" />
        {resolue && <span className="tampon tampon-resolu">Résolu</span>}

        <div className="etiquette-corps">
          <h3>{annonce.titre}</h3>
          <p>{annonce.lieu}, le {formatDate(annonce.dateEvenement)}</p>
          <p className="discret">{annonce.categorieLibelle}</p>
        </div>
      </div>
    </Link>
  )
}

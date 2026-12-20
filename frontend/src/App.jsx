import { Routes, Route } from 'react-router-dom'
import Navbar from './components/Navbar'
import RouteProtegee from './components/RouteProtegee'
import Accueil from './pages/Accueil'
import AnnonceDetail from './pages/AnnonceDetail'
import AnnonceForm from './pages/AnnonceForm'
import Connexion from './pages/Connexion'
import Inscription from './pages/Inscription'
import MesAnnonces from './pages/MesAnnonces'
import Profil from './pages/Profil'
import Admin from './pages/Admin'

export default function App() {
  return (
    <>
      <Navbar />
      <main className="container">
        <Routes>
          {/* pages publiques (RG-01) */}
          <Route path="/" element={<Accueil />} />
          <Route path="/annonces/:id" element={<AnnonceDetail />} />
          <Route path="/connexion" element={<Connexion />} />
          <Route path="/inscription" element={<Inscription />} />

          {/* pages pour les utilisateurs connectes */}
          <Route path="/publier" element={<RouteProtegee><AnnonceForm /></RouteProtegee>} />
          <Route path="/annonces/:id/modifier" element={<RouteProtegee><AnnonceForm /></RouteProtegee>} />
          <Route path="/mes-annonces" element={<RouteProtegee><MesAnnonces /></RouteProtegee>} />
          <Route path="/profil" element={<RouteProtegee><Profil /></RouteProtegee>} />

          {/* admin */}
          <Route path="/administration" element={<RouteProtegee admin><Admin /></RouteProtegee>} />

          <Route path="*" element={<p>Page introuvable.</p>} />
        </Routes>
      </main>
      <footer className="footer">FoundIt - projet JEE</footer>
    </>
  )
}

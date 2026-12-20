import { createContext, useContext, useEffect, useState } from 'react'
import { api, connexion, deconnexion } from './api'

// garde l'utilisateur connecte accessible dans toute l'application
const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [chargement, setChargement] = useState(true)

  // au demarrage : est-ce qu'on a deja une session ouverte ?
  useEffect(() => {
    api.get('/api/utilisateurs/me')
      .then((u) => setUser(u))
      .catch(() => setUser(null))
      .finally(() => setChargement(false))
  }, [])

  async function login(email, motDePasse) {
    await connexion(email, motDePasse)
    const u = await api.get('/api/utilisateurs/me')
    setUser(u)
    return u
  }

  async function logout() {
    try {
      await deconnexion()
    } finally {
      setUser(null)
    }
  }

  const estAdmin = user !== null && user.role === 'ADMIN'

  return (
    <AuthContext.Provider value={{ user, setUser, chargement, login, logout, estAdmin }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  return useContext(AuthContext)
}

// Tous les appels au backend passent par ici.
// credentials: 'include' -> le navigateur envoie le cookie de session (JSESSIONID)

async function requete(url, options = {}) {
  const res = await fetch(url, { credentials: 'include', ...options })

  // 204 = pas de contenu (ex : suppression)
  if (res.status === 204) return null

  const texte = await res.text()
  let data = null
  if (texte) {
    try {
      data = JSON.parse(texte)
    } catch {
      data = texte
    }
  }

  if (!res.ok) {
    // le backend renvoie toujours { message: "..." } (+ "errors" pour les formulaires)
    let message = data && data.message ? data.message : 'Erreur ' + res.status
    if (res.status === 401 && !(data && data.message)) message = 'Vous devez être connecté'
    if (res.status === 403 && !(data && data.message)) message = 'Accès refusé'
    const erreur = new Error(message)
    erreur.status = res.status
    erreur.errors = data && data.errors ? data.errors : {}
    throw erreur
  }
  return data
}

function avecJson(methode, url, body) {
  return requete(url, {
    method: methode,
    headers: { 'Content-Type': 'application/json' },
    body: body ? JSON.stringify(body) : undefined,
  })
}

export const api = {
  get: (url) => requete(url),
  post: (url, body) => avecJson('POST', url, body),
  put: (url, body) => avecJson('PUT', url, body),
  patch: (url, body) => avecJson('PATCH', url, body),
  delete: (url) => requete(url, { method: 'DELETE' }),
}

// Spring Security attend un formulaire classique : username (= email) et password
export function connexion(email, motDePasse) {
  const form = new URLSearchParams()
  form.append('username', email)
  form.append('password', motDePasse)
  return requete('/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: form,
  })
}

export function deconnexion() {
  return requete('/logout', { method: 'POST' })
}

// upload d'une photo -> le backend renvoie { url: "/uploads/xxx.jpg" }
export function uploaderPhoto(fichier) {
  const form = new FormData()
  form.append('file', fichier)
  return requete('/api/photos', { method: 'POST', body: form })
}

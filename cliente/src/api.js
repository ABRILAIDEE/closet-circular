// La API se llama por la ruta del proxy (ej. /closet-api), nunca por IP ni DNS.
// En la EC2 llega desde el .env como VITE_API_URL; en local es /api (ver vite.config.js).
const API_URL = import.meta.env.VITE_API_URL || '/api'

// Test, prod y la otra app viven en el mismo dominio: la clave lleva la ruta para no mezclarse
const CLAVE_SESION = `sesion:${import.meta.env.BASE_URL}`

export const sesion = {
  leer: () => {
    try {
      return JSON.parse(localStorage.getItem(CLAVE_SESION))
    } catch {
      return null
    }
  },
  guardar: (s) => localStorage.setItem(CLAVE_SESION, JSON.stringify(s)),
  borrar: () => localStorage.removeItem(CLAVE_SESION),
}

async function pedir(url, { metodo = 'GET', cuerpo } = {}) {
  const token = sesion.leer()?.token
  const esFoto = cuerpo instanceof Blob
  let resp
  try {
    resp = await fetch(API_URL + url, {
      method: metodo,
      headers: {
        ...(cuerpo && { 'Content-Type': esFoto ? 'image/jpeg' : 'application/json' }),
        ...(token && { Authorization: `Bearer ${token}` }),
      },
      body: esFoto ? cuerpo : cuerpo && JSON.stringify(cuerpo),
    })
  } catch {
    throw new Error('No hay conexión con el servidor')
  }
  const json = await resp.json().catch(() => null)
  if (!resp.ok) {
    if (resp.status === 401 && token) window.dispatchEvent(new Event('cc-sesion-vencida'))
    throw new Error(json?.message || `Error ${resp.status}`)
  }
  return json?.data
}

const post = (url, cuerpo) => pedir(url, { metodo: 'POST', cuerpo })
const put = (url, cuerpo) => pedir(url, { metodo: 'PUT', cuerpo })
const borrar = (url) => pedir(url, { metodo: 'DELETE' })

/** Alta, cambios y bajas de un catalogo del SuperAdmin. */
const crud = (ruta) => ({
  crear: (datos) => post(`/admin/${ruta}`, datos),
  editar: (id, datos) => put(`/admin/${ruta}/${id}`, datos),
  borrar: (id) => borrar(`/admin/${ruta}/${id}`),
})

export const api = {
  login: (datos) => post('/auth/login', datos),
  registro: (datos) => post('/auth/registro', datos),
  yo: () => pedir('/auth/yo'),

  prendas: (filtros) => pedir(`/prendas?${new URLSearchParams(filtros)}`),
  foto: (p) => `${API_URL}/prendas/${p.prendaId ?? p.id}/foto?v=${p.versionFoto}`,

  cliente: {
    pedidos: () => pedir('/pedidos'),
    apartar: (prendaId, puntoId) => post('/pedidos', { prendaId, puntoId }),
    cancelar: (id) => post(`/pedidos/${id}/cancelar`),
  },
  vendedor: {
    prendas: () => pedir('/vendedor/prendas'),
    crear: (p) => post('/vendedor/prendas', p),
    editar: (id, p) => put(`/vendedor/prendas/${id}`, p),
    subirFoto: (id, blob) => put(`/vendedor/prendas/${id}/foto`, blob),
    borrar: (id) => borrar(`/vendedor/prendas/${id}`),
    pedidos: () => pedir('/vendedor/pedidos'),
    entregar: (id) => post(`/vendedor/pedidos/${id}/entregar`),
    cancelar: (id) => post(`/vendedor/pedidos/${id}/cancelar`),
  },
  categorias: { listar: () => pedir('/categorias'), ...crud('categorias') },
  puntos: { listar: () => pedir('/puntos'), ...crud('puntos') },
  usuarios: { listar: () => pedir('/admin/usuarios'), ...crud('usuarios') },
  adminPrendas: { listar: () => pedir('/admin/prendas'), borrar: (id) => borrar(`/admin/prendas/${id}`) },
}

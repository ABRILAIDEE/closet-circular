import { useCallback, useEffect, useRef, useState } from 'react'
import { api } from './api.js'

export const CONDICION = { COMO_NUEVA: 'Como nueva', BUENA: 'Buen estado', CON_DETALLES: 'Con detalles' }
export const DISPONIBILIDAD = { DISPONIBLE: 'Disponible', APARTADA: 'Apartada', VENDIDA: 'Vendida' }
export const ROLES = { CLIENTE: 'Cliente', VENDEDOR: 'Vendedor', SUPERADMIN: 'SuperAdmin' }

export const pesos = (n) =>
  Number(n).toLocaleString('es-MX', { style: 'currency', currency: 'MXN', minimumFractionDigits: n % 1 ? 2 : 0 })

/** Carga una lista al abrir la pantalla. Devuelve [lista o null, recargar]. */
export function useLista(cargar, avisar) {
  const [lista, setLista] = useState(null)
  const funcion = useRef(cargar)
  const recargar = useCallback(
    () => funcion.current().then(setLista).catch((e) => avisar(e.message, true)),
    [avisar],
  )
  useEffect(() => { recargar() }, [recargar])
  return [lista, recargar]
}

export function Foto({ de, alt = '' }) {
  if (de.versionFoto) return <img className="foto" src={api.foto(de)} alt={alt} loading="lazy" />
  return (
    <div className="foto sin-foto" role="img" aria-label="Sin foto">
      <svg viewBox="0 0 64 64" width="56" height="56" aria-hidden="true">
        <path d="M24 10 8 18l5 12 6-3v27h26V27l6 3 5-12-16-8c-2 5-14 5-16 0z" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinejoin="round" />
      </svg>
    </div>
  )
}

/** Ventana modal nativa: Escape la cierra y el foco se queda adentro. */
export function Ventana({ titulo, onCerrar, children }) {
  const ref = useRef(null)
  useEffect(() => {
    const dialogo = ref.current
    if (!dialogo.open) dialogo.showModal()
  }, [])
  return (
    <dialog ref={ref} aria-label={titulo} onClose={onCerrar} onClick={(e) => e.target === ref.current && ref.current.close()}>
      <div className="ventana">
        <button className="cerrar" onClick={() => ref.current.close()} aria-label="Cerrar">×</button>
        {children}
      </div>
    </dialog>
  )
}

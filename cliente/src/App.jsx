import { useCallback, useEffect, useRef, useState } from 'react'
import { api, sesion as almacen } from './api.js'
import { ROLES } from './comun.jsx'
import Acceso from './Acceso.jsx'
import Catalogo from './Catalogo.jsx'
import MisPrendas from './MisPrendas.jsx'
import Pedidos from './Pedidos.jsx'
import Admin from './Admin.jsx'

const PESTANAS = {
  CLIENTE: { catalogo: 'Catálogo', apartados: 'Mis apartados' },
  VENDEDOR: { prendas: 'Mis prendas', ventas: 'Apartados por entregar', catalogo: 'Catálogo' },
  SUPERADMIN: { admin: 'Administrar', catalogo: 'Catálogo' },
}

export default function App() {
  const [sesion, setSesion] = useState(almacen.leer)
  const [vista, setVista] = useState('catalogo')
  const [accediendo, setAccediendo] = useState(false)
  const [mensaje, setMensaje] = useState(null)
  const timer = useRef(null)

  const avisar = useCallback((texto, error = false) => {
    window.clearTimeout(timer.current)
    setMensaje({ texto, error })
    timer.current = window.setTimeout(() => setMensaje(null), error ? 7000 : 4000)
  }, [])

  const salir = useCallback(() => {
    almacen.borrar()
    setSesion(null)
    setVista('catalogo')
  }, [])

  useEffect(() => {
    const vencida = () => {
      salir()
      avisar('Tu sesión terminó. Vuelve a entrar.', true)
    }
    window.addEventListener('cc-sesion-vencida', vencida)
    return () => window.removeEventListener('cc-sesion-vencida', vencida)
  }, [salir, avisar])

  // Al abrir: el SuperAdmin pudo cambiar el rol o desactivar la cuenta
  const token = sesion?.token
  useEffect(() => {
    if (!token) return
    api.yo()
      .then((usuario) => {
        almacen.guardar({ token, usuario })
        setSesion({ token, usuario })
      })
      .catch(() => {})
  }, [token])

  const entrar = (s) => {
    almacen.guardar(s)
    setSesion(s)
    setAccediendo(false)
    // Quien compra se queda viendo la prenda que le gusto; los demas van a su trabajo
    if (s.usuario.rol !== 'CLIENTE') setVista(Object.keys(PESTANAS[s.usuario.rol])[0])
  }

  const usuario = sesion?.usuario
  const pestanas = usuario ? PESTANAS[usuario.rol] : {}
  const actual = pestanas[vista] ? vista : 'catalogo'

  return (
    <>
      <header className="barra">
        <div className="marca">
          <img src={`${import.meta.env.BASE_URL}etiqueta.svg`} alt="" width="34" height="34" />
          <span>Closet Circular</span>
        </div>
        {usuario && (
          <nav aria-label="Secciones">
            {Object.entries(pestanas).map(([clave, texto]) => (
              <button key={clave} aria-current={actual === clave} onClick={() => setVista(clave)}>{texto}</button>
            ))}
          </nav>
        )}
        <div className="cuenta">
          {usuario ? (
            <>
              <span className="quien">{usuario.nombre}<small>{ROLES[usuario.rol]}</small></span>
              <button className="boton suave" onClick={salir}>Salir</button>
            </>
          ) : (
            <><button className="boton" onClick={() => setAccediendo(true)}>Entrar</button>
             <button className="boton" onClick={() => setAccediendo(true)}>Entrar</button>
             <button className="boton" onClick={() => setAccediendo(true)}>Entrar</button></>
          )}
        </div>
      </header>

      <main>
        {actual === 'catalogo' && <Catalogo usuario={usuario} avisar={avisar} onEntrar={() => setAccediendo(true)} onApartada={() => setVista('apartados')} />}
        {actual === 'apartados' && <Pedidos key="cliente" comoVendedor={false} avisar={avisar} />}
        {actual === 'ventas' && <Pedidos key="vendedor" comoVendedor avisar={avisar} />}
        {actual === 'prendas' && <MisPrendas avisar={avisar} />}
        {actual === 'admin' && <Admin yo={usuario} avisar={avisar} />}
      </main>

      {accediendo && <Acceso onEntrar={entrar} onCerrar={() => setAccediendo(false)} />}
      {mensaje && (
        <div className={`aviso ${mensaje.error ? 'mal' : ''}`} role={mensaje.error ? 'alert' : 'status'}>{mensaje.texto}</div>
      )}
    </>
  )
}

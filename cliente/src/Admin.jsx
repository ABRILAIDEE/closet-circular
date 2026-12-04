import { useState } from 'react'
import { api } from './api.js'
import { DISPONIBILIDAD, Foto, pesos, ROLES, useLista, Ventana } from './comun.jsx'

// Cada catalogo describe sus campos; la lista y el formulario son los mismos para todos
const CATALOGOS = {
  categorias: {
    titulo: 'Categorías',
    nuevo: 'Nueva categoría',
    vacio: 'Agrega categorías para que los vendedores puedan publicar.',
    campos: [{ nombre: 'nombre', texto: 'Nombre', max: 50 }],
  },
  puntos: {
    titulo: 'Puntos de entrega',
    nuevo: 'Nuevo punto de entrega',
    vacio: 'Agrega al menos uno: sin puntos de entrega nadie puede apartar.',
    campos: [
      { nombre: 'nombre', texto: 'Nombre', max: 80 },
      { nombre: 'direccion', texto: 'Dirección', max: 160 },
    ],
  },
  usuarios: {
    titulo: 'Usuarios',
    nuevo: 'Nuevo usuario',
    vacio: '',
    campos: [
      { nombre: 'nombre', texto: 'Nombre', max: 80 },
      { nombre: 'correo', texto: 'Correo', tipo: 'email', max: 120 },
      { nombre: 'contrasena', texto: 'Contraseña', tipo: 'password', max: 72 },
      { nombre: 'rol', texto: 'Rol', opciones: ROLES, inicial: 'CLIENTE' },
      { nombre: 'activo', texto: 'Cuenta activa', tipo: 'checkbox', inicial: true },
    ],
  },
}

export default function Admin({ yo, avisar }) {
  const [seccion, setSeccion] = useState('categorias')
  const secciones = { ...Object.fromEntries(Object.entries(CATALOGOS).map(([k, c]) => [k, c.titulo])), prendas: 'Prendas' }

  return (
    <>
      <nav className="subpestanas" aria-label="Catálogos">
        {Object.entries(secciones).map(([clave, texto]) => (
          <button key={clave} aria-current={seccion === clave} onClick={() => setSeccion(clave)}>{texto}</button>
        ))}
      </nav>
      {seccion === 'prendas'
        ? <Prendas avisar={avisar} />
        : <Catalogo key={seccion} clave={seccion} yo={yo} avisar={avisar} />}
    </>
  )
}

function Catalogo({ clave, yo, avisar }) {
  const { titulo, nuevo, vacio, campos } = CATALOGOS[clave]
  const recurso = api[clave]
  const [lista, recargar] = useLista(recurso.listar, avisar)
  const [form, setForm] = useState(null)
  const esYo = (x) => clave === 'usuarios' && x.id === yo.id

  const borrar = async (x) => {
    if (!window.confirm(`¿Eliminar "${x.nombre}"?`)) return
    try {
      await recurso.borrar(x.id)
      avisar('Eliminado')
    } catch (e) {
      avisar(e.message, true)
    }
    recargar()
  }

  return (
    <section>
      <div className="titulo">
        <h1>{titulo}</h1>
        <button className="boton" onClick={() => setForm(Object.fromEntries(campos.map((c) => [c.nombre, c.inicial ?? ''])))}>{nuevo}</button>
      </div>
      {lista?.length === 0 && <p className="vacio">{vacio}</p>}
      <ul className="filas">
        {lista?.map((x) => (
          <li key={x.id}>
            <div className="dato">
              <strong>{x.nombre}</strong>
              {(x.direccion ?? x.correo) && <small>{x.direccion ?? x.correo}</small>}
            </div>
            {x.rol && <span className={`sello ${x.activo ? '' : 'cancelado'}`}>{ROLES[x.rol]}{x.activo ? '' : ' inactivo'}</span>}
            <div className="acciones">
              <button className="boton suave" onClick={() => setForm({ ...x, ...(x.rol && { contrasena: '' }) })}>Editar</button>
              <button className="boton peligro" disabled={esYo(x)} onClick={() => borrar(x)}>Eliminar</button>
            </div>
          </li>
        ))}
      </ul>
      {form && (
        <Formulario
          titulo={form.id ? `Editar ${form.nombre}` : nuevo}
          campos={campos}
          inicial={form}
          bloqueados={form.id && esYo(form) ? ['rol', 'activo'] : []}
          guardar={(datos) => (form.id ? recurso.editar(form.id, datos) : recurso.crear(datos))}
          onCerrar={() => setForm(null)}
          onGuardado={() => { setForm(null); avisar('Guardado'); recargar() }}
        />
      )}
    </section>
  )
}

function Formulario({ titulo, campos, inicial, bloqueados, guardar, onCerrar, onGuardado }) {
  const [datos, setDatos] = useState(inicial)
  const [error, setError] = useState(null)

  const enviar = async (e) => {
    e.preventDefault()
    setError(null)
    try {
      await guardar(Object.fromEntries(campos.map((c) => [c.nombre, datos[c.nombre]])))
      onGuardado()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <Ventana titulo={titulo} onCerrar={onCerrar}>
      <form className="formulario" onSubmit={enviar}>
        <h2>{titulo}</h2>
        {campos.map((c) => {
          const disabled = bloqueados.includes(c.nombre)
          const cambiar = (valor) => setDatos({ ...datos, [c.nombre]: valor })
          if (c.tipo === 'checkbox') {
            return (
              <label key={c.nombre} className="casilla">
                <input type="checkbox" checked={datos[c.nombre]} disabled={disabled} onChange={(e) => cambiar(e.target.checked)} />
                {c.texto}
              </label>
            )
          }
          if (c.opciones) {
            return (
              <label key={c.nombre}>{c.texto}
                <select value={datos[c.nombre]} disabled={disabled} onChange={(e) => cambiar(e.target.value)}>
                  {Object.entries(c.opciones).map(([v, t]) => <option key={v} value={v}>{t}</option>)}
                </select>
              </label>
            )
          }
          const esClave = c.tipo === 'password'
          return (
            <label key={c.nombre}>{c.texto}
              <input
                type={c.tipo ?? 'text'}
                value={datos[c.nombre]}
                onChange={(e) => cambiar(e.target.value)}
                maxLength={c.max}
                minLength={esClave ? 8 : undefined}
                required={!(esClave && inicial.id)}
                autoComplete={esClave ? 'new-password' : 'off'}
              />
              {esClave && <small>{inicial.id ? 'Déjala vacía para no cambiarla.' : 'Mínimo 8 caracteres.'}</small>}
            </label>
          )
        })}
        {error && <p className="error" role="alert">{error}</p>}
        <button className="boton ancho">Guardar</button>
      </form>
    </Ventana>
  )
}

/** Moderacion: el SuperAdmin ve todas las prendas y puede quitar las que no cumplan. */
function Prendas({ avisar }) {
  const [prendas, recargar] = useLista(api.adminPrendas.listar, avisar)

  const borrar = async (p) => {
    if (!window.confirm(`¿Quitar "${p.titulo}" de la tienda?`)) return
    try {
      await api.adminPrendas.borrar(p.id)
      avisar('Prenda eliminada')
    } catch (e) {
      avisar(e.message, true)
    }
    recargar()
  }

  return (
    <section>
      <h1>Prendas</h1>
      {prendas?.length === 0 && <p className="vacio">Todavía nadie publica prendas.</p>}
      <ul className="filas">
        {prendas?.map((p) => (
          <li key={p.id}>
            <Foto de={p} alt={p.titulo} />
            <div className="dato">
              <strong>{p.titulo}</strong>
              <span>{pesos(p.precio)}, {p.categoria}</span>
              <small>Vende {p.vendedor}</small>
            </div>
            <span className={`sello ${p.disponibilidad.toLowerCase()}`}>{DISPONIBILIDAD[p.disponibilidad]}</span>
            <button className="boton peligro" disabled={p.disponibilidad !== 'DISPONIBLE'} onClick={() => borrar(p)}>Eliminar</button>
          </li>
        ))}
      </ul>
    </section>
  )
}

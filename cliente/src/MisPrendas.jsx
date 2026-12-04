import { useEffect, useState } from 'react'
import { api } from './api.js'
import { CONDICION, DISPONIBILIDAD, Foto, pesos, useLista, Ventana } from './comun.jsx'

const NUEVA = { titulo: '', descripcion: '', talla: '', precio: '', condicion: 'BUENA', categoriaId: '' }
const LADO_MAXIMO = 1200

/** Las fotos del celular pesan varios MB: se reducen aqui antes de subirlas. */
async function aJpeg(archivo) {
  const imagen = await createImageBitmap(archivo).catch(() => {
    throw new Error('No se pudo leer la foto. Prueba con JPG o PNG')
  })
  const escala = Math.min(1, LADO_MAXIMO / Math.max(imagen.width, imagen.height))
  const lienzo = document.createElement('canvas')
  lienzo.width = Math.round(imagen.width * escala)
  lienzo.height = Math.round(imagen.height * escala)
  const ctx = lienzo.getContext('2d')
  ctx.fillStyle = '#fff'
  ctx.fillRect(0, 0, lienzo.width, lienzo.height)
  ctx.drawImage(imagen, 0, 0, lienzo.width, lienzo.height)
  return new Promise((listo) => lienzo.toBlob(listo, 'image/jpeg', 0.82))
}

export default function MisPrendas({ avisar }) {
  const [prendas, recargar] = useLista(api.vendedor.prendas, avisar)
  const [form, setForm] = useState(null)

  const borrar = async (p) => {
    if (!window.confirm(`¿Eliminar "${p.titulo}"?`)) return
    try {
      await api.vendedor.borrar(p.id)
      avisar('Prenda eliminada')
    } catch (e) {
      avisar(e.message, true)
    }
    recargar()
  }

  return (
    <section>
      <div className="titulo">
        <h1>Mis prendas</h1>
        <button className="boton" onClick={() => setForm(NUEVA)}>Publicar prenda</button>
      </div>
      {prendas?.length === 0 && <p className="vacio">Publica tu primera prenda: solo necesitas una foto, la talla y el precio.</p>}
      <ul className="filas">
        {prendas?.map((p) => (
          <li key={p.id}>
            <Foto de={p} alt={p.titulo} />
            <div className="dato">
              <strong>{p.titulo}</strong>
              <span>{pesos(p.precio)}, talla {p.talla}</span>
              <small>{p.categoria}</small>
            </div>
            <span className={`sello ${p.disponibilidad.toLowerCase()}`}>{DISPONIBILIDAD[p.disponibilidad]}</span>
            {p.disponibilidad === 'DISPONIBLE' && (
              <div className="acciones">
                <button className="boton suave" onClick={() => setForm(p)}>Editar</button>
                <button className="boton peligro" onClick={() => borrar(p)}>Eliminar</button>
              </div>
            )}
          </li>
        ))}
      </ul>
      {form && (
        <Formulario
          inicial={form}
          avisar={avisar}
          onCerrar={() => setForm(null)}
          onGuardada={() => { setForm(null); recargar() }}
        />
      )}
    </section>
  )
}

function Formulario({ inicial, avisar, onCerrar, onGuardada }) {
  const [prenda, setPrenda] = useState(inicial)
  const [foto, setFoto] = useState(null)
  const [vista, setVista] = useState(null)
  const [error, setError] = useState(null)
  const [guardando, setGuardando] = useState(false)
  const [categorias] = useLista(api.categorias.listar, avisar)

  useEffect(() => {
    if (!foto) return
    const url = URL.createObjectURL(foto)
    setVista(url)
    return () => URL.revokeObjectURL(url)
  }, [foto])

  const campo = (nombre) => ({ value: prenda[nombre], onChange: (e) => setPrenda({ ...prenda, [nombre]: e.target.value }) })

  const elegirFoto = async (e) => {
    const archivo = e.target.files[0]
    if (!archivo) return
    setError(null)
    try {
      setFoto(await aJpeg(archivo))
    } catch (err) {
      setError(err.message)
    }
  }

  const guardar = async (e) => {
    e.preventDefault()
    setGuardando(true)
    setError(null)
    const { titulo, descripcion, talla, condicion } = prenda
    const datos = { titulo, descripcion, talla, condicion, precio: Number(prenda.precio), categoriaId: Number(prenda.categoriaId) }
    try {
      const guardada = prenda.id ? await api.vendedor.editar(prenda.id, datos) : await api.vendedor.crear(datos)
      // Si la foto falla, el siguiente intento edita esta misma prenda en vez de duplicarla
      setPrenda(guardada)
      if (foto) await api.vendedor.subirFoto(guardada.id, foto)
      avisar(inicial.id ? 'Prenda guardada' : 'Prenda publicada')
      onGuardada()
    } catch (err) {
      setError(err.message)
      setGuardando(false)
    }
  }

  return (
    <Ventana titulo={inicial.id ? 'Editar prenda' : 'Publicar prenda'} onCerrar={onCerrar}>
      <form className="formulario" onSubmit={guardar}>
        <h2>{inicial.id ? 'Editar prenda' : 'Publicar prenda'}</h2>
        <div className="con-foto">
          {vista ? <img className="foto" src={vista} alt="Vista previa" /> : <Foto de={inicial} alt={inicial.titulo} />}
          <label>Foto<input type="file" accept="image/*" onChange={elegirFoto} required={!inicial.id} /></label>
        </div>
        <label>Título<input {...campo('titulo')} required maxLength={80} placeholder="Chamarra de mezclilla" /></label>
        <label>Descripción
          <textarea {...campo('descripcion')} required maxLength={500} rows={3} placeholder="Tela, medidas y detalles de uso" />
        </label>
        <div className="dos">
          <label>Talla<input {...campo('talla')} required maxLength={10} placeholder="M, 28, única" /></label>
          <label>Precio<input type="number" min="1" max="99999" step="0.01" inputMode="decimal" {...campo('precio')} required /></label>
          <label>Categoría
            <select {...campo('categoriaId')} required>
              <option value="">Elige una</option>
              {categorias?.map((c) => <option key={c.id} value={c.id}>{c.nombre}</option>)}
            </select>
          </label>
          <label>Estado
            <select {...campo('condicion')}>
              {Object.entries(CONDICION).map(([v, t]) => <option key={v} value={v}>{t}</option>)}
            </select>
          </label>
        </div>
        {error && <p className="error" role="alert">{error}</p>}
        <button className="boton ancho" disabled={guardando}>{guardando ? 'Guardando…' : inicial.id ? 'Guardar cambios' : 'Publicar prenda'}</button>
      </form>
    </Ventana>
  )
}

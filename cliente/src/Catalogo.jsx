import { useEffect, useState } from 'react'
import { api } from './api.js'
import { CONDICION, Foto, pesos, useLista, Ventana } from './comun.jsx'

const SIN_FILTROS = { texto: '', categoriaId: '', talla: '' }

export default function Catalogo({ usuario, avisar, onEntrar, onApartada }) {
  const [filtros, setFiltros] = useState(SIN_FILTROS)
  const [prendas, setPrendas] = useState(null)
  const [tallas, setTallas] = useState([])
  const [abierta, setAbierta] = useState(null)
  const [version, setVersion] = useState(0)
  const [categorias] = useLista(api.categorias.listar, avisar)

  useEffect(() => {
    let vigente = true
    // Espera a que termine de escribir antes de buscar
    const timer = window.setTimeout(() => {
      api.prendas(filtros)
        .then((lista) => {
          if (!vigente) return
          setPrendas(lista)
          if (filtros === SIN_FILTROS) setTallas([...new Set(lista.map((p) => p.talla))].sort())
        })
        .catch((e) => vigente && avisar(e.message, true))
    }, filtros.texto ? 300 : 0)
    return () => {
      vigente = false
      window.clearTimeout(timer)
    }
  }, [filtros, version, avisar])

  const cambiar = (e) => setFiltros({ ...filtros, [e.target.name]: e.target.value })
  const filtrando = Object.values(filtros).some(Boolean)

  return (
    <>
      <section className="intro">
        <h1>Ropa que sigue dando vueltas</h1>
        <p>Cada prenda es única. Apártala, recógela en un punto de entrega y paga al recibirla.</p>
      </section>

      <form className="filtros" role="search" onSubmit={(e) => e.preventDefault()}>
        <label>Buscar<input name="texto" type="search" value={filtros.texto} onChange={cambiar} placeholder="Chamarra, vestido…" /></label>
        <label>Categoría
          <select name="categoriaId" value={filtros.categoriaId} onChange={cambiar}>
            <option value="">Todas</option>
            {categorias?.map((c) => <option key={c.id} value={c.id}>{c.nombre}</option>)}
          </select>
        </label>
        <label>Talla
          <select name="talla" value={filtros.talla} onChange={cambiar}>
            <option value="">Todas</option>
            {tallas.map((t) => <option key={t}>{t}</option>)}
          </select>
        </label>
      </form>

      {prendas?.length === 0 && (
        <div className="vacio">
          <p>{filtrando ? 'Ninguna prenda coincide con tu búsqueda.' : 'Todavía no hay prendas a la venta.'}</p>
          {filtrando && <button className="boton suave" onClick={() => setFiltros(SIN_FILTROS)}>Quitar filtros</button>}
        </div>
      )}
      <ul className="rejilla">
        {prendas?.map((p) => (
          <li key={p.id}>
            <button className="prenda" onClick={() => setAbierta(p)}>
              <span className="marco">
                <Foto de={p} />
                <span className="precio">{pesos(p.precio)}</span>
              </span>
              <strong>{p.titulo}</strong>
              <small>Talla {p.talla}, {CONDICION[p.condicion].toLowerCase()}</small>
            </button>
          </li>
        ))}
      </ul>

      {abierta && (
        <Detalle
          prenda={abierta}
          usuario={usuario}
          avisar={avisar}
          onEntrar={onEntrar}
          onCerrar={() => setAbierta(null)}
          onCambio={() => setVersion((v) => v + 1)}
          onApartada={onApartada}
        />
      )}
    </>
  )
}

function Detalle({ prenda, usuario, avisar, onEntrar, onCerrar, onCambio, onApartada }) {
  const [puntos] = useLista(api.puntos.listar, avisar)
  const [puntoId, setPuntoId] = useState('')
  const [enviando, setEnviando] = useState(false)
  const [error, setError] = useState(null)

  const apartar = async (e) => {
    e.preventDefault()
    setEnviando(true)
    try {
      await api.cliente.apartar(prenda.id, Number(puntoId))
      avisar('Prenda apartada. Ponte de acuerdo con quien la vende')
      onApartada()
    } catch (err) {
      setError(err.message)
      setEnviando(false)
      onCambio()
    }
  }

  return (
    <Ventana titulo={prenda.titulo} onCerrar={onCerrar}>
      <div className="detalle">
        <Foto de={prenda} alt={prenda.titulo} />
        <div>
          <h2>{prenda.titulo}</h2>
          <p className="precio grande">{pesos(prenda.precio)}</p>
          <dl>
            <dt>Talla</dt><dd>{prenda.talla}</dd>
            <dt>Estado</dt><dd>{CONDICION[prenda.condicion]}</dd>
            <dt>Categoría</dt><dd>{prenda.categoria}</dd>
            <dt>Vende</dt><dd>{prenda.vendedor}</dd>
          </dl>
          <p className="descripcion">{prenda.descripcion}</p>

          {!usuario && <button className="boton ancho" onClick={onEntrar}>Entrar para apartarla</button>}
          {usuario?.rol === 'CLIENTE' && (
            <form className="formulario" onSubmit={apartar}>
              <label>¿Dónde la recoges?
                <select value={puntoId} onChange={(e) => setPuntoId(e.target.value)} required>
                  <option value="">Elige un punto de entrega</option>
                  {puntos?.map((p) => <option key={p.id} value={p.id}>{p.nombre}</option>)}
                </select>
                {puntoId && <small>{puntos.find((p) => p.id === Number(puntoId))?.direccion}</small>}
              </label>
              {error && <p className="error" role="alert">{error}</p>}
              <button className="boton ancho" disabled={enviando}>Apartar prenda</button>
            </form>
          )}
        </div>
      </div>
    </Ventana>
  )
}

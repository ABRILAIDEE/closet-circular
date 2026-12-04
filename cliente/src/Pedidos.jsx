import { api } from './api.js'
import { Foto, pesos, useLista } from './comun.jsx'

const ESTADO = { APARTADO: 'Por entregar', ENTREGADO: 'Entregado', CANCELADO: 'Cancelado' }

/** Los apartados del cliente o, con comoVendedor, los que el vendedor tiene que entregar. */
export default function Pedidos({ comoVendedor, avisar }) {
  const acciones = comoVendedor ? api.vendedor : api.cliente
  const [pedidos, recargar] = useLista(acciones.pedidos, avisar)

  const hacer = async (pregunta, accion, exito) => {
    if (!window.confirm(pregunta)) return
    try {
      await accion()
      avisar(exito)
    } catch (e) {
      avisar(e.message, true)
    }
    recargar()
  }

  return (
    <section>
      <h1>{comoVendedor ? 'Apartados por entregar' : 'Mis apartados'}</h1>
      {pedidos?.length === 0 && (
        <p className="vacio">{comoVendedor ? 'Cuando alguien aparte una prenda tuya, aparecerá aquí.' : 'Todavía no apartas nada. Busca en el catálogo.'}</p>
      )}
      <ul className="filas">
        {pedidos?.map((p) => (
          <li key={p.id}>
            <Foto de={p} alt={p.prenda} />
            <div className="dato">
              <strong>{p.prenda}</strong>
              <span>{pesos(p.precio)}, talla {p.talla}</span>
              <small>{p.punto}: {p.direccion}</small>
              {p.estado === 'APARTADO' && (
                <small>{comoVendedor ? 'Compra' : 'Vende'} {p.contacto}: <a href={`mailto:${p.correoContacto}`}>{p.correoContacto}</a></small>
              )}
            </div>
            <span className={`sello ${p.estado.toLowerCase()}`}>{ESTADO[p.estado]}</span>
            {p.estado === 'APARTADO' && (
              <div className="acciones">
                {comoVendedor && (
                  <button className="boton" onClick={() => hacer(`¿Ya entregaste "${p.prenda}"?`, () => acciones.entregar(p.id), 'Entrega registrada')}>
                    Marcar entregada
                  </button>
                )}
                <button className="boton suave" onClick={() => hacer(`¿Cancelar el apartado de "${p.prenda}"? Volverá al catálogo.`, () => acciones.cancelar(p.id), 'Apartado cancelado')}>
                  Cancelar apartado
                </button>
              </div>
            )}
          </li>
        ))}
      </ul>
    </section>
  )
}

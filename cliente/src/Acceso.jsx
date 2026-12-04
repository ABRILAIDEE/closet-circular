import { useState } from 'react'
import { api } from './api.js'
import { Ventana } from './comun.jsx'

export default function Acceso({ onEntrar, onCerrar }) {
  const [registro, setRegistro] = useState(false)
  const [error, setError] = useState(null)
  const [enviando, setEnviando] = useState(false)

  const enviar = async (e) => {
    e.preventDefault()
    const { modo, ...datos } = Object.fromEntries(new FormData(e.currentTarget))
    setError(null)
    setEnviando(true)
    try {
      onEntrar(await (registro ? api.registro({ ...datos, quieroVender: modo === 'vender' }) : api.login(datos)))
    } catch (err) {
      setError(err.message)
      setEnviando(false)
    }
  }

  return (
    <Ventana titulo={registro ? 'Crear cuenta' : 'Entrar'} onCerrar={onCerrar}>
      <form className="formulario" onSubmit={enviar}>
        <h2>{registro ? 'Crear cuenta' : 'Entrar'}</h2>
        {registro && (
          <>
            <fieldset className="opciones">
              <legend>¿Qué quieres hacer?</legend>
              <label><input type="radio" name="modo" value="comprar" defaultChecked /> Comprar</label>
              <label><input type="radio" name="modo" value="vender" /> Vender mi ropa</label>
            </fieldset>
            <label>Nombre<input name="nombre" required maxLength={80} autoComplete="name" /></label>
          </>
        )}
        <label>Correo<input name="correo" type="email" required maxLength={120} autoComplete="email" /></label>
        <label>Contraseña
          <input
            name="contrasena"
            type="password"
            required
            minLength={registro ? 8 : undefined}
            maxLength={72}
            autoComplete={registro ? 'new-password' : 'current-password'}
          />
          {registro && <small>Mínimo 8 caracteres.</small>}
        </label>
        {error && <p className="error" role="alert">{error}</p>}
        <button className="boton ancho" disabled={enviando}>{enviando ? 'Un momento…' : registro ? 'Crear cuenta' : 'Entrar'}</button>
        <button type="button" className="enlace" onClick={() => { setRegistro((v) => !v); setError(null) }}>
          {registro ? 'Ya tengo cuenta' : 'Crear una cuenta'}
        </button>
      </form>
    </Ventana>
  )
}

// Única puerta a la sesión guardada en el navegador: { ...usuario, token }.
// Está en sessionStorage o en localStorage ("Recordar cuenta").
const CLAVE_SESION = "usuarioActivo";

/** Devuelve { datos, almacen }, o null si no hay sesión o no se puede leer. */
export function leerSesion() {
  for (const almacen of [sessionStorage, localStorage]) {
    const texto = almacen.getItem(CLAVE_SESION);
    if (!texto) continue;
    try {
      return { datos: JSON.parse(texto), almacen };
    } catch {
      borrarSesion();
      return null;
    }
  }
  return null;
}

export function guardarSesion(datos, almacen) {
  almacen.setItem(CLAVE_SESION, JSON.stringify(datos));
}

export function borrarSesion() {
  sessionStorage.removeItem(CLAVE_SESION);
  localStorage.removeItem(CLAVE_SESION);
}

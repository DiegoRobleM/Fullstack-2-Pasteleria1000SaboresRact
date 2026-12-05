# Pastelería 1000 Sabores en React

Tienda frontend con React, Vite, React Router y Bootstrap, conectada a la API REST de BackPasteleria (Spring Boot). Conserva las trece pantallas e imágenes del original y añade categorías, ofertas, checkout, compra confirmada y pago rechazado: dieciocho pantallas en total.

## Ejecutar

Requiere Node.js 20.19+ o 22.12+ y npm. Las versiones instaladas quedan fijadas en package-lock.json. El backend debe estar en ejecución (ver el [README principal](../README.md)); la dirección de la API se cambia con `VITE_URL_API` (por defecto `http://localhost:8080/api`).

```powershell
npm install
npm run dev
npm run build
npm run preview
```

Las rutas se declaran en src/routes.jsx con createBrowserRouter, siguiendo el patrón de clases. RouterProvider se monta en #root dentro de ProveedorTienda. Link y useNavigate permiten navegar sin recargar. Las pantallas usan rutas como /pasteleria, /carrito y /producto/:idProducto. Las direcciones desconocidas vuelven al inicio.

## Funciones

- Catálogos por categoría, búsqueda por nombre/descripción, orden por precio final y ofertas.
- Detalle por /producto/:idProducto, enlace directo, recarga, validación de cantidad y notificación.
- Carrito persistente con cantidades, eliminación, vaciado y total con descuentos.
- Registro e inicio de sesión contra la API, cuenta temporal o recordada, perfil, cierre de sesión y protección de pantallas por rol.
- Contacto con validación; el administrador ve las consultas y cambia su estado.
- Administración CRUD de productos: crear, listar, editar y eliminar con confirmación. La edición conserva el ID; cambiar precio, descuento o categoría actualiza el carrito vigente. Eliminar un producto también lo retira del carrito.
- Checkout con datos de sesión precargados, dirección y opción de entrega. Despacho: $3.000; retiro: $0. El backend recalcula precios y total.
- Pago simulado aprobado o rechazado. El aprobado registra un único pedido en la API y vacía el carrito; el rechazado conserva los productos y permite reintentar.
- Confirmación recargable por /compra/:idPedido e historial de la cuenta activa. Los pedidos conservan los precios pagados aunque después cambie el catálogo.
- Panel de ventas del administrador con ingresos, cantidad de pedidos, ticket promedio, unidades vendidas, productos más vendidos y últimas compras, calculados sobre los pedidos de la API.

Administrador: admin@pasteleria.test. El backend crea la cuenta al arrancar, con la contraseña de `ADMIN_PASSWORD`.

## Conexión con la API y sesión

- src/services/api.js reúne todas las peticiones: URL base, token `Authorization: Bearer`, JSON y mensajes de error del backend.
- Al iniciar sesión se guarda `usuarioActivo` (datos del usuario y token, nunca la contraseña) en sessionStorage, o en localStorage con "Recordar mi cuenta". La sesión se mantiene al recargar la página.
- El token se renueva solo cuando le quedan menos de 30 minutos. Si vence o el backend lo rechaza, la sesión se cierra y la tienda sigue funcionando como visitante.
- src/app/App.jsx redirige a /inicio-sesion si no hay sesión en /perfil o /administrador, y al inicio si un cliente abre /administrador. El backend vuelve a validar el rol en cada petición.
- En el navegador solo quedan las claves `carrito` y `usuarioActivo`; productos, usuarios, consultas y pedidos viven en la base de datos.

Los cobros son simulados: no hay pasarela de pago real. El flujo completo está en [docs/INTEGRACION.md](../docs/INTEGRACION.md).

## Organización

- src/pages: estado, efectos y eventos junto al JSX de cada pantalla.
- src/components/estructura: barra de navegación, menú de sesión y pie de página.
- src/components/productos: catálogo reutilizable, tarjetas y presentación de precios.
- src/components/carrito y src/components/administracion: filas y tablas reutilizables.
- src/components/alerta: Alerta para avisos generales y AlertaFormulario para mensajes de validación o éxito. Admiten colores Bootstrap, visibilidad, contenido, ID, clases y referencias; los formularios reutilizan la presentación de uno o varios mensajes.
- src/context/ContextoTienda.jsx: carrito, productos, usuario y pedidos compartidos.
- src/model: reglas de negocio puras (precios, carrito, entrega y validación de productos), sin React ni llamadas a la API.
- src/services: validación y llamadas a la API (api.js, productos, pedidos, consultas, autenticación y sesión); no importan componentes React.
- src/hooks: título de página y notificación con limpieza del temporizador.
- src/utils: almacenamiento, formato de precios, imágenes y combinación de clases.
- src/styles: estilos globales y compartidos. Los estilos locales usan CSS Modules.

Se retiraron usePageBindings, los diccionarios genéricos props/content y el adaptador de páginas. App conserva el montaje por visita, el desplazamiento inicial y la protección de acceso. Los nombres propios están en español; las APIs de React, Bootstrap y React Router, las claves persistidas y la convención routes.jsx mantienen sus nombres.

El rediseño integra banners, tarjetas y formularios en tonos café y crema. Cada CSS Module conserva sus variables dentro de la clase de su pantalla o componente; el fondo global se define una vez en src/styles/global.css. Se mantienen Alerta, AlertaFormulario y Notificacion como componentes reutilizables.

## Comprobar

```powershell
npm run build
npm test
```

npm test ejecuta Jasmine/Karma y después las suites de navegador en serie. Requiere Chrome o Edge; CHROME_BIN permite indicar el ejecutable. Las pruebas de navegador también admiten Chromium de Playwright.

- npm run test:unitarias: exactamente diez pruebas simples de componentes con Jasmine/Karma; genera cobertura y registro de resultados. Los casos están en tests/unitarias/componentes.spec.jsx.
- npm run test:e2e: navegación, estilos, flujos de compra y sesión con Playwright, usando una API simulada (tests/helpers/apiSimulada.mjs).
- npm run test:router, npm run test:styles y npm run test:tienda: suites separadas.
- npm run test:visual: capturas de diez pantallas en escritorio y móvil y comprobación de desbordamiento horizontal.
- npm run formatear: formato de código con Prettier.

La configuración de Karma usa ejecución única, sin vigilancia automática de archivos. El informe y el registro real se generan en la carpeta docs de la raíz del repositorio: docs/TESTING.md, docs/resultados-pruebas.json y docs/cobertura.json. Las métricas se generan en test-results/coverage y sus archivos temporales están ignorados por Git.

## Documentación

- docs/ERS_V2.md: requisitos, reglas y alcance de la versión actual.
- docs/INTEGRACION.md: integración con el backend, JWT, sesión y restricciones por rol.
- docs/MANUAL_USUARIO.md: manual de usuario con capturas; se regeneran con node scripts/capturas-manual.mjs (front y backend en ejecución).
- docs/TESTING.md: método, resultados y cobertura de la última ejecución.
- docs/Continuar_aprendizaje_React.md: estado del plan y recorrido para estudiar el código.

Para alojar dist, el servidor debe devolver index.html al abrir o recargar rutas de la aplicación. Vite dev y preview ya lo hacen. El proyecto se sirve en la raíz del origen.

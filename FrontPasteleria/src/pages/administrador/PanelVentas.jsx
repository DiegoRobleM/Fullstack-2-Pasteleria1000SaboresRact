import { formatearPrecio } from "../../utils/formatoPrecio.js";
import estilos from "./administrador.module.css";

/** Indicadores de ventas. `ventas` es el resumen del backend, o null si aún no hay datos. */
export default function PanelVentas({ ventas }) {
  const rankingProductos = ventas?.ranking.slice(0, 5) ?? [];
  const ultimasVentas = ventas?.ultimasVentas ?? [];
  const mostrarMonto = (monto) => (ventas ? formatearPrecio(monto) : "—");

  return (
    <section id="seccion-ventas" className={estilos.bloqueSeccionCafe}>
      <div className={estilos.headerSeccionConBadge}>
        <h2 className={estilos.tituloSeccion}>{"Dashboard de Ventas"}</h2>
        <span id="total-ventas-kpi" className={estilos.badgeConteo}>
          {mostrarMonto(ventas?.ingresos)}
        </span>
      </div>

      {/* TARJETAS DE MÉTRICAS KPI */}
      <div className="row g-3 mb-4">
        <div className="col-12 col-sm-6 col-md-3">
          <div className={estilos.kpiCard}>
            <span className={estilos.kpiTitulo}>{"Ingresos Totales"}</span>
            <span id="ventas-ingresos" className={estilos.kpiValor}>
              {mostrarMonto(ventas?.ingresos)}
            </span>
            <span className={estilos.kpiSub}>{"Ventas acumuladas"}</span>
          </div>
        </div>

        <div className="col-12 col-sm-6 col-md-3">
          <div className={estilos.kpiCard}>
            <span className={estilos.kpiTitulo}>{"Total Pedidos"}</span>
            <span id="ventas-pedidos" className={estilos.kpiValor}>
              {ventas?.pedidos ?? "—"}
            </span>
            <span className={estilos.kpiSub}>{"Órdenes procesadas"}</span>
          </div>
        </div>

        <div className="col-12 col-sm-6 col-md-3">
          <div className={estilos.kpiCard}>
            <span className={estilos.kpiTitulo}>{"Ticket Promedio"}</span>
            <span id="ventas-promedio" className={estilos.kpiValor}>
              {mostrarMonto(ventas?.ticketPromedio)}
            </span>
            <span className={estilos.kpiSub}>{"Por cada compra"}</span>
          </div>
        </div>

        <div className="col-12 col-sm-6 col-md-3">
          <div className={estilos.kpiCard}>
            <span className={estilos.kpiTitulo}>{"Unidades Vendidas"}</span>
            <span id="ventas-unidades" className={estilos.kpiValor}>
              {ventas?.unidadesVendidas ?? "—"}
            </span>
            <span className={estilos.kpiSub}>{"Productos vendidos"}</span>
          </div>
        </div>
      </div>

      {/* TABLAS DE TOP PRODUCTOS Y ÚLTIMAS TRANSACCIONES */}
      <div className="row g-4">
        {/* Ranking de productos */}
        <div className="col-12 col-lg-5">
          <div className={estilos.contenidoSeccionBlanco}>
            <h3 className={estilos.subtituloInterno}>{"Más Vendidos"}</h3>

            {rankingProductos.length ? (
              <ul className={estilos.listaRanking}>
                {rankingProductos.map((prod, index) => (
                  <li key={prod.productoId} className={estilos.itemRanking}>
                    <div className={estilos.infoRanking}>
                      <span className={estilos.posicionRanking}>
                        {`#${index + 1}`}
                      </span>
                      <span className={estilos.nombreRanking}>
                        {prod.titulo}
                      </span>
                    </div>
                    <span className={estilos.badgeCantidadRanking}>
                      {`${prod.unidades} uds.`}
                    </span>
                  </li>
                ))}
              </ul>
            ) : (
              <p className={estilos.mensajeVacio}>
                {"No hay datos de productos vendidos."}
              </p>
            )}
          </div>
        </div>

        {/* Historial de Ventas */}
        <div className="col-12 col-lg-7">
          <div className={estilos.contenidoSeccionBlanco}>
            <h3 className={estilos.subtituloInterno}>
              {"Últimas Ventas Registradas"}
            </h3>

            {ultimasVentas.length ? (
              <div className="table-responsive">
                <table className={estilos.tablaVentas}>
                  <thead>
                    <tr>
                      <th>{"ID"}</th>
                      <th>{"Fecha"}</th>
                      <th>{"Cliente"}</th>
                      <th>{"Total"}</th>
                    </tr>
                  </thead>
                  <tbody>
                    {ultimasVentas.map((ped) => (
                      <tr key={ped.id}>
                        <td>
                          <span className={estilos.badgeIdTabla}>
                            {`#${ped.id.slice(-5).toUpperCase()}`}
                          </span>
                        </td>
                        <td>
                          {new Date(ped.fecha).toLocaleDateString("es-CL")}
                        </td>
                        <td>{ped.correoCliente || "Invitado"}</td>
                        <td className={estilos.montoTabla}>
                          {formatearPrecio(ped.total)}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            ) : (
              <p className={estilos.mensajeVacio}>
                {"Sin registros de pedidos aún."}
              </p>
            )}
          </div>
        </div>
      </div>
    </section>
  );
}

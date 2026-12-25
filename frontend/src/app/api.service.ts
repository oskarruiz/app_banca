import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Page, Producto, ProductoRequest, Solicitud, SolicitudRequest } from './models';

/**
 * Servicio único de acceso a los dos microservicios.
 * Las URLs se derivan del host donde se sirve el frontend,
 * exponiendo los puertos de cada microservicio en docker compose.
 */
@Injectable({ providedIn: 'root' })
export class ApiService {

  readonly productosBase: string;
  readonly solicitudesBase: string;

  constructor(private http: HttpClient) {
    const host = typeof window !== 'undefined' ? window.location.hostname : 'localhost';
    this.productosBase = `http://${host}:8081`;
    this.solicitudesBase = `http://${host}:8082`;
  }

  // ===== Productos =====

  listarProductos(filtros: {
    tipo?: string; estado?: string; tasaMin?: number; tasaMax?: number;
    page?: number; size?: number;
  }): Observable<Page<Producto>> {
    let params = new HttpParams()
      .set('page', (filtros.page ?? 0).toString())
      .set('size', (filtros.size ?? 10).toString());
    if (filtros.tipo) params = params.set('tipo', filtros.tipo);
    if (filtros.estado) params = params.set('estado', filtros.estado);
    if (filtros.tasaMin != null) params = params.set('tasaMin', filtros.tasaMin);
    if (filtros.tasaMax != null) params = params.set('tasaMax', filtros.tasaMax);
    return this.http.get<Page<Producto>>(`${this.productosBase}/api/v1/productos`, { params });
  }

  crearProducto(request: ProductoRequest): Observable<Producto> {
    return this.http.post<Producto>(`${this.productosBase}/api/v1/productos`, request);
  }

  desactivarProducto(codigo: string): Observable<Producto> {
    return this.http.patch<Producto>(
      `${this.productosBase}/api/v1/productos/${codigo}/desactivar`, {});
  }

  activarProducto(codigo: string): Observable<Producto> {
    return this.http.patch<Producto>(
      `${this.productosBase}/api/v1/productos/${codigo}/activar`, {});
  }

  // ===== Solicitudes =====

  crearSolicitud(request: SolicitudRequest): Observable<Solicitud> {
    return this.http.post<Solicitud>(`${this.solicitudesBase}/api/v1/solicitudes`, request);
  }

  aprobarSolicitud(id: number): Observable<Solicitud> {
    return this.http.patch<Solicitud>(
      `${this.solicitudesBase}/api/v1/solicitudes/${id}/aprobar`, {});
  }

  solicitudesDeCliente(documento: string): Observable<Solicitud[]> {
    return this.http.get<Solicitud[]>(
      `${this.solicitudesBase}/api/v1/solicitudes/cliente/${documento}`);
  }
}

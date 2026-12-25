import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from './api.service';
import { Page, Producto, ProductoRequest, Solicitud, SolicitudRequest, TIPOS } from './models';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  title = 'Banca Digital';
  tab: 'catalogo' | 'solicitud' | 'misSolicitudes' | 'admin' = 'catalogo';

  // Catálogo
  productos: Producto[] = [];
  totalProductos = 0;
  pagina = 0;
  tamano = 10;
  filtroTipo = '';
  filtroEstado = '';
  filtroTasaMin?: number;
  filtroTasaMax?: number;
  cargandoCatalogo = false;

  // Formulario de solicitud
  solicitud: SolicitudRequest = {
    numeroDocumento: '', codigoProducto: '', montoInicial: 0, moneda: 'COP'
  };
  solicitudResultado?: Solicitud;
  solicitudError = '';
  enviandoSolicitud = false;

  // Mis solicitudes
  documentoConsulta = '';
  solicitudesCliente: Solicitud[] = [];
  cargandoSolicitudes = false;

  // Admin: crear producto
  tipos = TIPOS;
  producto: ProductoRequest = {
    codigo: '', nombre: '', tipo: 'CUENTA_AHORROS', descripcion: '',
    tasaInteresAnual: 0, montoMinimo: 0, moneda: 'COP'
  };
  productoResultado?: Producto;
  productoError = '';
  guardandoProducto = false;

  mensajeGlobal = '';

  constructor(private api: ApiService) {}

  // ===== Catálogo =====

  cambiarTab(tab: typeof this.tab): void {
    this.tab = tab;
    if (tab === 'catalogo' && this.productos.length === 0) {
      this.cargarCatalogo();
    }
  }

  cargarCatalogo(pagina: number = this.pagina): void {
    this.cargandoCatalogo = true;
    this.pagina = pagina;
    this.api.listarProductos({
      tipo: this.filtroTipo || undefined,
      estado: this.filtroEstado || undefined,
      tasaMin: this.filtroTasaMin,
      tasaMax: this.filtroTasaMax,
      page: this.pagina,
      size: this.tamano
    }).subscribe({
      next: (page: Page<Producto>) => {
        this.productos = page.content;
        this.totalProductos = page.totalElements;
        this.cargandoCatalogo = false;
      },
      error: () => {
        this.mensajeGlobal = 'No fue posible consultar el catálogo de productos.';
        this.cargandoCatalogo = false;
      }
    });
  }

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.totalProductos / this.tamano));
  }

  desactivar(producto: Producto): void {
    this.api.desactivarProducto(producto.codigo).subscribe({
      next: () => {
        this.mensajeGlobal =
          `Producto ${producto.codigo} desactivado. Se publicó el evento y las solicitudes `
          + `pendientes asociadas serán rechazadas con motivo 'producto desactivado'.`;
        this.cargarCatalogo();
      },
      error: () => this.mensajeGlobal = 'No fue posible desactivar el producto.'
    });
  }

  activar(producto: Producto): void {
    this.api.activarProducto(producto.codigo).subscribe({
      next: () => {
        this.mensajeGlobal = `Producto ${producto.codigo} reactivado.`;
        this.cargarCatalogo();
      },
      error: () => this.mensajeGlobal = 'No fue posible activar el producto.'
    });
  }

  // ===== Solicitud =====

  enviarSolicitud(): void {
    this.solicitudResultado = undefined;
    this.solicitudError = '';
    this.enviandoSolicitud = true;
    this.api.crearSolicitud(this.solicitud).subscribe({
      next: (solicitud: Solicitud) => {
        this.solicitudResultado = solicitud;
        this.enviandoSolicitud = false;
      },
      error: (err) => {
        this.enviandoSolicitud = false;
        if (err.status === 503) {
          this.solicitudError = err.error?.message
            ?? 'El servicio de productos no está disponible. Intente más tarde.';
        } else {
          this.solicitudError = err.error?.message ?? 'No fue posible crear la solicitud.';
        }
      }
    });
  }

  // ===== Mis solicitudes =====

  consultarSolicitudes(): void {
    if (!this.documentoConsulta.trim()) { return; }
    this.cargandoSolicitudes = true;
    this.api.solicitudesDeCliente(this.documentoConsulta.trim()).subscribe({
      next: (solicitudes: Solicitud[]) => {
        this.solicitudesCliente = solicitudes;
        this.cargandoSolicitudes = false;
      },
      error: () => {
        this.mensajeGlobal = 'No fue posible consultar las solicitudes.';
        this.cargandoSolicitudes = false;
      }
    });
  }

  aprobar(solicitud: Solicitud): void {
    this.api.aprobarSolicitud(solicitud.id!).subscribe({
      next: (aprobada: Solicitud) => {
        this.mensajeGlobal = `Solicitud ${aprobada.id} aprobada.`;
        this.consultarSolicitudes();
      },
      error: (err) => this.mensajeGlobal = err.error?.message ?? 'No fue posible aprobar.'
    });
  }

  // ===== Admin: crear producto =====

  guardarProducto(): void {
    this.productoResultado = undefined;
    this.productoError = '';
    this.guardandoProducto = true;
    this.api.crearProducto(this.producto).subscribe({
      next: (producto: Producto) => {
        this.productoResultado = producto;
        this.guardandoProducto = false;
        this.producto = {
          codigo: '', nombre: '', tipo: 'CUENTA_AHORROS', descripcion: '',
          tasaInteresAnual: 0, montoMinimo: 0, moneda: 'COP'
        };
      },
      error: (err) => {
        this.guardandoProducto = false;
        this.productoError = err.error?.validationErrors?.join(' ')
          ?? err.error?.message ?? 'No fue posible crear el producto.';
      }
    });
  }
}

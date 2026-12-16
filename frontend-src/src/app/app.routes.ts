import { Routes } from '@angular/router';
import { InicioPage } from './pages/inicio/inicio-page';
import { CategoriaPage } from './pages/categoria/categoria-page';
import { ProductoPage } from './pages/producto/producto-page';
import { ClientePage } from './pages/cliente/cliente-page';
import { ProveedorPage } from './pages/proveedor/proveedor-page';
import { CompraPage } from './pages/compra/compra-page';
import { VentaPage } from './pages/venta/venta-page';
import { InventarioPage } from './pages/inventario/inventario-page';
import { CajaPage } from './pages/caja/caja-page';

export const routes: Routes = [
  { path: 'inicio', component: InicioPage },
  { path: 'categorias', component: CategoriaPage },
  { path: 'productos', component: ProductoPage },
  { path: 'clientes', component: ClientePage },
  { path: 'proveedores', component: ProveedorPage },
  { path: 'compras', component: CompraPage },
  { path: 'ventas', component: VentaPage },
  { path: 'inventario', component: InventarioPage },
  { path: 'caja', component: CajaPage },
  { path: '', redirectTo: 'inicio', pathMatch: 'full' },
  { path: '**', redirectTo: 'inicio' }
];

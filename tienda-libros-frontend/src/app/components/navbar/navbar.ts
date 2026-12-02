import { Component, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { Auth } from '../../services/auth';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class Navbar {
  auth = inject(Auth);

  /** Nombre que se muestra junto a "Cerrar sesión": lo que va antes del "@" del correo. */
  nombre = computed(() => this.auth.username().split('@')[0]);

  inicial = computed(() => (this.nombre().charAt(0) || '?').toUpperCase());
}

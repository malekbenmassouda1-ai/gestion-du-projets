import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { ApiService } from './api.service';
import { LibellePipe } from './libelle.pipe';

@Component({
  selector: 'app-root', standalone: true, imports: [RouterOutlet, RouterLink, LibellePipe],
  template: `
    <header>
      <b>Gestion de projets</b>
      @if (api.session; as s) {
        <nav>
          @if (s.role === 'ADMIN') { <a routerLink="/dashboard">Tableau de bord</a><a routerLink="/utilisateurs">Chefs de projet</a> }
          <a routerLink="/projets">Projets</a>
          @if (s.role === 'CHEF_PROJET') { <a routerLink="/employes">Employés</a> }
        </nav>
        <span>{{ s.nom }} ({{ s.role | libelle }}) <button (click)="quitter()">Déconnexion</button></span>
      }
    </header>
    <main><router-outlet /></main>`,
})
export class AppComponent {
  api = inject(ApiService); private router = inject(Router);
  quitter() { this.api.logout(); this.router.navigate(['/login']); }
}

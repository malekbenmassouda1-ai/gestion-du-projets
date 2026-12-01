import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService, tenter } from './api.service';

@Component({
  selector: 'app-login', standalone: true, imports: [FormsModule],
  template: `
    <form class="carte" style="max-width:360px;margin:3rem auto" (ngSubmit)="valider()">
      <h2>Connexion</h2>
      <input name="email" placeholder="Email" [(ngModel)]="email">
      <input name="mdp" type="password" placeholder="Mot de passe" [(ngModel)]="mdp">
      <button>Se connecter</button>
      @if (erreur) { <p class="erreur">{{ erreur }}</p> }
    </form>`,
})
export class LoginComponent {
  private api = inject(ApiService); private router = inject(Router);
  email = ''; mdp = ''; erreur = '';
  async valider() {
    this.erreur = await tenter(() => this.api.login(this.email, this.mdp));
    if (!this.erreur) this.router.navigate([this.api.session!.role === 'ADMIN' ? '/dashboard' : '/projets']);
  }
}

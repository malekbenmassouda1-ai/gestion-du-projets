import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, tenter } from './api.service';

/** L'administrateur crée les comptes des chefs de projet (seule route de gestion d'utilisateurs du backend). */
@Component({
  selector: 'app-utilisateurs', standalone: true, imports: [FormsModule],
  template: `
    <h2>Créer un chef de projet</h2>
    <form class="carte" style="max-width:420px" (ngSubmit)="creer()">
      <input name="nom" placeholder="Nom" [(ngModel)]="nom">
      <input name="email" placeholder="Email" [(ngModel)]="email">
      <input name="mdp" type="password" placeholder="Mot de passe" [(ngModel)]="mdp">
      <button>Créer</button>
      @if (erreur) { <p class="erreur">{{ erreur }}</p> }
      @if (succes) { <p class="badge" data-s="TERMINE">{{ succes }}</p> }
    </form>`,
})
export class UtilisateursComponent {
  private api = inject(ApiService);
  nom = ''; email = ''; mdp = ''; erreur = ''; succes = '';
  async creer() {
    this.succes = '';
    this.erreur = await tenter(() => this.api.creerChef({ nom: this.nom, email: this.email, motDePasse: this.mdp }));
    if (!this.erreur) { this.succes = 'Chef de projet « ' + this.nom + ' » créé.'; this.nom = this.email = this.mdp = ''; }
  }
}

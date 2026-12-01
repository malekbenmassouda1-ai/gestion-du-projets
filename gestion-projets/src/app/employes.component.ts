import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, tenter } from './api.service';
import { Employe, PersonneForm } from './models';

/** Gestion des employés (réservée au chef de projet, comme dans EmployeController). */
@Component({
  selector: 'app-employes', standalone: true, imports: [FormsModule],
  template: `
    <h2>Employés</h2>
    @if (erreur) { <p class="erreur">{{ erreur }}</p> }
    <button (click)="nouveau()">+ Nouvel employé</button>
    @if (edition) {
      <form class="carte" (ngSubmit)="sauver()">
        <input name="nom" placeholder="Nom" [(ngModel)]="edition.nom">
        <input name="email" placeholder="Email" [(ngModel)]="edition.email">
        <input name="mdp" type="password" [placeholder]="edition.id ? 'Nouveau mot de passe (facultatif)' : 'Mot de passe (6 caractères min.)'" [(ngModel)]="edition.motDePasse">
        <div><button>Enregistrer</button><button type="button" class="danger" (click)="edition = null">Annuler</button></div>
      </form>
    }
    <table>
      <tr><th>Nom</th><th>Email</th><th></th></tr>
      @for (e of employes; track e.id) {
        <tr><td>{{ e.nom }}</td><td>{{ e.email }}</td>
          <td><button (click)="modifier(e)">Modifier</button><button class="danger" (click)="supprimer(e)">Supprimer</button></td></tr>
      } @empty { <tr><td colspan="3">Aucun employé.</td></tr> }
    </table>`,
})
export class EmployesComponent {
  private api = inject(ApiService);
  employes: Employe[] = []; erreur = '';
  edition: (PersonneForm & { id: number | null }) | null = null;
  constructor() { this.charger(); }

  async charger() { this.erreur = await tenter(async () => this.employes = await this.api.employes()); }
  nouveau() { this.edition = { id: null, nom: '', email: '', motDePasse: '' }; }
  modifier(e: Employe) { this.edition = { id: e.id, nom: e.nom, email: e.email, motDePasse: '' }; }
  async sauver() {
    const { id, ...form } = this.edition!;
    this.erreur = await tenter(() => this.api.sauverEmploye(id, form));
    if (!this.erreur) { this.edition = null; await this.charger(); }
  }
  async supprimer(e: Employe) {
    if (!confirm('Supprimer ' + e.nom + ' ?')) return;
    this.erreur = await tenter(() => this.api.supprimerEmploye(e.id));
    if (!this.erreur) await this.charger();
  }
}

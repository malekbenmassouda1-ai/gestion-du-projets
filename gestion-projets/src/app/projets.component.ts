import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService, tenter } from './api.service';
import { LibellePipe } from './libelle.pipe';
import { Projet, ProjetForm } from './models';

@Component({
  selector: 'app-projets', standalone: true, imports: [FormsModule, RouterLink, LibellePipe],
  template: `
    <h2>Projets</h2>
    @if (erreur) { <p class="erreur">{{ erreur }}</p> }
    @if (chef) { <button (click)="nouveau()">+ Nouveau projet</button> }
    @if (edition) {
      <form class="carte" (ngSubmit)="sauver()">
        <input name="nom" placeholder="Nom (unique)" [(ngModel)]="edition.nom">
        <textarea name="desc" placeholder="Description" [(ngModel)]="edition.description"></textarea>
        <label>Début <input name="d1" type="date" [(ngModel)]="edition.dateDebut"></label>
        <label>Fin <input name="d2" type="date" [(ngModel)]="edition.dateFin"></label>
        <div><button>Enregistrer</button><button type="button" class="danger" (click)="edition = null">Annuler</button></div>
      </form>
    }
    <table>
      <tr><th>Nom</th><th>Chef</th><th>Début</th><th>Fin</th><th>Tâches</th><th>État</th><th></th></tr>
      @for (p of projets; track p.id) {
        <tr>
          <td><a [routerLink]="['/projets', p.id]">{{ p.nom }}</a></td><td>{{ p.chefProjetNom }}</td>
          <td>{{ p.dateDebut }}</td><td>{{ p.dateFin }}</td><td>{{ p.nombreTaches }}</td>
          <td><span class="badge" [attr.data-s]="p.statut">{{ p.statut | libelle }}</span></td>
          <td>@if (chef) { <button (click)="modifier(p)">Modifier</button><button class="danger" (click)="supprimer(p)">Supprimer</button> }</td>
        </tr>
      } @empty { <tr><td colspan="7">Aucun projet.</td></tr> }
    </table>`,
})
export class ProjetsComponent {
  api = inject(ApiService);
  projets: Projet[] = []; erreur = '';
  edition: (ProjetForm & { id: number | null }) | null = null;
  constructor() { this.charger(); }
  get chef() { return this.api.session?.role === 'CHEF_PROJET'; }

  async charger() { this.erreur = await tenter(async () => this.projets = await this.api.projets()); }
  nouveau() { this.edition = { id: null, nom: '', description: '', dateDebut: '', dateFin: '' }; }
  modifier(p: Projet) { this.edition = { id: p.id, nom: p.nom, description: p.description ?? '', dateDebut: p.dateDebut, dateFin: p.dateFin }; }
  async sauver() {
    const { id, ...form } = this.edition!;
    this.erreur = await tenter(() => this.api.sauverProjet(id, form));
    if (!this.erreur) { this.edition = null; await this.charger(); }
  }
  async supprimer(p: Projet) {
    if (!confirm('Supprimer « ' + p.nom + ' » ?')) return;
    this.erreur = await tenter(() => this.api.supprimerProjet(p.id));
    if (!this.erreur) await this.charger();
  }
}

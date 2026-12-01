import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiService, tenter } from './api.service';
import { LibellePipe } from './libelle.pipe';
import { Avancement, Employe, PRIORITES, Projet, STATUTS_TACHE, StatutTache, Tache, TacheForm } from './models';

@Component({
  selector: 'app-projet-detail', standalone: true, imports: [FormsModule, RouterLink, LibellePipe],
  template: `
    <a routerLink="/projets">← Projets</a>
    @if (erreur) { <p class="erreur">{{ erreur }}</p> }
    @if (projet) {
      <h2>{{ projet.nom }} <span class="badge" [attr.data-s]="projet.statut">{{ projet.statut | libelle }}</span></h2>
      <p>{{ projet.description }} — du {{ projet.dateDebut }} au {{ projet.dateFin }} — chef : {{ projet.chefProjetNom }}</p>
      @if (avancement) {
        <div class="ligne"><span>Avancement</span><div class="barre"><i [style.width.%]="avancement.pourcentageAvancement"></i></div>
          <b>{{ avancement.pourcentageAvancement }}%</b></div>
      }

      <div class="barre-outils">
        <input placeholder="Rechercher…" [(ngModel)]="q">
        <select [(ngModel)]="fStatut"><option value="">Tous les statuts</option>@for (s of statuts; track s) { <option [value]="s">{{ s | libelle }}</option> }</select>
        <select [(ngModel)]="fPriorite"><option value="">Toutes priorités</option>@for (p of priorites; track p) { <option [value]="p">{{ p | libelle }}</option> }</select>
        <select [(ngModel)]="tri"><option value="dateLimite">Tri : date limite</option><option value="titre">Tri : titre</option><option value="priorite">Tri : priorité</option></select>
        @if (chef) { <button (click)="nouvelle()">+ Nouvelle tâche</button> }
      </div>

      @if (edition) {
        <form class="carte" (ngSubmit)="sauver()">
          <input name="titre" placeholder="Titre" [(ngModel)]="edition.titre">
          <textarea name="desc" placeholder="Description" [(ngModel)]="edition.description"></textarea>
          <select name="pri" [(ngModel)]="edition.priorite">@for (p of priorites; track p) { <option [value]="p">{{ p | libelle }}</option> }</select>
          <label>Date limite <input name="dl" type="date" [(ngModel)]="edition.dateLimite"></label>
          <select name="emp" [(ngModel)]="edition.employeId">
            <option [ngValue]="null">Non affectée</option>
            @for (e of employes; track e.id) { <option [ngValue]="e.id">{{ e.nom }}</option> }
          </select>
          <div><button>Enregistrer</button><button type="button" class="danger" (click)="edition = null">Annuler</button></div>
        </form>
      }

      <table>
        <tr><th>Titre</th><th>Priorité</th><th>Statut</th><th>Employé</th><th>Date limite</th><th></th></tr>
        @for (t of visibles; track t.id) {
          <tr>
            <td>{{ t.titre }}<br><small>{{ t.description }}</small></td><td>{{ t.priorite | libelle }}</td>
            <td>
              @if (api.session!.role === 'ADMIN') { {{ t.statut | libelle }} } @else {
                <select [ngModel]="t.statut" (ngModelChange)="changer(t, $event)">@for (s of statuts; track s) { <option [value]="s">{{ s | libelle }}</option> }</select>
              }
            </td>
            <td>{{ t.employeNom ?? '—' }}</td>
            <td>{{ t.dateLimite }} @if (t.enRetard) { <span class="badge retard">En retard</span> }</td>
            <td>@if (chef) { <button (click)="modifier(t)">Modifier</button><button class="danger" (click)="supprimer(t)">Supprimer</button> }</td>
          </tr>
        } @empty { <tr><td colspan="6">Aucune tâche.</td></tr> }
      </table>
    }`,
})
export class ProjetDetailComponent {
  api = inject(ApiService);
  id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));
  statuts = STATUTS_TACHE; priorites = PRIORITES;
  projet: Projet | null = null; avancement: Avancement | null = null; taches: Tache[] = []; employes: Employe[] = [];
  q = ''; fStatut = ''; fPriorite = ''; tri: 'titre' | 'dateLimite' | 'priorite' = 'dateLimite';
  edition: (TacheForm & { id: number | null }) | null = null; erreur = '';

  constructor() { this.charger(); }
  get chef() { return this.api.session?.role === 'CHEF_PROJET'; }

  async charger() {
    this.erreur = await tenter(async () => {
      [this.projet, this.avancement, this.taches] = await Promise.all([this.api.projet(this.id), this.api.avancement(this.id), this.api.taches(this.id)]);
      if (this.chef) this.employes = await this.api.employes();
    });
  }

  /** Recherche + filtres + tri appliqués à la liste des tâches. */
  get visibles() {
    const q = this.q.toLowerCase(), tri = this.tri;
    return this.taches
      .filter(t => ((t.titre ?? '') + ' ' + (t.description ?? '')).toLowerCase().includes(q))
      .filter(t => !this.fStatut || t.statut === this.fStatut)
      .filter(t => !this.fPriorite || t.priorite === this.fPriorite)
      .sort((a, b) => tri === 'priorite' ? PRIORITES.indexOf(b.priorite) - PRIORITES.indexOf(a.priorite) : a[tri].localeCompare(b[tri]));
  }

  nouvelle() { this.edition = { id: null, titre: '', description: '', priorite: 'MOYENNE', dateLimite: '', projetId: this.id, employeId: null }; }
  modifier(t: Tache) {
    this.edition = { id: t.id, titre: t.titre, description: t.description ?? '', priorite: t.priorite, dateLimite: t.dateLimite, projetId: this.id, employeId: t.employeId };
  }
  async sauver() {
    const { id, ...form } = this.edition!;
    this.erreur = await tenter(() => this.api.sauverTache(id, form));
    if (!this.erreur) { this.edition = null; await this.charger(); }
  }
  async supprimer(t: Tache) {
    if (!confirm('Supprimer cette tâche ?')) return;
    this.erreur = await tenter(() => this.api.supprimerTache(t.id));
    if (!this.erreur) await this.charger();
  }
  async changer(t: Tache, s: StatutTache) {
    this.erreur = await tenter(() => this.api.changerStatut(t.id, s));
    await this.charger(); // l'état du projet et l'avancement sont recalculés par le backend
  }
}

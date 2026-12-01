import { Component, inject } from '@angular/core';
import { ApiService, tenter } from './api.service';
import { Groupe, Ligne } from './models';

@Component({
  selector: 'app-dashboard', standalone: true,
  template: `
    <h2>Tableau de bord</h2>
    @if (erreur) { <p class="erreur">{{ erreur }}</p> }
    @for (g of groupes; track g.titre) {
      <section class="carte">
        <h3>{{ g.titre }}</h3>
        @for (l of g.lignes; track l.libelle) {
          <div class="ligne"><span>{{ l.libelle }}</span><div class="barre"><i [style.width.%]="pct(g.lignes, l)"></i></div><b>{{ l.n }}</b></div>
        }
      </section>
    }`,
})
export class DashboardComponent {
  private api = inject(ApiService);
  groupes: Groupe[] = []; erreur = '';
  constructor() { tenter(async () => this.groupes = await this.api.statistiques()).then(e => this.erreur = e); }
  pct(lignes: Ligne[], l: Ligne) { return (l.n * 100) / Math.max(1, ...lignes.map(x => x.n)); }
}

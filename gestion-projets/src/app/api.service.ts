import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { Avancement, Employe, Groupe, LIBELLE, Ligne, PRIORITES, PersonneForm, Projet, ProjetForm, STATUTS_PROJET, STATUTS_TACHE, Session, StatutTache, Tache, TacheForm } from './models';

/** Exécute une action et renvoie le message d'erreur à afficher ('' si tout va bien). */
export async function tenter(action: () => Promise<unknown>): Promise<string> {
  try { await action(); return ''; } catch (e) {
    const h = e as HttpErrorResponse;
    if (h.status === 0) return 'Serveur injoignable : vérifiez que le backend est démarré.';
    if (h.status === 403) return h.error?.message ?? 'Action non autorisée.';
    return h.error?.message ?? 'Erreur inattendue.';
  }
}

/** Seul point de contact avec le backend Spring Boot (REST + JWT). Le jeton est ajouté par l'intercepteur. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);
  session: Session | null = JSON.parse(sessionStorage.getItem('session') ?? 'null');
  get token() { return this.session?.token ?? null; }
  private get<T>(url: string) { return firstValueFrom(this.http.get<T>(url)); }

  // ---------- Authentification
  async login(email: string, motDePasse: string) {
    this.session = await firstValueFrom(this.http.post<Session>('/api/auth/login', { email: email.trim(), motDePasse }));
    sessionStorage.setItem('session', JSON.stringify(this.session));
  }
  logout() { this.session = null; sessionStorage.removeItem('session'); }

  // ---------- Projets (l'URL dépend du rôle, comme dans ProjetController)
  projets() {
    const url = { ADMIN: '/api/projets', CHEF_PROJET: '/api/projets/mes-projets', EMPLOYE: '/api/projets/mes-affectations' }[this.session!.role];
    return this.get<Projet[]>(url);
  }
  projet(id: number) { return this.get<Projet>(`/api/projets/${id}`); }
  avancement(id: number) { return this.get<Avancement>(`/api/projets/${id}/avancement`); }
  sauverProjet(id: number | null, f: ProjetForm) {
    return firstValueFrom(id ? this.http.put<Projet>(`/api/projets/${id}`, f) : this.http.post<Projet>('/api/projets', f));
  }
  supprimerProjet(id: number) { return firstValueFrom(this.http.delete(`/api/projets/${id}`)); }

  // ---------- Tâches (le backend n'a pas de filtre par projet : on filtre ici ; l'employé ne garde que les siennes)
  async taches(projetId: number) {
    const moi = this.session!;
    return (await this.get<Tache[]>('/api/taches')).filter(t => t.projetId === projetId && (moi.role !== 'EMPLOYE' || t.employeId === moi.id));
  }
  sauverTache(id: number | null, f: TacheForm) {
    return firstValueFrom(id ? this.http.put<Tache>(`/api/taches/${id}`, f) : this.http.post<Tache>('/api/taches', f));
  }
  changerStatut(id: number, statut: StatutTache) { return firstValueFrom(this.http.patch<Tache>(`/api/taches/${id}/statut`, { statut })); }
  supprimerTache(id: number) { return firstValueFrom(this.http.delete(`/api/taches/${id}`)); }

  // ---------- Employés (chef de projet) et chefs de projet (administrateur)
  employes() { return this.get<Employe[]>('/api/employes'); }
  sauverEmploye(id: number | null, f: PersonneForm) {
    return firstValueFrom(id ? this.http.put<Employe>(`/api/employes/${id}`, f) : this.http.post<Employe>('/api/employes', f));
  }
  supprimerEmploye(id: number) { return firstValueFrom(this.http.delete(`/api/employes/${id}`)); }
  creerChef(f: PersonneForm) { return firstValueFrom(this.http.post('/api/utilisateurs/chefs', f)); }

  // ---------- Statistiques (aucune route dédiée dans le backend : calculées à partir des projets et des tâches)
  async statistiques(): Promise<Groupe[]> {
    const [ps, ts] = await Promise.all([this.projets(), this.get<Tache[]>('/api/taches')]);
    const par = <T>(items: T[], cles: string[], cle: (x: T) => string): Ligne[] =>
      cles.map(c => ({ libelle: LIBELLE[c] ?? c, n: items.filter(x => cle(x) === c).length }));
    const noms = [...new Set(ts.map(t => t.employeNom).filter((n): n is string => !!n))];
    return [
      { titre: 'Projets par état', lignes: par(ps, STATUTS_PROJET, p => p.statut) },
      { titre: 'Tâches par statut', lignes: par(ts, STATUTS_TACHE, t => t.statut) },
      { titre: 'Tâches par priorité', lignes: par(ts, PRIORITES, t => t.priorite) },
      { titre: 'Tâches par employé', lignes: [...par(ts, noms, t => t.employeNom ?? ''), { libelle: 'Non affectées', n: ts.filter(t => !t.employeId).length }] },
      { titre: 'Alertes', lignes: [{ libelle: 'Tâches en retard', n: ts.filter(t => t.enRetard).length }] },
    ];
  }
}

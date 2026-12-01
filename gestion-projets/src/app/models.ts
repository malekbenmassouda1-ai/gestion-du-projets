// Types alignés sur les DTO du backend (les enums arrivent sous leur nom : CHEF_PROJET, EN_COURS...).
export type Role = 'ADMIN' | 'CHEF_PROJET' | 'EMPLOYE';
export type StatutTache = 'NON_COMMENCEE' | 'EN_COURS' | 'TERMINEE';
export type StatutProjet = 'NON_COMMENCE' | 'EN_COURS' | 'TERMINE';
export type Priorite = 'FAIBLE' | 'MOYENNE' | 'HAUTE';

export const STATUTS_TACHE: StatutTache[] = ['NON_COMMENCEE', 'EN_COURS', 'TERMINEE'];
export const STATUTS_PROJET: StatutProjet[] = ['NON_COMMENCE', 'EN_COURS', 'TERMINE'];
export const PRIORITES: Priorite[] = ['FAIBLE', 'MOYENNE', 'HAUTE'];

/** Libellés affichés à l'écran pour chaque valeur d'enum. */
export const LIBELLE: Record<string, string> = {
  ADMIN: 'Administrateur', CHEF_PROJET: 'Chef de projet', EMPLOYE: 'Employé',
  NON_COMMENCEE: 'Non commencée', EN_COURS: 'En cours', TERMINEE: 'Terminée',
  NON_COMMENCE: 'Non commencé', TERMINE: 'Terminé',
  FAIBLE: 'Faible', MOYENNE: 'Moyenne', HAUTE: 'Haute',
};

export interface Session { token: string; id: number; nom: string; email: string; role: Role; } // LoginResponse
export interface Projet {
  id: number; nom: string; description: string | null; dateDebut: string; dateFin: string;
  statut: StatutProjet; chefProjetId: number; chefProjetNom: string; nombreTaches: number;
}
export interface Tache {
  id: number; titre: string; description: string | null; statut: StatutTache; priorite: Priorite; dateLimite: string;
  projetId: number; projetNom: string; employeId: number | null; employeNom: string | null; enRetard: boolean;
}
export interface Employe { id: number; nom: string; email: string; }
export interface Avancement { totalTaches: number; tachesTerminees: number; pourcentageAvancement: number; }

// Corps des requêtes (ProjetRequest, TacheRequest, EmployeRequest, UtilisateurRequest)
export interface ProjetForm { nom: string; description: string; dateDebut: string; dateFin: string; }
export interface TacheForm { titre: string; description: string; priorite: Priorite; dateLimite: string; projetId: number; employeId: number | null; }
export interface PersonneForm { nom: string; email: string; motDePasse: string; }

export interface Ligne { libelle: string; n: number; }
export interface Groupe { titre: string; lignes: Ligne[]; }

import { inject } from '@angular/core';
import { CanActivateFn, Router, Routes } from '@angular/router';
import { ApiService } from './api.service';
import { DashboardComponent } from './dashboard.component';
import { EmployesComponent } from './employes.component';
import { LoginComponent } from './login.component';
import { ProjetDetailComponent } from './projet-detail.component';
import { ProjetsComponent } from './projets.component';
import { UtilisateursComponent } from './utilisateurs.component';

/** Garde : bloque l'accès si non connecté ou si le rôle n'est pas autorisé pour la page (le backend revérifie toujours). */
const garde: CanActivateFn = route => {
  const s = inject(ApiService).session, roles: string[] | undefined = route.data['roles'];
  return s && (!roles || roles.includes(s.role)) ? true : inject(Router).createUrlTree([s ? '/projets' : '/login']);
};

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'projets', component: ProjetsComponent, canActivate: [garde] },
  { path: 'projets/:id', component: ProjetDetailComponent, canActivate: [garde] },
  { path: 'employes', component: EmployesComponent, canActivate: [garde], data: { roles: ['CHEF_PROJET'] } },
  { path: 'utilisateurs', component: UtilisateursComponent, canActivate: [garde], data: { roles: ['ADMIN'] } },
  { path: 'dashboard', component: DashboardComponent, canActivate: [garde], data: { roles: ['ADMIN'] } },
  { path: '**', redirectTo: 'projets' },
];

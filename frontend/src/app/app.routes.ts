import { Routes } from '@angular/router';
import { authentificationGuard } from './core/guards/authentification.guard';

export const routes: Routes = [
  {
    path: 'connexion',
    data: { mode: 'connexion' },
    loadComponent: () =>
      import('./pages/authentification/authentification-page').then(
        (module) => module.AuthentificationPage
      )
  },
  {
    path: 'inscription',
    data: { mode: 'inscription' },
    loadComponent: () =>
      import('./pages/authentification/authentification-page').then(
        (module) => module.AuthentificationPage
      )
  },
  {
    path: '',
    pathMatch: 'full',
    redirectTo: 'groupes'
  },
  {
    path: 'groupes/nouveau',
    canActivate: [authentificationGuard],
    loadComponent: () =>
      import('./pages/groupe-formulaire/groupe-formulaire-page').then(
        (module) => module.GroupeFormulairePage
      )
  },
  {
    path: 'groupes/:id/modifier',
    canActivate: [authentificationGuard],
    loadComponent: () =>
      import('./pages/groupe-formulaire/groupe-formulaire-page').then(
        (module) => module.GroupeFormulairePage
      )
  },
  {
    path: 'groupes/:groupeId/depenses/nouvelle',
    canActivate: [authentificationGuard],
    loadComponent: () =>
      import('./pages/depense-formulaire/depense-formulaire-page').then(
        (module) => module.DepenseFormulairePage
      )
  },
  {
    path: 'depenses/:id/modifier',
    canActivate: [authentificationGuard],
    loadComponent: () =>
      import('./pages/depense-formulaire/depense-formulaire-page').then(
        (module) => module.DepenseFormulairePage
      )
  },
  {
    path: 'groupes',
    canActivate: [authentificationGuard],
    loadComponent: () => import('./pages/groupes/groupes-page').then((module) => module.GroupesPage)
  },
  {
    path: 'groupes/:id',
    canActivate: [authentificationGuard],
    loadComponent: () =>
      import('./pages/groupe-detail/groupe-detail-page').then((module) => module.GroupeDetailPage)
  },
  {
    path: '**',
    redirectTo: 'groupes'
  }
];

import { Routes } from '@angular/router';
import { authentificationGuard, visiteurGuard } from './core/guards/authentification.guard';

export const routes: Routes = [
  {
    path: 'connexion',
    data: { mode: 'connexion' },
    loadComponent: () =>
      import('./pages/authentification/authentification-page').then(
        (module) => module.AuthentificationPage,
      ),
  },
  {
    path: 'inscription',
    data: { mode: 'inscription' },
    loadComponent: () =>
      import('./pages/authentification/authentification-page').then(
        (module) => module.AuthentificationPage,
      ),
  },
  {
    path: 'verification-courriel',
    loadComponent: () =>
      import('./pages/verification-courriel/verification-courriel-page').then(
        (module) => module.VerificationCourrielPage,
      ),
  },
  {
    path: 'mot-de-passe-oublie',
    loadComponent: () =>
      import('./pages/demande-reinitialisation/demande-reinitialisation-page').then(
        (module) => module.DemandeReinitialisationPage,
      ),
  },
  {
    path: 'reinitialiser-mot-de-passe',
    loadComponent: () =>
      import('./pages/reinitialisation-mot-de-passe/reinitialisation-mot-de-passe-page').then(
        (module) => module.ReinitialisationMotDePassePage,
      ),
  },
  {
    path: 'invitations/acceptation',
    canActivate: [authentificationGuard],
    loadComponent: () =>
      import('./pages/acceptation-invitation/acceptation-invitation-page').then(
        (module) => module.AcceptationInvitationPage,
      ),
  },
  {
    path: '',
    pathMatch: 'full',
    canActivate: [visiteurGuard],
    loadComponent: () =>
      import('./pages/accueil/accueil-page').then((module) => module.AccueilPage),
  },
  {
    path: 'groupes/nouveau',
    canActivate: [authentificationGuard],
    loadComponent: () =>
      import('./pages/groupe-formulaire/groupe-formulaire-page').then(
        (module) => module.GroupeFormulairePage,
      ),
  },
  {
    path: 'groupes/:id/modifier',
    canActivate: [authentificationGuard],
    loadComponent: () =>
      import('./pages/groupe-formulaire/groupe-formulaire-page').then(
        (module) => module.GroupeFormulairePage,
      ),
  },
  {
    path: 'groupes/:groupeId/depenses/nouvelle',
    canActivate: [authentificationGuard],
    loadComponent: () =>
      import('./pages/depense-formulaire/depense-formulaire-page').then(
        (module) => module.DepenseFormulairePage,
      ),
  },
  {
    path: 'depenses/:id/modifier',
    canActivate: [authentificationGuard],
    loadComponent: () =>
      import('./pages/depense-formulaire/depense-formulaire-page').then(
        (module) => module.DepenseFormulairePage,
      ),
  },
  {
    path: 'groupes',
    canActivate: [authentificationGuard],
    loadComponent: () =>
      import('./pages/groupes/groupes-page').then((module) => module.GroupesPage),
  },
  {
    path: 'profil',
    canActivate: [authentificationGuard],
    loadComponent: () => import('./pages/profil/profil-page').then((module) => module.ProfilPage),
  },
  {
    path: 'groupes/:id',
    canActivate: [authentificationGuard],
    loadComponent: () =>
      import('./pages/groupe-detail/groupe-detail-page').then((module) => module.GroupeDetailPage),
  },
  {
    path: '**',
    redirectTo: 'groupes',
  },
];

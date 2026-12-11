import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthentificationService } from '../services/authentification.service';

export const authentificationGuard: CanActivateFn = (_route, etat) => {
  if (inject(AuthentificationService).estAuthentifie()) {
    return true;
  }

  return inject(Router).createUrlTree(['/connexion'], {
    queryParams: { retour: etat.url },
  });
};

export const visiteurGuard: CanActivateFn = () => {
  if (!inject(AuthentificationService).estAuthentifie()) {
    return true;
  }

  return inject(Router).createUrlTree(['/groupes']);
};

import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthentificationService } from '../services/authentification.service';

const routesPubliques = new Set([
  'POST /api/auth/inscription',
  'POST /api/auth/connexion',
  'POST /api/auth/verification-courriel',
  'POST /api/auth/renvoyer-verification',
  'POST /api/auth/reinitialisation',
  'PUT /api/auth/reinitialisation',
]);

export const jetonInterceptor: HttpInterceptorFn = (requete, suivant) => {
  const jeton = inject(AuthentificationService).jeton();
  const routePublique = routesPubliques.has(`${requete.method} ${requete.url}`);
  if (!jeton || !requete.url.startsWith('/api/') || routePublique) {
    return suivant(requete);
  }

  return suivant(
    requete.clone({
      setHeaders: { Authorization: `Bearer ${jeton}` },
    }),
  );
};

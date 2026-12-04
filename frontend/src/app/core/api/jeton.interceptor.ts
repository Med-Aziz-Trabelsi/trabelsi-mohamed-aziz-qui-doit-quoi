import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthentificationService } from '../services/authentification.service';

export const jetonInterceptor: HttpInterceptorFn = (requete, suivant) => {
  const jeton = inject(AuthentificationService).jeton();
  if (!jeton || !requete.url.startsWith('/api/') || requete.url.startsWith('/api/auth/')) {
    return suivant(requete);
  }

  return suivant(requete.clone({
    setHeaders: { Authorization: `Bearer ${jeton}` }
  }));
};

import { HttpErrorResponse } from '@angular/common/http';

export function messageErreurApi(erreur: unknown, messageParDefaut: string): string {
  if (erreur instanceof HttpErrorResponse) {
    const message = erreur.error?.message;
    if (typeof message === 'string' && message.trim()) {
      return message;
    }

    if (erreur.status === 0) {
      return 'Le serveur est momentanément inaccessible. Réessayez plus tard.';
    }
  }

  return messageParDefaut;
}

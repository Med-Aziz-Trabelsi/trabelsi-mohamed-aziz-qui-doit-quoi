import { signal } from '@angular/core';
import { Observable, catchError, defer, finalize, throwError } from 'rxjs';

export class EtatRequetes {
  private requetesActives = 0;

  readonly chargement = signal(false);
  readonly erreur = signal<unknown | null>(null);

  suivre<T>(requete: Observable<T>): Observable<T> {
    return defer(() => {
      this.requetesActives += 1;
      this.chargement.set(true);
      this.erreur.set(null);

      return requete.pipe(
        catchError((erreur: unknown) => {
          this.erreur.set(erreur);
          return throwError(() => erreur);
        }),
        finalize(() => {
          this.requetesActives -= 1;
          this.chargement.set(this.requetesActives > 0);
        })
      );
    });
  }
}

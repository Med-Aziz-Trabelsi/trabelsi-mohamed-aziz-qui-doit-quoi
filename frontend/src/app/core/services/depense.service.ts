import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { URL_API } from '../api/api-url';
import { EtatRequetes } from '../api/etat-requetes';
import { DepenseReponse, DepenseRequete } from '../modeles/depense';

@Injectable({ providedIn: 'root' })
export class DepenseService {
  private readonly http = inject(HttpClient);
  private readonly etatRequetes = new EtatRequetes();

  readonly depenses = signal<DepenseReponse[]>([]);
  readonly depensesTriees = computed(() =>
    [...this.depenses()].sort(
      (depenseA, depenseB) =>
        depenseB.date.localeCompare(depenseA.date) || depenseB.id - depenseA.id
    )
  );
  readonly chargement = this.etatRequetes.chargement;
  readonly erreur = this.etatRequetes.erreur;

  lister(groupeId?: number): Observable<DepenseReponse[]> {
    const params = groupeId === undefined ? undefined : new HttpParams().set('groupeId', groupeId);

    return this.etatRequetes.suivre(
      this.http.get<DepenseReponse[]>(`${URL_API}/depenses`, { params }).pipe(
        tap((depenses) => this.depenses.set(depenses))
      )
    );
  }

  obtenir(id: number): Observable<DepenseReponse> {
    return this.etatRequetes.suivre(this.http.get<DepenseReponse>(`${URL_API}/depenses/${id}`));
  }

  creer(requete: DepenseRequete): Observable<DepenseReponse> {
    return this.etatRequetes.suivre(
      this.http.post<DepenseReponse>(`${URL_API}/depenses`, requete).pipe(
        tap((depense) => this.depenses.update((depenses) => [depense, ...depenses]))
      )
    );
  }

  modifier(id: number, requete: DepenseRequete): Observable<DepenseReponse> {
    return this.etatRequetes.suivre(
      this.http.put<DepenseReponse>(`${URL_API}/depenses/${id}`, requete).pipe(
        tap((depenseModifiee) =>
          this.depenses.update((depenses) =>
            depenses.map((depense) => (depense.id === depenseModifiee.id ? depenseModifiee : depense))
          )
        )
      )
    );
  }

  supprimer(id: number): Observable<void> {
    return this.etatRequetes.suivre(
      this.http.delete<void>(`${URL_API}/depenses/${id}`).pipe(
        tap(() => this.depenses.update((depenses) => depenses.filter((depense) => depense.id !== id)))
      )
    );
  }
}

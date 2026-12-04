import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { URL_API } from '../api/api-url';
import { EtatRequetes } from '../api/etat-requetes';
import { MembreReponse, MembreRequete } from '../modeles/membre';

@Injectable({ providedIn: 'root' })
export class MembreService {
  private readonly http = inject(HttpClient);
  private readonly etatRequetes = new EtatRequetes();

  readonly membres = signal<MembreReponse[]>([]);
  readonly membresTries = computed(() =>
    [...this.membres()].sort((membreA, membreB) => membreA.nom.localeCompare(membreB.nom, 'fr'))
  );
  readonly chargement = this.etatRequetes.chargement;
  readonly erreur = this.etatRequetes.erreur;

  lister(groupeId?: number): Observable<MembreReponse[]> {
    const params = groupeId === undefined ? undefined : new HttpParams().set('groupeId', groupeId);

    return this.etatRequetes.suivre(
      this.http.get<MembreReponse[]>(`${URL_API}/membres`, { params }).pipe(
        tap((membres) => this.membres.set(membres))
      )
    );
  }

  obtenir(id: number): Observable<MembreReponse> {
    return this.etatRequetes.suivre(this.http.get<MembreReponse>(`${URL_API}/membres/${id}`));
  }

  creer(requete: MembreRequete): Observable<MembreReponse> {
    return this.etatRequetes.suivre(
      this.http.post<MembreReponse>(`${URL_API}/membres`, requete).pipe(
        tap((membre) => this.membres.update((membres) => [...membres, membre]))
      )
    );
  }

  modifier(id: number, requete: MembreRequete): Observable<MembreReponse> {
    return this.etatRequetes.suivre(
      this.http.put<MembreReponse>(`${URL_API}/membres/${id}`, requete).pipe(
        tap((membreModifie) =>
          this.membres.update((membres) =>
            membres.map((membre) => (membre.id === membreModifie.id ? membreModifie : membre))
          )
        )
      )
    );
  }

  supprimer(id: number): Observable<void> {
    return this.etatRequetes.suivre(
      this.http.delete<void>(`${URL_API}/membres/${id}`).pipe(
        tap(() => this.membres.update((membres) => membres.filter((membre) => membre.id !== id)))
      )
    );
  }
}

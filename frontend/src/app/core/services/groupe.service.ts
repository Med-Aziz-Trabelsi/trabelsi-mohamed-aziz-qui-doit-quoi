import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { URL_API } from '../api/api-url';
import { EtatRequetes } from '../api/etat-requetes';
import { GroupeReponse, GroupeRequete } from '../modeles/groupe';
import { SoldeReponse } from '../modeles/solde';

@Injectable({ providedIn: 'root' })
export class GroupeService {
  private readonly http = inject(HttpClient);
  private readonly etatRequetes = new EtatRequetes();

  readonly groupes = signal<GroupeReponse[]>([]);
  readonly groupesTries = computed(() =>
    [...this.groupes()].sort((groupeA, groupeB) => groupeA.nom.localeCompare(groupeB.nom, 'fr'))
  );
  readonly chargement = this.etatRequetes.chargement;
  readonly erreur = this.etatRequetes.erreur;

  lister(): Observable<GroupeReponse[]> {
    return this.etatRequetes.suivre(
      this.http.get<GroupeReponse[]>(`${URL_API}/groupes`).pipe(
        tap((groupes) => this.groupes.set(groupes))
      )
    );
  }

  obtenir(id: number): Observable<GroupeReponse> {
    return this.etatRequetes.suivre(this.http.get<GroupeReponse>(`${URL_API}/groupes/${id}`));
  }

  soldes(id: number): Observable<SoldeReponse[]> {
    return this.etatRequetes.suivre(this.http.get<SoldeReponse[]>(`${URL_API}/groupes/${id}/soldes`));
  }

  creer(requete: GroupeRequete): Observable<GroupeReponse> {
    return this.etatRequetes.suivre(
      this.http.post<GroupeReponse>(`${URL_API}/groupes`, requete).pipe(
        tap((groupe) => this.groupes.update((groupes) => [...groupes, groupe]))
      )
    );
  }

  modifier(id: number, requete: GroupeRequete): Observable<GroupeReponse> {
    return this.etatRequetes.suivre(
      this.http.put<GroupeReponse>(`${URL_API}/groupes/${id}`, requete).pipe(
        tap((groupeModifie) =>
          this.groupes.update((groupes) =>
            groupes.map((groupe) => (groupe.id === groupeModifie.id ? groupeModifie : groupe))
          )
        )
      )
    );
  }

  supprimer(id: number): Observable<void> {
    return this.etatRequetes.suivre(
      this.http.delete<void>(`${URL_API}/groupes/${id}`).pipe(
        tap(() => this.groupes.update((groupes) => groupes.filter((groupe) => groupe.id !== id)))
      )
    );
  }
}

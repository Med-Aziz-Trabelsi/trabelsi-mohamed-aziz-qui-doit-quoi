import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import {
  ReponseAuthentification,
  RequeteAuthentification,
  Utilisateur
} from '../modeles/authentification';

@Injectable({ providedIn: 'root' })
export class AuthentificationService {
  private readonly http = inject(HttpClient);

  readonly jeton = signal<string | null>(null);
  readonly utilisateur = signal<Utilisateur | null>(null);

  inscrire(requete: RequeteAuthentification): Observable<ReponseAuthentification> {
    return this.http
      .post<ReponseAuthentification>('/api/auth/inscription', requete)
      .pipe(tap((reponse) => this.installerSession(reponse)));
  }

  connecter(requete: RequeteAuthentification): Observable<ReponseAuthentification> {
    return this.http
      .post<ReponseAuthentification>('/api/auth/connexion', requete)
      .pipe(tap((reponse) => this.installerSession(reponse)));
  }

  estAuthentifie(): boolean {
    return this.jeton() !== null;
  }

  installerSession(reponse: ReponseAuthentification): void {
    this.jeton.set(reponse.jeton);
    this.utilisateur.set(reponse.utilisateur);
  }

  deconnecter(): void {
    this.jeton.set(null);
    this.utilisateur.set(null);
  }
}

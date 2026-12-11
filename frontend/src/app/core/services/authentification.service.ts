import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import {
  MessageReponse,
  ReponseAuthentification,
  RequeteChangementMotDePasse,
  RequeteConnexion,
  RequeteCourriel,
  RequeteInscription,
  RequeteNomUtilisateur,
  RequeteReinitialisationMotDePasse,
  RequeteVerificationCourriel,
  Utilisateur,
} from '../modeles/authentification';

@Injectable({ providedIn: 'root' })
export class AuthentificationService {
  private readonly http = inject(HttpClient);

  readonly jeton = signal<string | null>(null);
  readonly utilisateur = signal<Utilisateur | null>(null);

  inscrire(requete: RequeteInscription): Observable<MessageReponse> {
    return this.http.post<MessageReponse>('/api/auth/inscription', requete);
  }

  connecter(requete: RequeteConnexion): Observable<ReponseAuthentification> {
    return this.http
      .post<ReponseAuthentification>('/api/auth/connexion', requete)
      .pipe(tap((reponse) => this.installerSession(reponse)));
  }

  mettreAJourProfil(requete: RequeteNomUtilisateur): Observable<Utilisateur> {
    return this.http.put<Utilisateur>('/api/auth/profil', requete).pipe(
      tap((utilisateur) => this.utilisateur.set(utilisateur))
    );
  }

  changerMotDePasse(requete: RequeteChangementMotDePasse): Observable<void> {
    return this.http.put<void>('/api/auth/mot-de-passe', requete);
  }

  verifierCourriel(requete: RequeteVerificationCourriel): Observable<MessageReponse> {
    return this.http.post<MessageReponse>('/api/auth/verification-courriel', requete);
  }

  renvoyerVerification(requete: RequeteCourriel): Observable<MessageReponse> {
    return this.http.post<MessageReponse>('/api/auth/renvoyer-verification', requete);
  }

  demanderReinitialisation(requete: RequeteCourriel): Observable<MessageReponse> {
    return this.http.post<MessageReponse>('/api/auth/reinitialisation', requete);
  }

  reinitialiserMotDePasse(requete: RequeteReinitialisationMotDePasse): Observable<void> {
    return this.http.put<void>('/api/auth/reinitialisation', requete);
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

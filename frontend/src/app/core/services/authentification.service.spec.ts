import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, describe, expect, it } from 'vitest';
import { AuthentificationService } from './authentification.service';

describe('AuthentificationService', () => {
  let service: AuthentificationService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [AuthentificationService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AuthentificationService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('inscrit un compte sans installer de session avant la vérification du courriel', () => {
    service
      .inscrire({
        email: 'camille@example.test',
        nomUtilisateur: 'camille',
        motDePasse: 'MotDePasseExemple2026!',
      })
      .subscribe((reponse) => expect(reponse.message).toContain('vérification'));

    const requete = http.expectOne('/api/auth/inscription');
    expect(requete.request.method).toBe('POST');
    requete.flush({
      message: 'Un lien de vérification a été envoyé à cette adresse courriel.',
    });

    expect(service.estAuthentifie()).toBe(false);
    expect(service.utilisateur()).toBeNull();
  });

  it('conserve le jeton et le compte uniquement dans la mémoire, puis les efface à la déconnexion', () => {
    service
      .connecter({ email: 'camille@example.test', motDePasse: 'MotDePasseExemple2026!' })
      .subscribe();
    const requete = http.expectOne('/api/auth/connexion');
    expect(requete.request.method).toBe('POST');
    expect(requete.request.body.email).toBe('camille@example.test');
    requete.flush({
      jeton: 'jeton-de-session',
      type: 'Bearer',
      expireDans: 3600,
      utilisateur: { email: 'camille@example.test', nomUtilisateur: 'camille', role: 'UTILISATEUR' },
    });

    expect(service.estAuthentifie()).toBe(true);
    expect(service.jeton()).toBe('jeton-de-session');
    expect(service.utilisateur()?.email).toBe('camille@example.test');

    service.deconnecter();

    expect(service.estAuthentifie()).toBe(false);
    expect(service.jeton()).toBeNull();
    expect(service.utilisateur()).toBeNull();
  });

  it('envoie une requête authentifiée de changement de mot de passe sans remplacer la session', () => {
    service.installerSession({
      jeton: 'jeton-de-session',
      type: 'Bearer',
      expireDans: 3600,
      utilisateur: { email: 'camille@example.test', nomUtilisateur: 'camille', role: 'UTILISATEUR' },
    });

    service
      .changerMotDePasse({
        motDePasseActuel: 'MotDePasseActuel2026!',
        nouveauMotDePasse: 'NouveauMotDePasse2026!',
      })
      .subscribe();

    const requete = http.expectOne('/api/auth/mot-de-passe');
    expect(requete.request.method).toBe('PUT');
    expect(requete.request.body.motDePasseActuel).toBe('MotDePasseActuel2026!');
    requete.flush(null, { status: 204, statusText: 'No Content' });

    expect(service.jeton()).toBe('jeton-de-session');
    expect(service.utilisateur()?.email).toBe('camille@example.test');
  });

  it('expose les appels de vérification et de récupération du compte', () => {
    service.verifierCourriel({ jeton: 'jeton-verification' }).subscribe();
    const verification = http.expectOne('/api/auth/verification-courriel');
    expect(verification.request.body).toEqual({ jeton: 'jeton-verification' });
    verification.flush({ message: 'Adresse vérifiée.' });

    service.renvoyerVerification({ email: 'camille@example.test' }).subscribe();
    const renvoi = http.expectOne('/api/auth/renvoyer-verification');
    expect(renvoi.request.body).toEqual({ email: 'camille@example.test' });
    renvoi.flush({ message: 'Demande prise en compte.' });

    service.demanderReinitialisation({ email: 'camille@example.test' }).subscribe();
    const demande = http.expectOne('/api/auth/reinitialisation');
    expect(demande.request.method).toBe('POST');
    demande.flush({ message: 'Demande prise en compte.' });

    service
      .reinitialiserMotDePasse({
        jeton: 'jeton-reinitialisation',
        nouveauMotDePasse: 'NouveauMotDePasse2026!',
      })
      .subscribe();
    const reinitialisation = http.expectOne('/api/auth/reinitialisation');
    expect(reinitialisation.request.method).toBe('PUT');
    expect(reinitialisation.request.body.jeton).toBe('jeton-reinitialisation');
    reinitialisation.flush(null, { status: 204, statusText: 'No Content' });
  });
});

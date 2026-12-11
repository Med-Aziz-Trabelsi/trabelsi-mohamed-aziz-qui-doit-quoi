import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, describe, expect, it } from 'vitest';
import { jetonInterceptor } from './jeton.interceptor';
import { AuthentificationService } from '../services/authentification.service';

describe('jetonInterceptor', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([jetonInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('ajoute le jeton Bearer aux appels protégés de l’API', () => {
    TestBed.inject(AuthentificationService).installerSession({
      jeton: 'jeton-de-session',
      type: 'Bearer',
      expireDans: 3600,
      utilisateur: { email: 'camille@example.test', nomUtilisateur: null, role: 'UTILISATEUR' },
    });
    const client = TestBed.inject(HttpClient);
    client.get('/api/groupes').subscribe();

    const requete = http.expectOne('/api/groupes');
    expect(requete.request.headers.get('Authorization')).toBe('Bearer jeton-de-session');
    requete.flush([]);
  });

  it('ne transmet pas le jeton aux routes publiques de connexion et d’inscription', () => {
    TestBed.inject(AuthentificationService).installerSession({
      jeton: 'jeton-de-session',
      type: 'Bearer',
      expireDans: 3600,
      utilisateur: { email: 'camille@example.test', nomUtilisateur: null, role: 'UTILISATEUR' },
    });
    const client = TestBed.inject(HttpClient);
    client.post('/api/auth/inscription', {}).subscribe();
    client.post('/api/auth/connexion', {}).subscribe();

    const inscription = http.expectOne('/api/auth/inscription');
    expect(inscription.request.headers.has('Authorization')).toBe(false);
    inscription.flush({});
    const requete = http.expectOne('/api/auth/connexion');
    expect(requete.request.headers.has('Authorization')).toBe(false);
    requete.flush({});
  });

  it('ne transmet pas le jeton aux actions publiques de vérification et de récupération', () => {
    TestBed.inject(AuthentificationService).installerSession({
      jeton: 'jeton-de-session',
      type: 'Bearer',
      expireDans: 3600,
      utilisateur: { email: 'camille@example.test', nomUtilisateur: null, role: 'UTILISATEUR' },
    });
    const client = TestBed.inject(HttpClient);
    client.post('/api/auth/verification-courriel', {}).subscribe();
    client.post('/api/auth/renvoyer-verification', {}).subscribe();
    client.post('/api/auth/reinitialisation', {}).subscribe();
    client.put('/api/auth/reinitialisation', {}).subscribe();

    const verification = http.expectOne('/api/auth/verification-courriel');
    expect(verification.request.headers.has('Authorization')).toBe(false);
    verification.flush({});
    const renvoi = http.expectOne('/api/auth/renvoyer-verification');
    expect(renvoi.request.headers.has('Authorization')).toBe(false);
    renvoi.flush({});
    const demande = http.expectOne(
      (requete) => requete.method === 'POST' && requete.url === '/api/auth/reinitialisation',
    );
    expect(demande.request.headers.has('Authorization')).toBe(false);
    demande.flush({});
    const reinitialisation = http.expectOne(
      (requete) => requete.method === 'PUT' && requete.url === '/api/auth/reinitialisation',
    );
    expect(reinitialisation.request.headers.has('Authorization')).toBe(false);
    reinitialisation.flush(null, { status: 204, statusText: 'No Content' });
  });

  it('transmet le jeton à la route protégée de changement de mot de passe', () => {
    TestBed.inject(AuthentificationService).installerSession({
      jeton: 'jeton-de-session',
      type: 'Bearer',
      expireDans: 3600,
      utilisateur: { email: 'camille@example.test', nomUtilisateur: null, role: 'UTILISATEUR' },
    });
    const client = TestBed.inject(HttpClient);
    client.put('/api/auth/mot-de-passe', {}).subscribe();

    const requete = http.expectOne('/api/auth/mot-de-passe');
    expect(requete.request.headers.get('Authorization')).toBe('Bearer jeton-de-session');
    requete.flush(null, { status: 204, statusText: 'No Content' });
  });
});

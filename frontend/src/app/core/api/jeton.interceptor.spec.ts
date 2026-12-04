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
        provideHttpClientTesting()
      ]
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('ajoute le jeton Bearer aux appels protégés de l’API', () => {
    TestBed.inject(AuthentificationService).installerSession({
      jeton: 'jeton-de-session',
      type: 'Bearer',
      expireDans: 3600,
      utilisateur: { email: 'camille@example.test', role: 'UTILISATEUR' }
    });
    const client = TestBed.inject(HttpClient);
    client.get('/api/groupes').subscribe();

    const requete = http.expectOne('/api/groupes');
    expect(requete.request.headers.get('Authorization')).toBe('Bearer jeton-de-session');
    requete.flush([]);
  });

  it('ne transmet pas le jeton aux routes publiques d’authentification', () => {
    TestBed.inject(AuthentificationService).installerSession({
      jeton: 'jeton-de-session',
      type: 'Bearer',
      expireDans: 3600,
      utilisateur: { email: 'camille@example.test', role: 'UTILISATEUR' }
    });
    const client = TestBed.inject(HttpClient);
    client.post('/api/auth/connexion', {}).subscribe();

    const requete = http.expectOne('/api/auth/connexion');
    expect(requete.request.headers.has('Authorization')).toBe(false);
    requete.flush({});
  });
});

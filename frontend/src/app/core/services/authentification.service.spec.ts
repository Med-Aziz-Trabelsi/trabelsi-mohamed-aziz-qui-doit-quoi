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
      providers: [AuthentificationService, provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(AuthentificationService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('conserve le jeton et le compte uniquement dans la mémoire, puis les efface à la déconnexion', () => {
    service.connecter({ email: 'camille@example.test', motDePasse: 'MotDePasseExemple2026!' }).subscribe();
    const requete = http.expectOne('/api/auth/connexion');
    expect(requete.request.method).toBe('POST');
    expect(requete.request.body.email).toBe('camille@example.test');
    requete.flush({
      jeton: 'jeton-de-session',
      type: 'Bearer',
      expireDans: 3600,
      utilisateur: { email: 'camille@example.test', role: 'UTILISATEUR' }
    });

    expect(service.estAuthentifie()).toBe(true);
    expect(service.jeton()).toBe('jeton-de-session');
    expect(service.utilisateur()?.email).toBe('camille@example.test');

    service.deconnecter();

    expect(service.estAuthentifie()).toBe(false);
    expect(service.jeton()).toBeNull();
    expect(service.utilisateur()).toBeNull();
  });
});

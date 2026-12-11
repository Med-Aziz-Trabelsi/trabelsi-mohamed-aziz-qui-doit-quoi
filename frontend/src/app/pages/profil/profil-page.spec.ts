import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, describe, expect, it } from 'vitest';
import { AuthentificationService } from '../../core/services/authentification.service';
import { ProfilPage } from './profil-page';

describe('ProfilPage', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [ProfilPage],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    TestBed.inject(AuthentificationService).installerSession({
      jeton: 'jeton-de-test',
      type: 'Bearer',
      expireDans: 3600,
      utilisateur: { email: 'camille@example.test', nomUtilisateur: 'camille', role: 'UTILISATEUR' },
    });
  });

  afterEach(() => http.verify());

  it('affiche les informations du compte sans permettre de modifier le rôle', () => {
    const fixture = TestBed.createComponent(ProfilPage);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('camille@example.test');
    expect(fixture.nativeElement.textContent).toContain('Utilisateur');
    expect(fixture.nativeElement.querySelector('input[type="email"]')).toBeNull();
  });

  it('refuse les confirmations différentes puis soumet le changement valide', () => {
    const fixture = TestBed.createComponent(ProfilPage);
    const page = fixture.componentInstance;
    page.formulaire.setValue({
      motDePasseActuel: 'MotDePasseActuel2026!',
      nouveauMotDePasse: 'NouveauMotDePasse2026!',
      confirmationMotDePasse: 'AutreMotDePasse2026!',
    });
    page.soumettre();

    expect(page.formulaire.hasError('motsDePasseDifferents')).toBe(true);
    http.expectNone('/api/auth/mot-de-passe');

    page.formulaire.controls.confirmationMotDePasse.setValue('NouveauMotDePasse2026!');
    page.soumettre();
    const requete = http.expectOne('/api/auth/mot-de-passe');

    expect(requete.request.method).toBe('PUT');
    expect(requete.request.body).toEqual({
      motDePasseActuel: 'MotDePasseActuel2026!',
      nouveauMotDePasse: 'NouveauMotDePasse2026!',
    });
    requete.flush(null, { status: 204, statusText: 'No Content' });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Le mot de passe a été modifié.');
    expect(page.formulaire.getRawValue()).toEqual({
      motDePasseActuel: '',
      nouveauMotDePasse: '',
      confirmationMotDePasse: '',
    });
  });
});

import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { RouterTestingHarness } from '@angular/router/testing';
import { provideRouter } from '@angular/router';
import { afterEach, describe, expect, it } from 'vitest';
import { routes } from '../../app.routes';
import { AuthentificationService } from '../../core/services/authentification.service';
import { GroupeDetailPage } from './groupe-detail-page';

describe('GroupeDetailPage', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter(routes)]
    });
    TestBed.inject(AuthentificationService).installerSession({
      jeton: 'jeton-de-test',
      type: 'Bearer',
      expireDans: 3600,
      utilisateur: { email: 'test@example.test', nomUtilisateur: null, role: 'ADMIN' }
    });
  });

  afterEach(() => TestBed.inject(HttpTestingController).verify());

  it('valide et enregistre un membre dans le groupe affiché', async () => {
    const harness = await RouterTestingHarness.create();
    const page = await harness.navigateByUrl('/groupes/42', GroupeDetailPage);
    const http = TestBed.inject(HttpTestingController);

    http.expectOne('/api/groupes/42').flush({
      id: 42,
      nom: 'Séjour',
      description: null,
      devise: 'EUR',
      dateCreation: '2026-01-15T10:30:00',
      peutAdministrer: true
    });
    http.expectOne((requete) => requete.url === '/api/membres').flush([]);
    http.expectOne((requete) => requete.url === '/api/depenses').flush([]);
    http.expectOne('/api/groupes/42/soldes').flush([]);

    page.ouvrirCreationMembre();
    page.formulaireMembre.setValue({ nom: 'Lina', email: 'adresse-invalide' });
    page.enregistrerMembre();
    expect(http.match('/api/membres')).toHaveLength(0);

    page.formulaireMembre.setValue({ nom: 'Lina', email: 'lina@example.test' });
    page.enregistrerMembre();
    const creation = http.expectOne('/api/membres');
    expect(creation.request.method).toBe('POST');
    expect(creation.request.body).toEqual({
      nom: 'Lina',
      email: 'lina@example.test',
      groupeId: 42
    });
    creation.flush({
      id: 7,
      nom: 'Lina',
      email: 'lina@example.test',
      groupeId: 42,
      compteLie: false
    });

    http.expectOne('/api/groupes/42').flush({
      id: 42,
      nom: 'Séjour',
      description: null,
      devise: 'EUR',
      dateCreation: '2026-01-15T10:30:00'
    });
    http.expectOne((requete) => requete.url === '/api/membres').flush([
      { id: 7, nom: 'Lina', email: 'lina@example.test', groupeId: 42, compteLie: false }
    ]);
    http.expectOne((requete) => requete.url === '/api/depenses').flush([]);
    http.expectOne('/api/groupes/42/soldes').flush([
      { membreId: 7, nom: 'Lina', solde: 0 }
    ]);

    expect(page.membres().map((membre) => membre.nom)).toEqual(['Lina']);
    expect(page.formulaireMembreOuvert()).toBe(false);
  });

  it('envoie une invitation au nom d’utilisateur et affiche la confirmation', async () => {
    const harness = await RouterTestingHarness.create();
    const page = await harness.navigateByUrl('/groupes/42', GroupeDetailPage);
    const http = TestBed.inject(HttpTestingController);

    http.expectOne('/api/groupes/42').flush({
      id: 42,
      nom: 'Séjour',
      description: null,
      devise: 'EUR',
      dateCreation: '2026-01-15T10:30:00',
      peutAdministrer: true
    });
    http.expectOne((requete) => requete.url === '/api/membres').flush([]);
    http.expectOne((requete) => requete.url === '/api/depenses').flush([]);
    http.expectOne('/api/groupes/42/soldes').flush([]);

    page.ouvrirInvitation();
    page.formulaireInvitation.setValue({ nomUtilisateur: 'compte_existant' });
    page.envoyerInvitation();

    const invitation = http.expectOne('/api/groupes/42/invitations');
    expect(invitation.request.method).toBe('POST');
    expect(invitation.request.body).toEqual({ nomUtilisateur: 'compte_existant' });
    invitation.flush({ message: 'Invitation envoyée.' });

    expect(page.succesInvitation()).toBe('Invitation envoyée.');
    expect(page.formulaireInvitationOuvert()).toBe(false);
    expect(page.envoiInvitation()).toBe(false);
  });
});

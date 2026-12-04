import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { RouterTestingHarness } from '@angular/router/testing';
import { provideRouter, Router } from '@angular/router';
import { afterEach } from 'vitest';
import { routes } from './app.routes';
import { AuthentificationService } from './core/services/authentification.service';
import { AuthentificationPage } from './pages/authentification/authentification-page';
import { DepenseFormulairePage } from './pages/depense-formulaire/depense-formulaire-page';
import { GroupeDetailPage } from './pages/groupe-detail/groupe-detail-page';
import { GroupeFormulairePage } from './pages/groupe-formulaire/groupe-formulaire-page';

describe('routes de l’application', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter(routes)]
    });
    TestBed.inject(AuthentificationService).installerSession({
      jeton: 'jeton-de-test',
      type: 'Bearer',
      expireDans: 3600,
      utilisateur: { email: 'test@example.test', role: 'ADMIN' }
    });
  });

  afterEach(() => TestBed.inject(HttpTestingController).verify());

  it('charge les détails et les soldes du groupe depuis la route', async () => {
    const harness = await RouterTestingHarness.create();
    const page = await harness.navigateByUrl('/groupes/42', GroupeDetailPage);
    const http = TestBed.inject(HttpTestingController);

    http.expectOne('/api/groupes/42').flush({
      id: 42,
      nom: 'Séjour',
      description: 'Dépenses partagées',
      devise: 'EUR',
      dateCreation: '2026-01-15T10:30:00'
    });
    http.expectOne((requete) => requete.url === '/api/membres' && requete.params.get('groupeId') === '42').flush([
      { id: 1, nom: 'Camille', email: 'camille@example.test', groupeId: 42 }
    ]);
    http.expectOne((requete) => requete.url === '/api/depenses' && requete.params.get('groupeId') === '42').flush([
      {
        id: 8,
        titre: 'Repas',
        montant: 24.5,
        date: '2026-01-15',
        payeurId: 1,
        payeurNom: 'Camille',
        groupeId: 42,
        participantsIds: [1]
      }
    ]);
    http.expectOne('/api/groupes/42/soldes').flush([
      { membreId: 1, nom: 'Camille', solde: 0 }
    ]);
    harness.detectChanges();

    expect(page.groupeId()).toBe(42);
    expect(harness.routeNativeElement?.textContent).toContain('Séjour');
    expect(harness.routeNativeElement?.textContent).toContain('Repas');
    expect(harness.routeNativeElement?.textContent).toContain('Camille');
  });

  it('résout la route de création de groupe sans identifiant', async () => {
    const harness = await RouterTestingHarness.create();
    const pageCreation = await harness.navigateByUrl('/groupes/nouveau', GroupeFormulairePage);

    expect(pageCreation.groupeId()).toBeNull();
  });

  it('charge le groupe associé à la route de modification', async () => {
    const harness = await RouterTestingHarness.create();
    const pageModification = await harness.navigateByUrl('/groupes/12/modifier', GroupeFormulairePage);
    TestBed.inject(HttpTestingController).expectOne('/api/groupes/12').flush({
      id: 12,
      nom: 'Séjour',
      description: null,
      devise: 'EUR',
      dateCreation: '2026-01-15T10:30:00'
    });

    expect(pageModification.groupeId()).toBe(12);
  });

  it('charge le groupe et les membres de la route de création de dépense', async () => {
    const harness = await RouterTestingHarness.create();
    const page = await harness.navigateByUrl(
      '/groupes/7/depenses/nouvelle',
      DepenseFormulairePage
    );
    const http = TestBed.inject(HttpTestingController);

    http.expectOne('/api/groupes/7').flush({
      id: 7,
      nom: 'Amis',
      description: null,
      devise: 'EUR',
      dateCreation: '2026-01-15T10:30:00'
    });
    http.expectOne((requete) => requete.url === '/api/membres' && requete.params.get('groupeId') === '7').flush([]);

    expect(page.groupeId()).toBe(7);
  });

  it('charge la dépense et son groupe sur la route de modification', async () => {
    const harness = await RouterTestingHarness.create();
    const pageModification = await harness.navigateByUrl('/depenses/81/modifier', DepenseFormulairePage);
    const http = TestBed.inject(HttpTestingController);

    http.expectOne('/api/depenses/81').flush({
      id: 81,
      titre: 'Repas',
      montant: 24.5,
      date: '2026-01-15',
      payeurId: 2,
      payeurNom: 'Lina',
      groupeId: 7,
      participantsIds: [2]
    });
    http.expectOne('/api/groupes/7').flush({
      id: 7,
      nom: 'Amis',
      description: null,
      devise: 'EUR',
      dateCreation: '2026-01-15T10:30:00'
    });
    http.expectOne((requete) => requete.url === '/api/membres' && requete.params.get('groupeId') === '7').flush([
      { id: 2, nom: 'Lina', email: 'lina@example.test', groupeId: 7 }
    ]);

    expect(pageModification.depense()?.id).toBe(81);
    expect(pageModification.groupeId()).toBe(7);
  });

  it('affiche le message API lorsque le chargement du groupe échoue', async () => {
    const harness = await RouterTestingHarness.create();
    await harness.navigateByUrl('/groupes/42', GroupeDetailPage);
    const http = TestBed.inject(HttpTestingController);

    http.expectOne((requete) => requete.url === '/api/membres').flush([]);
    http.expectOne((requete) => requete.url === '/api/depenses').flush([]);
    http.expectOne('/api/groupes/42/soldes').flush([]);
    http.expectOne('/api/groupes/42').flush(
      { message: 'Le groupe demandé est introuvable.' },
      { status: 404, statusText: 'Not Found' }
    );
    harness.detectChanges();

    expect(harness.routeNativeElement?.querySelector('[role="alert"]')?.textContent).toContain(
      'Le groupe demandé est introuvable.'
    );
  });

  it('redirige vers la connexion quand la session est absente', async () => {
    TestBed.inject(AuthentificationService).deconnecter();
    const harness = await RouterTestingHarness.create();
    const page = await harness.navigateByUrl('/groupes', AuthentificationPage);

    expect(page.inscription()).toBe(false);
    expect(TestBed.inject(Router).url).toContain('/connexion?retour=');
  });

  it('active la validation renforcée du mot de passe pendant une inscription', async () => {
    const harness = await RouterTestingHarness.create();
    const page = await harness.navigateByUrl('/inscription', AuthentificationPage);
    const motDePasse = page.formulaire.controls.motDePasse;

    motDePasse.setValue('court');

    expect(page.inscription()).toBe(true);
    expect(motDePasse.hasError('minlength')).toBe(true);
  });
});

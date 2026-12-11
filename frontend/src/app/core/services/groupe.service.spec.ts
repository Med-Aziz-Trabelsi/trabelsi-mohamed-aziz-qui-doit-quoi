import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach } from 'vitest';
import { GroupeService } from './groupe.service';

describe('GroupeService', () => {
  let service: GroupeService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [GroupeService, provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(GroupeService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('charge les groupes et synchronise le signal', () => {
    const groupes = [
      { id: 1, nom: 'Séjour', description: null, devise: 'EUR', dateCreation: '2026-01-15T10:30:00' },
      { id: 2, nom: 'Amis', description: null, devise: 'EUR', dateCreation: '2026-01-16T10:30:00' }
    ];

    service.lister().subscribe();
    const requete = http.expectOne('/api/groupes');

    expect(requete.request.method).toBe('GET');
    expect(service.chargement()).toBe(true);
    requete.flush(groupes);

    expect(service.groupes()).toEqual(groupes);
    expect(service.groupesTries().map((groupe) => groupe.nom)).toEqual(['Amis', 'Séjour']);
    expect(service.chargement()).toBe(false);
  });

  it('récupère les soldes du groupe demandé', () => {
    service.soldes(4).subscribe();
    const requete = http.expectOne('/api/groupes/4/soldes');

    expect(requete.request.method).toBe('GET');
    requete.flush([]);
  });

  it('effectue les opérations CRUD et synchronise la collection', () => {
    const groupe = {
      id: 1,
      nom: 'Séjour',
      description: null,
      devise: 'EUR',
      dateCreation: '2026-01-15T10:30:00',
      peutAdministrer: true
    };
    const requete = { nom: 'Amis', description: 'Sorties', devise: 'EUR' };
    service.groupes.set([groupe]);

    service.obtenir(1).subscribe();
    const consultation = http.expectOne('/api/groupes/1');
    expect(consultation.request.method).toBe('GET');
    consultation.flush(groupe);

    service.creer(requete).subscribe();
    const creation = http.expectOne('/api/groupes');
    expect(creation.request.method).toBe('POST');
    expect(creation.request.body).toEqual(requete);
    creation.flush({
      id: 2,
      nom: 'Amis',
      description: 'Sorties',
      devise: 'EUR',
      dateCreation: '2026-01-16T10:30:00'
    });
    expect(service.groupes().map((groupeCourant) => groupeCourant.id)).toEqual([1, 2]);

    service.modifier(2, { ...requete, nom: 'Amis proches' }).subscribe();
    const modification = http.expectOne('/api/groupes/2');
    expect(modification.request.method).toBe('PUT');
    modification.flush({
      id: 2,
      nom: 'Amis proches',
      description: 'Sorties',
      devise: 'EUR',
      dateCreation: '2026-01-16T10:30:00'
    });
    expect(service.groupes()[1].nom).toBe('Amis proches');

    service.supprimer(2).subscribe();
    const suppression = http.expectOne('/api/groupes/2');
    expect(suppression.request.method).toBe('DELETE');
    suppression.flush(null);
    expect(service.groupes().map((groupeCourant) => groupeCourant.id)).toEqual([1]);
  });

  it('conserve et expose une erreur HTTP sans la masquer', () => {
    let erreurRecue: unknown;
    service.obtenir(404).subscribe({ error: (erreur: unknown) => (erreurRecue = erreur) });

    expect(service.chargement()).toBe(true);
    http.expectOne('/api/groupes/404').flush(
      { message: 'Le groupe n’existe pas.' },
      { status: 404, statusText: 'Not Found' }
    );

    expect(erreurRecue).toBe(service.erreur());
    expect(service.chargement()).toBe(false);
  });
});

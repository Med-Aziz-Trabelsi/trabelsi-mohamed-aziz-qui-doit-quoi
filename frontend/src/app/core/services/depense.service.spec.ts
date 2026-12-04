import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach } from 'vitest';
import { DepenseService } from './depense.service';

describe('DepenseService', () => {
  let service: DepenseService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [DepenseService, provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(DepenseService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('filtre les dépenses par groupe et synchronise le signal', () => {
    const depenses = [
      {
        id: 8,
        titre: 'Repas partagé',
        montant: 24.5,
        date: '2026-01-15',
        payeurId: 2,
        payeurNom: 'Camille',
        groupeId: 4,
        participantsIds: [2, 3]
      },
      {
        id: 9,
        titre: 'Courses',
        montant: 15,
        date: '2026-01-16',
        payeurId: 3,
        payeurNom: 'Sami',
        groupeId: 4,
        participantsIds: [2, 3]
      }
    ];

    service.lister(4).subscribe();
    const requete = http.expectOne((requete) => requete.url === '/api/depenses');

    expect(requete.request.method).toBe('GET');
    expect(requete.request.params.get('groupeId')).toBe('4');
    expect(service.chargement()).toBe(true);
    requete.flush(depenses);

    expect(service.depenses()).toEqual(depenses);
    expect(service.depensesTriees().map((depense) => depense.id)).toEqual([9, 8]);
    expect(service.chargement()).toBe(false);
  });

  it('crée, consulte, modifie et supprime une dépense', () => {
    const requete = {
      titre: 'Repas',
      montant: 24.5,
      date: '2026-01-15',
      payeurId: 2,
      groupeId: 4,
      participantsIds: [2, 3]
    };
    const depense = { id: 8, payeurNom: 'Lina', ...requete };

    service.creer(requete).subscribe();
    const creation = http.expectOne('/api/depenses');
    expect(creation.request.method).toBe('POST');
    expect(creation.request.body).toEqual(requete);
    creation.flush(depense);
    expect(service.depenses()).toEqual([depense]);

    service.obtenir(8).subscribe();
    const consultation = http.expectOne('/api/depenses/8');
    expect(consultation.request.method).toBe('GET');
    consultation.flush(depense);

    service.modifier(8, { ...requete, titre: 'Dîner' }).subscribe();
    const modification = http.expectOne('/api/depenses/8');
    expect(modification.request.method).toBe('PUT');
    modification.flush({ ...depense, titre: 'Dîner' });
    expect(service.depenses()[0].titre).toBe('Dîner');

    service.supprimer(8).subscribe();
    const suppression = http.expectOne('/api/depenses/8');
    expect(suppression.request.method).toBe('DELETE');
    suppression.flush(null);
    expect(service.depenses()).toEqual([]);
  });
});

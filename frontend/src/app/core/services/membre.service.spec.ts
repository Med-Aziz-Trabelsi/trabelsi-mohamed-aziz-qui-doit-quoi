import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach } from 'vitest';
import { MembreService } from './membre.service';

describe('MembreService', () => {
  let service: MembreService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [MembreService, provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(MembreService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('filtre les membres par groupe et synchronise le signal', () => {
    const membres = [
      { id: 2, nom: 'Camille', email: 'camille@example.test', groupeId: 4 },
      { id: 3, nom: 'Amine', email: 'amine@example.test', groupeId: 4 }
    ];

    service.lister(4).subscribe();
    const requete = http.expectOne((requete) => requete.url === '/api/membres');

    expect(requete.request.method).toBe('GET');
    expect(requete.request.params.get('groupeId')).toBe('4');
    expect(service.chargement()).toBe(true);
    requete.flush(membres);

    expect(service.membres()).toEqual(membres);
    expect(service.membresTries().map((membre) => membre.nom)).toEqual(['Amine', 'Camille']);
    expect(service.chargement()).toBe(false);
  });

  it('crée, consulte, modifie et supprime un membre', () => {
    const requete = { nom: 'Lina', email: 'lina@example.test', groupeId: 4 };
    const membre = { id: 2, ...requete };

    service.creer(requete).subscribe();
    const creation = http.expectOne('/api/membres');
    expect(creation.request.method).toBe('POST');
    expect(creation.request.body).toEqual(requete);
    creation.flush(membre);
    expect(service.membres()).toEqual([membre]);

    service.obtenir(2).subscribe();
    const consultation = http.expectOne('/api/membres/2');
    expect(consultation.request.method).toBe('GET');
    consultation.flush(membre);

    service.modifier(2, { ...requete, nom: 'Lina B.' }).subscribe();
    const modification = http.expectOne('/api/membres/2');
    expect(modification.request.method).toBe('PUT');
    modification.flush({ ...membre, nom: 'Lina B.' });
    expect(service.membres()[0].nom).toBe('Lina B.');

    service.supprimer(2).subscribe();
    const suppression = http.expectOne('/api/membres/2');
    expect(suppression.request.method).toBe('DELETE');
    suppression.flush(null);
    expect(service.membres()).toEqual([]);
  });

  it('propage un conflit lorsque le membre est lié à une dépense', () => {
    const membre = {
      id: 2,
      nom: 'Lina',
      email: 'lina@example.test',
      groupeId: 4,
      compteLie: false
    };
    service.membres.set([membre]);
    let erreurRecue: unknown;

    service.supprimer(2).subscribe({ error: (erreur: unknown) => (erreurRecue = erreur) });
    const suppression = http.expectOne('/api/membres/2');
    suppression.flush(
      { statut: 409, message: 'Le membre est associé à une dépense.' },
      { status: 409, statusText: 'Conflict' }
    );

    expect(erreurRecue).toBe(service.erreur());
    expect(service.chargement()).toBe(false);
    expect(service.membres()).toEqual([membre]);
  });
});

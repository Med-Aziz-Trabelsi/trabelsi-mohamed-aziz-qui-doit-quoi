import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { describe, expect, it } from 'vitest';
import { CarteGroupe } from './carte-groupe';

describe('CarteGroupe', () => {
  it('masque les actions administratives au collaborateur', () => {
    TestBed.configureTestingModule({
      imports: [CarteGroupe],
      providers: [provideRouter([])],
    });
    const fixture = TestBed.createComponent(CarteGroupe);
    fixture.componentRef.setInput('groupe', {
      id: 1,
      nom: 'Séjour',
      description: null,
      devise: 'EUR',
      dateCreation: '2026-01-15T10:30:00',
      peutAdministrer: false,
    });

    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Séjour');
    expect(fixture.nativeElement.querySelector('.carte__actions')).toBeNull();
  });

  it('affiche les actions administratives au propriétaire', () => {
    TestBed.configureTestingModule({
      imports: [CarteGroupe],
      providers: [provideRouter([])],
    });
    const fixture = TestBed.createComponent(CarteGroupe);
    fixture.componentRef.setInput('groupe', {
      id: 1,
      nom: 'Séjour',
      description: null,
      devise: 'EUR',
      dateCreation: '2026-01-15T10:30:00',
      peutAdministrer: true,
    });

    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.carte__actions')).not.toBeNull();
  });
});

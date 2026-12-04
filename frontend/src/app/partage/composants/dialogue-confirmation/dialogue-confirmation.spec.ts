import { TestBed } from '@angular/core/testing';
import { describe, expect, it } from 'vitest';
import { DialogueConfirmation } from './dialogue-confirmation';

describe('DialogueConfirmation', () => {
  it('n’affiche le dialogue que lorsqu’il est ouvert et émet les deux choix', () => {
    TestBed.configureTestingModule({ imports: [DialogueConfirmation] });
    const fixture = TestBed.createComponent(DialogueConfirmation);
    fixture.componentRef.setInput('ouvert', true);
    fixture.componentRef.setInput('titre', 'Supprimer le groupe ?');
    fixture.detectChanges();

    const choix: string[] = [];
    fixture.componentInstance.confirmer.subscribe(() => choix.push('confirmer'));
    fixture.componentInstance.annuler.subscribe(() => choix.push('annuler'));
    const boutons = fixture.nativeElement.querySelectorAll('button') as NodeListOf<HTMLButtonElement>;

    expect(fixture.nativeElement.textContent).toContain('Supprimer le groupe ?');
    boutons[0].click();
    boutons[1].click();

    expect(choix).toEqual(['annuler', 'confirmer']);
  });
});

import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Application } from './app';

describe('Application', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Application],
      providers: [provideRouter([])],
    }).compileComponents();
  });

  it('cree le composant racine', () => {
    const fixture = TestBed.createComponent(Application);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('affiche le nom du projet', async () => {
    const fixture = TestBed.createComponent(Application);
    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('Qui Doit Quoi');
  });
});

import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Application } from './app';

describe('Application', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Application],
      providers: [provideHttpClient(), provideRouter([])],
    }).compileComponents();
  });

  it('cree le composant racine', () => {
    const fixture = TestBed.createComponent(Application);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('affiche la marque et le lien de connexion lorsque la session est absente', async () => {
    const fixture = TestBed.createComponent(Application);
    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.marque')?.textContent).toContain('Qui Doit Quoi');
    expect(compiled.querySelector('nav a')?.getAttribute('href')).toBe('/connexion');
  });
});

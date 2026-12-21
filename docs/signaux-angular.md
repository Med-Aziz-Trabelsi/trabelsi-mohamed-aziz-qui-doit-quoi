# Signaux Angular dans un composant

## Exemple à présenter

La page des groupes expose un état de chargement et un état d'erreur comme signaux :

```typescript
readonly chargement = signal(true);
readonly erreur = signal<string | null>(null);
```

Après la réponse HTTP, elle met à jour l'état :

```typescript
next: () => this.chargement.set(false),
error: (erreur: unknown) => {
  this.erreur.set(messageErreurApi(erreur, 'Le chargement des groupes a échoué.'));
  this.chargement.set(false);
},
```

Le gabarit lit les signaux avec des appels `chargement()` et `erreur()` pour afficher l'indicateur de chargement ou le message d'erreur. Quand `.set()` change leur valeur, Angular actualise les parties du gabarit qui les utilisent.

### Fichiers à ouvrir pendant la soutenance

- Composant : [`groupes-page.ts`](../frontend/src/app/pages/groupes/groupes-page.ts)
- Gabarit : [`groupes-page.html`](../frontend/src/app/pages/groupes/groupes-page.html)
- Service de données, avec une collection en `signal` et une liste dérivée en `computed` : [`groupe.service.ts`](../frontend/src/app/core/services/groupe.service.ts)

Pour une explication courte, montrer d'abord `chargement`, puis `chargement.set(false)`, et enfin `@if (chargement())` dans le gabarit.

## Signaux, HTTP et Zone.js

Ces notions ont des rôles différents :

- `signal` est une primitive Angular pour stocker un état réactif et notifier Angular lorsqu'une valeur lue par un gabarit change.
- `HttpClient` et RxJS gèrent les requêtes réseau asynchrones; le signal conserve l'état affiché par le composant.
- Angular 21 utilise la détection zoneless par défaut. Dans cette application, `app.config.ts` ne configure pas `provideZoneChangeDetection` et `angular.json` ne charge pas `zone.js`.

La formulation précise à employer est donc : « Le composant utilise les signaux pour son état réactif et l'application Angular 21 fonctionne en mode zoneless par défaut. Les signaux ne sont pas un remplacement de Zone.js : ce sont deux mécanismes distincts. »

Référence : [Guide Angular sur le mode zoneless](https://angular.dev/guide/zoneless).

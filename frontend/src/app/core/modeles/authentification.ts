export type RoleUtilisateur = 'ADMIN' | 'UTILISATEUR';

export interface Utilisateur {
  email: string;
  role: RoleUtilisateur;
}

export interface ReponseAuthentification {
  jeton: string;
  type: 'Bearer';
  expireDans: number;
  utilisateur: Utilisateur;
}

export interface RequeteAuthentification {
  email: string;
  motDePasse: string;
}

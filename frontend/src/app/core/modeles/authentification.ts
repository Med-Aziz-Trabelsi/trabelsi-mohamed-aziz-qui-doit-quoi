export type RoleUtilisateur = 'ADMIN' | 'UTILISATEUR';

export interface Utilisateur {
  email: string;
  nomUtilisateur: string | null;
  role: RoleUtilisateur;
}

export interface ReponseAuthentification {
  jeton: string;
  type: 'Bearer';
  expireDans: number;
  utilisateur: Utilisateur;
}

export interface RequeteConnexion {
  email: string;
  motDePasse: string;
}

export interface RequeteInscription extends RequeteConnexion {
  nomUtilisateur: string;
}

export interface RequeteNomUtilisateur {
  nomUtilisateur: string;
}

export interface RequeteChangementMotDePasse {
  motDePasseActuel: string;
  nouveauMotDePasse: string;
}

export interface MessageReponse {
  message: string;
}

export interface RequeteCourriel {
  email: string;
}

export interface RequeteVerificationCourriel {
  jeton: string;
}

export interface RequeteReinitialisationMotDePasse {
  jeton: string;
  nouveauMotDePasse: string;
}

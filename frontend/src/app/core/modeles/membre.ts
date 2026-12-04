export interface MembreReponse {
  id: number;
  nom: string;
  email: string;
  groupeId: number;
}

export interface MembreRequete {
  nom: string;
  email: string;
  groupeId: number;
}

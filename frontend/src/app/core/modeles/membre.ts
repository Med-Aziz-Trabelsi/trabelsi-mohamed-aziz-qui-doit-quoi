export interface MembreReponse {
  id: number;
  nom: string;
  email: string;
  groupeId: number;
  compteLie: boolean;
}

export interface MembreRequete {
  nom: string;
  email: string;
  groupeId: number;
}

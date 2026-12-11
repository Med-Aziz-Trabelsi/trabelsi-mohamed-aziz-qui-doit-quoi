export interface GroupeReponse {
  id: number;
  nom: string;
  description: string | null;
  devise: string;
  dateCreation: string;
  peutAdministrer: boolean;
}

export interface GroupeRequete {
  nom: string;
  description?: string;
  devise?: string;
}

package com.trabelsi.quidoitquoi.depot;

import com.trabelsi.quidoitquoi.modele.Groupe;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GroupeDepot extends JpaRepository<Groupe, Long> {

    List<Groupe> findAllByProprietaire_EmailIgnoreCaseOrderByIdAsc(String email);

    @Query("""
            select distinct groupe
            from Groupe groupe
            left join groupe.membres membre
            where groupe.proprietaire.id = :utilisateurId
                or membre.utilisateur.id = :utilisateurId
            order by groupe.id
            """)
    List<Groupe> findAllAccessiblesParUtilisateur(@Param("utilisateurId") Long utilisateurId);

    List<Groupe> findAllByProprietaireIsNull(Sort sort);
}

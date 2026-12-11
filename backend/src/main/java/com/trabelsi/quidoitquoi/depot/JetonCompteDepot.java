package com.trabelsi.quidoitquoi.depot;

import com.trabelsi.quidoitquoi.modele.JetonCompte;
import com.trabelsi.quidoitquoi.modele.TypeJetonCompte;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JetonCompteDepot extends JpaRepository<JetonCompte, Long> {

    Optional<JetonCompte> findByEmpreinteAndType(String empreinte, TypeJetonCompte type);

    void deleteAllByUtilisateur_IdAndType(Long utilisateurId, TypeJetonCompte type);

    void deleteAllByUtilisateur_Id(Long utilisateurId);

    void deleteAllByExpireLeBefore(Instant instant);

    boolean existsByUtilisateur_IdAndTypeAndCreeLeAfter(
            Long utilisateurId, TypeJetonCompte type, Instant creeApres);
}

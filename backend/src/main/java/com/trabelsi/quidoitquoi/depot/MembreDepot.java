package com.trabelsi.quidoitquoi.depot;

import com.trabelsi.quidoitquoi.modele.Membre;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembreDepot extends JpaRepository<Membre, Long> {

    List<Membre> findByGroupe_IdOrderByIdAsc(Long groupeId);
}

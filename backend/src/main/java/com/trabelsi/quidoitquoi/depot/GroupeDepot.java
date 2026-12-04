package com.trabelsi.quidoitquoi.depot;

import com.trabelsi.quidoitquoi.modele.Groupe;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Sort;

public interface GroupeDepot extends JpaRepository<Groupe, Long> {

    List<Groupe> findAllByProprietaire_EmailIgnoreCaseOrderByIdAsc(String email);

    List<Groupe> findAllByProprietaireIsNull(Sort sort);
}

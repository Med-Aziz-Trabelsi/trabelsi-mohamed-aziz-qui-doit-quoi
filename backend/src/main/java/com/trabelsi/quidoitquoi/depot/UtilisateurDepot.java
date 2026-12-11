package com.trabelsi.quidoitquoi.depot;

import com.trabelsi.quidoitquoi.modele.Utilisateur;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UtilisateurDepot extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByNomUtilisateurIgnoreCase(String nomUtilisateur);

    Optional<Utilisateur> findByNomUtilisateurIgnoreCase(String nomUtilisateur);
}

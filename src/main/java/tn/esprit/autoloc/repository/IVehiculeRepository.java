package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    List<Vehicule> findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(BigDecimal tarif);
    @Query("SELECT v FROM Vehicule v WHERE v.immatriculation = :immat")
    Optional<Vehicule> findByImmatriculationJpql(@Param("immat") String immat);

    @Query("SELECT v FROM Vehicule v WHERE v.agence.effectif >= :effectif")
    List<Vehicule> findByAgenceEffectifMin(@Param("effectif") int effectif);

    @Query("SELECT DISTINCT v.marque FROM Vehicule v")
    List<String> findAllMarques();

    @Query("SELECT v FROM Vehicule v WHERE v.tarifJournalier > " +
            "(SELECT AVG(v2.tarifJournalier) FROM Vehicule v2) " +
            "ORDER BY v.tarifJournalier DESC")
    List<Vehicule> findAboveAverageTarif();
}

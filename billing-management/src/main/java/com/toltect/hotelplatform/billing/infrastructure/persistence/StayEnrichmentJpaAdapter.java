package com.toltect.hotelplatform.billing.infrastructure.persistence;

import com.toltect.hotelplatform.billing.domain.port.out.LoadStayEnrichmentPort;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Résout les données d'enrichissement d'une facture en une seule requête JPQL
 * traversant le graphe Sejour → Reservation → Client / Chambre → TypeChambre.
 *
 * Toutes ces entités vivent dans le même EntityManager (JAR unique) : pas de
 * couplage entre les couches domaine des modules, uniquement en infrastructure.
 */
@Repository
@RequiredArgsConstructor
public class StayEnrichmentJpaAdapter implements LoadStayEnrichmentPort {

    private static final String JPQL = """
            SELECT s.id,
                   s.reservation.id,
                   s.reservation.client.id,
                   s.reservation.client.prenom,
                   s.reservation.client.nom,
                   s.reservation.client.email,
                   s.reservation.chambre.numeroChambre,
                   s.reservation.chambre.typeChambre.libelleType,
                   s.reservation.dateArriveePrevue,
                   s.reservation.dateDepartPrevue
            FROM SejourJpaEntity s
            WHERE s.id IN :stayIds
            """;

    private final EntityManager em;

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, StayEnrichment> loadByStayIds(List<UUID> stayIds) {
        if (stayIds == null || stayIds.isEmpty()) {
            return Map.of();
        }
        TypedQuery<Object[]> q = em.createQuery(JPQL, Object[].class);
        q.setParameter("stayIds", stayIds);
        List<Object[]> rows = q.getResultList();

        return rows.stream().collect(Collectors.toMap(
                row -> (UUID) row[0],
                row -> new StayEnrichment(
                        (UUID)      row[1],
                        (UUID)      row[2],
                        buildFullName((String) row[3], (String) row[4]),
                        (String)    row[5],
                        (String)    row[6],
                        (String)    row[7],
                        (LocalDate) row[8],
                        (LocalDate) row[9]
                )
        ));
    }

    private static String buildFullName(String prenom, String nom) {
        if (prenom == null && nom == null) return null;
        if (prenom == null) return nom;
        if (nom    == null) return prenom;
        return prenom + " " + nom;
    }
}

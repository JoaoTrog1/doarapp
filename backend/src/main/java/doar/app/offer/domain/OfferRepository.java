package doar.app.offer.domain;

import doar.app.offer.service.OfferWithDistanceProjection;
import org.locationtech.jts.geom.Point;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface OfferRepository extends JpaRepository<Offer, UUID> {


//    @Query(
//            value = """
//            SELECT
//                c.id AS id,
//                c.name AS name,
//                c.description AS description,
//                c.offer_category AS offerCategory,
//                c.offer_status AS offerStatus,
//                ST_Distance(c.location, :point) AS distance
//            FROM
//                tb_offer c
//            WHERE
//                ST_DWithin(c.location, :point, :radiusMeters, false)
//                AND c.offer_status = :status
//                AND (:category IS NULL OR c.offer_category = :category)
//                AND (:name IS NULL OR c.name ILIKE '%' || :name || '%')
//            """,
//            countQuery = """
//            SELECT
//                count(*)
//            FROM
//                tb_offer c
//            WHERE
//                ST_DWithin(c.location, :point, :radiusMeters, false)
//                AND c.offer_status = :status
//                AND (:category IS NULL OR c.offer_category = :category)
//                AND (:name IS NULL OR c.name ILIKE '%' || :name || '%')
//            """,
//            nativeQuery = true
//    )
//    Page<OfferWithDistanceProjection> findNearbyWithFiltersAndPagination(
//            @Param("point") Point point,
//            @Param("radiusMeters") double radiusMeters,
//            @Param("category") String category,
//            @Param("name") String name,
//            @Param("status") String status,
//            Pageable pageable
//    );

    @Query(
            value = """
            SELECT
                c.id AS id,
                c.name AS name,
                c.description AS description,
                c.offer_category AS offerCategory,
                c.offer_status AS offerStatus,
                ST_Distance(c.location, :point) AS distance
            FROM
                tb_offer c
            WHERE
                ST_DWithin(c.location, :point, :radiusMeters, false)
                AND c.offer_status = :status
                AND (:category IS NULL OR c.offer_category = :category)
                AND (:name IS NULL OR c.name ILIKE '%' || :name || '%')
                AND (:searcherUserId IS NULL OR c.owner_id != :searcherUserId) 
                AND (:searcherUserId IS NULL OR NOT EXISTS (
                    SELECT 1 FROM tb_offer_request r
                    WHERE r.requester_id = :searcherUserId AND r.offer_id = c.id 
                ))
            """,
            countQuery = """
            SELECT
                count(*)
            FROM
                tb_offer c
            WHERE
                ST_DWithin(c.location, :point, :radiusMeters, false)
                AND c.offer_status = :status
                AND (:category IS NULL OR c.offer_category = :category)
                AND (:name IS NULL OR c.name ILIKE '%' || :name || '%')
                AND (:searcherUserId IS NULL OR c.owner_id != :searcherUserId)
                AND (:searcherUserId IS NULL OR NOT EXISTS (
                    SELECT 1 FROM tb_offer_request r
                    WHERE r.requester_id = :searcherUserId AND r.offer_id = c.id 
                ))
            """,
            nativeQuery = true
    )
    Page<OfferWithDistanceProjection> findNearbyWithFiltersAndPagination(
            @Param("point") Point point,
            @Param("radiusMeters") double radiusMeters,
            @Param("category") String category,
            @Param("name") String name,
            @Param("status") String status,
            @Param("searcherUserId") UUID searcherUserId, // Este parâmetro pode ser null
            Pageable pageable
    );

    @Query("SELECT o FROM Offer o WHERE o.owner.id = :ownerId AND " +
            "(:q IS NULL OR :q = '' OR lower(o.name) LIKE lower(concat('%', :q, '%')) OR " +
            "lower(o.description) LIKE lower(concat('%', :q, '%')))")
    Page<Offer> findByOwnerIdWithOptionalSearch(
            @Param("ownerId") UUID ownerId,
            @Param("q") String q,
            Pageable pageable
    );

    Optional<Offer> findByIdAndOwnerId(UUID offerId, UUID ownerId);

    @Modifying
    @Query("UPDATE Offer o SET o.owner.id = :newOwnerId WHERE o.owner.id = :oldOwnerId")
    void transferOwner(@Param("oldOwnerId") UUID oldOwnerId, @Param("newOwnerId") UUID newOwnerId);
}

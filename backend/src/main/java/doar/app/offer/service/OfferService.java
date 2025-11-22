package doar.app.offer.service;

import doar.app.image.api.dto.SummaryImageDTO;
import doar.app.image.domain.Image;
import doar.app.image.domain.ImageRepository;
import doar.app.image.service.ImageMapper;
import doar.app.offer.api.OfferMapper;
import doar.app.offer.api.dto.BasicOfferDTO;
import doar.app.offer.api.dto.UpdateOfferDTO;
import doar.app.offer.domain.*;
import doar.app.offer.api.dto.CreateOfferDTO;
import doar.app.offer.api.dto.OfferDTO;
import doar.app.shared.exception.ImagesExceededException;
import doar.app.shared.exception.ResourceNotFoundException;
import doar.app.shared.storage.ImageStorageService;
import doar.app.user.api.dto.UserDTO;
import doar.app.user.domain.User;
import doar.app.user.domain.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OfferService {

    private final OfferRepository offerRepository;
    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
    private final UserRepository userRepository;
    private final OfferMapper offerMapper;
    private final ImageStorageService imageStorageService;

    private final ImageRepository imageRepository;
    private final ImageMapper imageMapper;

    @Transactional
    public OfferDTO create(
            CreateOfferDTO dto,
            UUID ownerId,
            List<MultipartFile> images
    ) {
        if (images != null && images.size() > Offer.MAX_IMAGES) {
            throw new ImagesExceededException("Cannot add more than " + Offer.MAX_IMAGES + " images to a offer.");
        }
        User owner = userRepository.getReferenceById(ownerId);
        GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
        Point locationPoint = geometryFactory.createPoint(new Coordinate(dto.longitude(), dto.latitude()));
        Offer newOffer = Offer.create(
                dto.name(),
                dto.description(),
                locationPoint,
                dto.offerCategory(),
                owner
        );
        if (images != null && !images.isEmpty()) {
            List<String> savedFileNames = imageStorageService.save(images);
            savedFileNames.forEach(newOffer::addImage);
        }
        Offer savedOffer = offerRepository.save(newOffer);
        return offerMapper.toDto(savedOffer, List.of());
    }

    @Transactional
    public OfferDTO update(UUID id, UpdateOfferDTO dto, UUID ownerId, List<MultipartFile> newImages) {
        Offer offerToUpdate = offerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Offer not found."));

        if (!offerToUpdate.getOwner().getId().equals(ownerId)) {
            throw new AccessDeniedException("You are not allowed to update this offer.");
        }

        offerToUpdate.updateInfo(dto);

        if (dto.deletedImageIds() != null && !dto.deletedImageIds().isEmpty()) {
            List<Image> imagesToDelete = offerToUpdate.getImages().stream()
                    .filter(img -> dto.deletedImageIds().contains(img.getId()))
                    .toList();

            List<String> fileNamesToDelete = imagesToDelete.stream()
                    .map(Image::getFileName)
                    .toList();
            imageStorageService.delete(fileNamesToDelete);

            offerToUpdate.getImages().removeAll(imagesToDelete);
        }

        if (newImages != null && !newImages.isEmpty()) {
            int currentImagesCount = offerToUpdate.getImages().size();
            int newImagesCount = newImages.size();

            if (currentImagesCount + newImagesCount > Offer.MAX_IMAGES) {
                throw new ImagesExceededException(
                        "Cannot add more images. Limit is " + Offer.MAX_IMAGES +
                                ". Current: " + currentImagesCount + ", Trying to add: " + newImagesCount
                );
            }

            List<String> savedFileNames = imageStorageService.save(newImages);
            savedFileNames.forEach(offerToUpdate::addImage);
        }

        Offer updatedOffer = offerRepository.save(offerToUpdate);
        return offerMapper.toDto(updatedOffer, List.of());
    }

    @Transactional
    public void delete(UUID id, UUID ownerId) {
        Offer offerToDelete = offerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Offer not found."));

        if (!offerToDelete.getOwner().getId().equals(ownerId)) {
            throw new AccessDeniedException("You are not allowed to delete this offer.");
        }

        if (offerToDelete.getImages() != null && !offerToDelete.getImages().isEmpty()) {
            List<String> imageNames = offerToDelete.getImages()
                    .stream()
                    .map(Image::getFileName)
                    .toList();

            imageStorageService.delete(imageNames);
        }

        offerRepository.delete(offerToDelete);
    }

    @Transactional(readOnly = true)
    public OfferDTO findById(UUID id) {
        Offer offer = findOfferById(id);

        List<Image> images = imageRepository.findByOfferIdIn(List.of(id));

        List<SummaryImageDTO> imageDTOs = images.stream()
                .map(imageMapper::toSummaryDto)
                .collect(Collectors.toList());
        return offerMapper.toDto(offer, imageDTOs);
    }

    @Transactional(readOnly = true)
    public Page<OfferDTO> findAll(String q, Pageable pageable, UUID ownerId) {
        Page<Offer> offersPage = offerRepository.findByOwnerIdWithOptionalSearch(ownerId, q, pageable);
        if (!offersPage.hasContent()) {
            return offersPage.map(offer -> offerMapper.toDto(offer, List.of()));
        }
        List<UUID> offerIds = offersPage.getContent().stream()
                .map(Offer::getId)
                .collect(Collectors.toList());
        List<Image> images = imageRepository.findByOfferIdIn(offerIds);

        Map<UUID, List<SummaryImageDTO>> imagesByOfferId = images.stream()
                .collect(Collectors.groupingBy(
                        image -> image.getOffer().getId(),
                        Collectors.mapping(imageMapper::toSummaryDto, Collectors.toList())
                ));

        return offersPage.map(offer -> {
            List<SummaryImageDTO> offerImages = imagesByOfferId.getOrDefault(offer.getId(), List.of());
            return offerMapper.toDto(offer, offerImages);
        });
    }

    @Transactional(readOnly = true)
    public Page<BasicOfferDTO> findNearby(
            Double userLat, Double userLon, Double radiusKm,
            OfferCategory category, String name, Pageable pageable,
            UUID searcherUserId
    ) {
        Point userPoint = geometryFactory.createPoint(new Coordinate(userLon, userLat));
        double radiusMeters = radiusKm * 1000;
        String categoryName = (category != null) ? category.name() : null;
        Page<OfferWithDistanceProjection> offersPage = offerRepository.findNearbyWithFiltersAndPagination(
                userPoint, radiusMeters, categoryName, name, OfferStatus.ACTIVE.name(),
                searcherUserId,
                pageable
        );
        if (!offersPage.hasContent()) {
            return offersPage.map(offer -> offerMapper.toSBasicDto(offer, List.of()));
        }
        List<UUID> offerIds = offersPage.getContent().stream()
                .map(OfferWithDistanceProjection::getId)
                .collect(Collectors.toList());

        List<Image> images = imageRepository.findByOfferIdIn(offerIds);

        Map<UUID, List<SummaryImageDTO>> imagesByOfferId = images.stream()
                .collect(Collectors.groupingBy(
                        image -> image.getOffer().getId(),
                        Collectors.mapping(imageMapper::toSummaryDto, Collectors.toList())
                ));

        return offersPage.map(offerProjection -> {
            List<SummaryImageDTO> offerImages = imagesByOfferId.getOrDefault(offerProjection.getId(), List.of());
            return offerMapper.toSBasicDto(offerProjection, offerImages);
        });
    }

    private Offer findOfferById(UUID id) {
        return offerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Offer not found with id: " + id));
    }

    private Map<UUID, List<SummaryImageDTO>> findImagesByOffer(Page<OfferWithDistanceProjection> offersPage) {
        List<UUID> offerIds = offersPage.getContent().stream()
                .map(OfferWithDistanceProjection::getId)
                .collect(Collectors.toList());

        List<Image> images = imageRepository.findByOfferIdIn(offerIds);

        return images.stream()
                .collect(Collectors.groupingBy(
                        image -> image.getOffer().getId(),
                        Collectors.mapping(imageMapper::toSummaryDto, Collectors.toList())
                ));
    }

}

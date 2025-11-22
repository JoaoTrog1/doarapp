package doar.app.shared.storage;

import doar.app.shared.exception.InvalidFileTypeException;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class LocalImageStorageService implements ImageStorageService {

    private final Path rootLocation;
    private final ImageStorageProperties imageProperties;
    private final Tika tika = new Tika();

    private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList(
            "image/jpeg",
            "image/png",
            "image/gif",
            "image/webp"
    );

    public LocalImageStorageService(ImageStorageProperties imageProperties) {
        this.imageProperties = imageProperties;
        this.rootLocation = Paths.get(imageProperties.getUploadDir());
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage location: " + rootLocation.toString(), e);
        }
    }

    @Override
    public List<String> save(List<MultipartFile> imageFiles) {
        List<String> generatedFileNames = new ArrayList<>();
        for (MultipartFile file : imageFiles) {
            if (file.isEmpty() || file.getOriginalFilename() == null) {
                continue;
            }

            try {
                String mimeType = tika.detect(file.getInputStream());
                if (!ALLOWED_MIME_TYPES.contains(mimeType)) {
                    throw new InvalidFileTypeException("Invalid file type detected: " + mimeType + " for file " + file.getOriginalFilename());
                }

                String extension = "." + imageProperties.getFormat();
                String uniqueFileName = UUID.randomUUID().toString() + extension;
                Path destinationFile = this.rootLocation.resolve(uniqueFileName);

                Thumbnails.of(file.getInputStream())
                        .size(imageProperties.getMaxWidth(), imageProperties.getMaxHeight())
                        .outputFormat(imageProperties.getFormat())
                        .outputQuality(imageProperties.getQuality())
                        .toFile(destinationFile.toFile());

                generatedFileNames.add(uniqueFileName);

            } catch (IOException e) {
                throw new RuntimeException("Failed to store and process file: " + file.getOriginalFilename(), e);
            }
        }
        return generatedFileNames;
    }

    @Override
    public void delete(List<String> imageNames) {
        for (String name : imageNames) {
            try {
                Path filePath = rootLocation.resolve(name);
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                throw new RuntimeException("Failed to delete file: " + name, e);
            }
        }
    }
}

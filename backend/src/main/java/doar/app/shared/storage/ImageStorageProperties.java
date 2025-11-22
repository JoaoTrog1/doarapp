package doar.app.shared.storage;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "storage.image") @Getter @Setter
public class ImageStorageProperties {

    private String format;
    private float quality;
    private int maxWidth;
    private int maxHeight;
    private String uploadDir = "upload-dir";

}

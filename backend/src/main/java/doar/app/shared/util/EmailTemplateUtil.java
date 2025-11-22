package doar.app.shared.util;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Component
public class EmailTemplateUtil {

    public String loadTemplate(String path, Map<String, String> placeholders) {
        try (InputStream in = new ClassPathResource(path).getInputStream()) {
            String content = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            for (var entry : placeholders.entrySet()) {
                content = content.replace("${" + entry.getKey() + "}", entry.getValue());
            }
            return content;
        } catch (Exception e) {
            throw new RuntimeException("Ocorreu um erro ao gerar template de e-mail.");
        }
    }

}

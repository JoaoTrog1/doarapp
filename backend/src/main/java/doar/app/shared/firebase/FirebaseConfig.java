package doar.app.shared.firebase;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;

@Slf4j
@Configuration
public class FirebaseConfig {

    private static final String SERVICE_ACCOUNT_KEY = "serviceAccountKey.json";

    @PostConstruct
    public void initialize() {
        try {
            FirebaseApp.getInstance("doar.app");
        } catch (IllegalStateException e) {
            try (InputStream serviceAccount = new ClassPathResource(SERVICE_ACCOUNT_KEY).getInputStream()) {

                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .build();

                FirebaseApp.initializeApp(options, "doar.app");
                log.info("Firebase App 'doar.app' inicializado com sucesso.");

            } catch (IOException ex) {
                log.error("Falha ao inicializar o Firebase Admin SDK: {}", ex.getMessage());
                throw new RuntimeException("Falha ao ler o arquivo serviceAccountKey.json", ex);
            }
        }
    }


    @Bean
    public FirebaseMessaging firebaseMessaging() {
        return FirebaseMessaging.getInstance(FirebaseApp.getInstance("doar.app"));
    }
}
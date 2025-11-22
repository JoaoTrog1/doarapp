package doar.app.shared.storage;

import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface ImageStorageService {

    /**
     * Salva uma lista de arquivos de imagem e retorna seus nomes únicos gerados.
     * @param imageFiles A lista de arquivos a serem salvos.
     * @return Uma lista com os nomes únicos dos arquivos salvos.
     */
    List<String> save(List<MultipartFile> imageFiles);

    /**
     * Deleta uma lista de imagem.
     * @param imageNames A lista de arquivos a serem salvos.
     */
    void delete(List<String> imageNames);

}
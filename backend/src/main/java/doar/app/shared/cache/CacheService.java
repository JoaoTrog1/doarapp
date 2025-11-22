package doar.app.shared.cache;

import java.util.Set;
import java.util.concurrent.TimeUnit;

public interface CacheService {

    /**
     * Salva um par de chave e valor no cache sem tempo de expiração definido.
     *
     * @param key   A chave única para identificar o valor armazenado.
     * @param value O valor a ser armazenado.
     */
    void save(String key, String value);

    /**
     * Salva um par de chave e valor no cache com um tempo de expiração (TTL - Time To Live) customizado.
     *
     * @param key     A chave única para identificar o valor armazenado.
     * @param value   O valor a ser armazenado.
     * @param timeout A duração do tempo até a expiração.
     * @param unit    A unidade de tempo para o timeout (ex: TimeUnit.SECONDS, TimeUnit.MINUTES).
     */
    void save(String key, String value, long timeout, TimeUnit unit);

    /**
     * Busca e retorna o valor associado a uma chave específica no cache.
     *
     * @param key A chave do valor a ser recuperado.
     * @return O valor associado à chave, ou null se a chave não for encontrada.
     */
    String find(String key);

    /**
     * Remove um par de chave-valor do cache.
     *
     * @param key A chave a ser deletada.
     */
    void delete(String key);

    /**
     * Verifica se uma determinada chave existe no cache.
     *
     * @param key A chave a ser verificada.
     * @return true se a chave existir no cache, false caso contrário.
     */
    boolean hasKey(String key);

    /**
     * Incrementa atomicamente o valor numérico de uma chave em 1.
     * Se a chave não existir, ela é criada com o valor 1.
     *
     * @param key A chave cujo valor será incrementado.
     * @return O valor da chave após a operação de incremento.
     */
    Long increment(String key);

    /**
     * Define um novo tempo de expiração para uma chave que já existe no cache.
     *
     * @param key     A chave existente para a qual o tempo de expiração será definido.
     * @param timeout A duração do tempo até a expiração.
     * @param unit    A unidade de tempo para o timeout.
     */
    void expire(String key, long timeout, TimeUnit unit);


    /**
     * Adiciona um ou mais valores a um Set (conjunto) no cache.
     *
     * @param key    A chave do Set.
     * @param values Os valores a serem adicionados.
     */
    void addToSet(String key, String... values);

    /**
     * Remove um ou mais valores de um Set (conjunto) no cache.
     *
     * @param key    A chave do Set.
     * @param values Os valores a serem removidos.
     */
    void removeFromSet(String key, String... values);

    /**
     * Retorna o número de elementos em um Set (conjunto).
     *
     * @param key A chave do Set.
     * @return O número de elementos (cardinalidade) do Set.
     */
    Long getSetSize(String key);

    /**
     * Retorna todos os membros de um Set (conjunto).
     *
     * @param key A chave do Set.
     * @return Um Set contendo todos os membros, ou um Set vazio se a chave não existir.
     */
    Set<String> getSetMembers(String key);

}

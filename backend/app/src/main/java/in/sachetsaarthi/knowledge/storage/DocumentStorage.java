package in.sachetsaarthi.knowledge.storage;

/**
 * Abstraction over document binary storage.
 *
 * <p>Implementations store and retrieve raw document bytes by a generated storage
 * identifier. The abstraction allows replacing local filesystem storage with object
 * storage later without changing callers.</p>
 */
public interface DocumentStorage {

    /**
     * Stores the given bytes and returns a storage identifier.
     *
     * @param bytes  raw file bytes
     * @param hint   optional filename hint (sanitized by the implementation)
     * @return storage identifier
     */
    String store(byte[] bytes, String hint);

    /**
     * Retrieves the bytes for a previously stored document.
     *
     * @param storageIdentifier the identifier returned by {@link #store}
     * @return the stored bytes
     */
    byte[] retrieve(String storageIdentifier);

    /**
     * Deletes a stored document.
     *
     * @param storageIdentifier the identifier returned by {@link #store}
     */
    void delete(String storageIdentifier);
}

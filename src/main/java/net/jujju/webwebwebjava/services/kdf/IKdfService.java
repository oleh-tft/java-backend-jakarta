package net.jujju.webwebwebjava.services.kdf;

/**
 *
 * @author Адмін
 */
public interface IKdfService {
    String dk(String password, String salt);
}

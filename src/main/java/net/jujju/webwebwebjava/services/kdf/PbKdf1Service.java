package net.jujju.webwebwebjava.services.kdf;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import net.jujju.webwebwebjava.services.hash.IHashService;

/**
 *
 * @author Адмін
 */
@Singleton
public class PbKdf1Service implements IKdfService{
    private final int iterationCount = 1000000;
    private final IHashService hashService;

    @Inject
    public PbKdf1Service(IHashService hashService) {
        this.hashService = hashService;
    }
    
    @Override
    public String dk(String password, String salt) {
        String t = password + salt;
        for (int i = 0; i < iterationCount; i++) {
            t = hashService.hexDigest(t);
        }
        return t;
    }
    
}

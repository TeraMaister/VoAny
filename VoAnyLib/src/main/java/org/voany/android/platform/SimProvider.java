package org.voany.android.platform;

import android.os.Bundle;
import java.util.List;

/**
 * Credential-source abstraction. Implementations must perform AKA inside the
 * credential provider and must never expose long-term SIM secrets.
 */
public interface SimProvider {
    String getId();
    String getDisplayName();
    boolean isAvailable();
    List<Bundle> getSubscriptions();
    Bundle getSim(int subscriptionId);
    byte[] authenticate(int subscriptionId, byte[] rand, byte[] autn);
    byte[] authenticateIms(int subscriptionId, byte[] rand, byte[] autn);
}

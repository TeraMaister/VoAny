package org.voany.android.platform;

import android.net.Network;

/**
 * Non-secret parameters for an ePDG session.
 *
 * Authentication challenges must be routed to SimProvider at runtime. Do not
 * add IMSI, Ki, OP/OPc, RAND/AUTN, RES, CK/IK or derived keys to this object.
 */
public final class EpdgSessionConfig {
    private final int subscriptionId;
    private final Network underlayNetwork;
    private final String apn;
    private final String epdgHost;

    public EpdgSessionConfig(int subscriptionId, Network underlayNetwork,
                             String apn, String epdgHost) {
        this.subscriptionId = subscriptionId;
        this.underlayNetwork = underlayNetwork;
        this.apn = apn;
        this.epdgHost = epdgHost;
    }

    public int getSubscriptionId() { return subscriptionId; }
    public Network getUnderlayNetwork() { return underlayNetwork; }
    public String getApn() { return apn; }
    public String getEpdgHost() { return epdgHost; }
}

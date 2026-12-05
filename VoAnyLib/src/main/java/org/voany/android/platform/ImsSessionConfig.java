package org.voany.android.platform;

/** Non-secret IMS configuration. Authentication material is provided on demand. */
public final class ImsSessionConfig {
    private final String imsDomain;
    private final String pcscfHost;
    private final int pcscfPort;
    private final boolean useTls;

    public ImsSessionConfig(String imsDomain, String pcscfHost, int pcscfPort,
                            boolean useTls) {
        this.imsDomain = imsDomain;
        this.pcscfHost = pcscfHost;
        this.pcscfPort = pcscfPort;
        this.useTls = useTls;
    }

    public String getImsDomain() { return imsDomain; }
    public String getPcscfHost() { return pcscfHost; }
    public int getPcscfPort() { return pcscfPort; }
    public boolean isUseTls() { return useTls; }
}

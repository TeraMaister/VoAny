package org.voany.android.platform;

/**
 * Boundary for an SWu/ePDG implementation.
 *
 * Implementations own IKEv2, EAP-AKA integration, IPsec/ESP and tunnel
 * lifecycle. SIM credentials and the selected underlay network are supplied
 * independently; implementations must not persist long-term SIM secrets.
 *
 * This is an integration contract only. It does not itself establish a tunnel.
 */
public interface EpdgEngine {
    String getId();
    String getDisplayName();
    boolean isAvailable();
    void connect(EpdgSessionConfig config, Callback callback);
    void disconnect();

    interface Callback {
        void onStage(SessionStage stage);
        void onFailure(SessionError error, String safeDiagnostic);
        void onConnected();
    }
}

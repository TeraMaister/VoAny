package org.voany.android.platform;

/**
 * Boundary for IMS registration, SIP messaging and call control.
 * Implementations must redact subscriber identities and authentication data
 * from diagnostics. Media and codec support are reported separately.
 *
 * This is an integration contract only; no SIP stack is bundled by this type.
 */
public interface ImsProvider {
    String getId();
    String getDisplayName();
    boolean isAvailable();
    void register(ImsSessionConfig config, Callback callback);
    void unregister();

    interface Callback {
        void onRegistered();
        void onRegistrationFailed(SessionError error, String safeDiagnostic);
        void onMessage(String contentType, byte[] payload);
    }
}

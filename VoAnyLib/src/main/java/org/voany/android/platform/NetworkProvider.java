package org.voany.android.platform;

/**
 * Describes the network path used for ePDG traffic independently of the SIM
 * credential source. Implementations must report actual capability rather
 * than assuming that a subscription can be bound on every OEM build.
 */
public interface NetworkProvider {
    String getId();
    String getDisplayName();
    boolean isAvailable();
    boolean canSelectUnderlyingNetwork();
}

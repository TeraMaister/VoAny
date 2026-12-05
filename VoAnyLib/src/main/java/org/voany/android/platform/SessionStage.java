package org.voany.android.platform;

/** Stable, UI-independent stages for diagnostics and session orchestration. */
public enum SessionStage {
    STOPPED,
    CHECKING_SIM,
    SIM_READY,
    WAITING_FOR_NETWORK,
    RESOLVING_EPDG,
    CONNECTING_EPDG,
    AUTHENTICATING_SIM,
    REGISTERING_IMS,
    READY,
    REAUTHENTICATING,
    RECOVERING,
    FAILED
}

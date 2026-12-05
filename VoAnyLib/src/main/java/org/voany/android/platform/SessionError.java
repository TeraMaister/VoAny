package org.voany.android.platform;

/** Stable error identifiers. Never put subscriber credentials or AKA payloads here. */
public enum SessionError {
    NONE,
    SIM_ABSENT,
    SIM_LOCKED,
    SIM_NOT_READY,
    SIM_NOT_REGISTERED,
    SIM_REGISTRATION_UNKNOWN,
    SIM_AUTH_FAILED,
    SHIZUKU_UNAVAILABLE,
    TELEPHONY_PERMISSION_DENIED,
    UNSUPPORTED_DEVICE,
    NETWORK_UNAVAILABLE,
    EPDG_DNS_FAILED,
    EPDG_TUNNEL_FAILED,
    IMS_REGISTRATION_FAILED,
    CARRIER_NOT_PROVISIONED,
    PROVIDER_UNAVAILABLE,
    INTERNAL_ERROR
}

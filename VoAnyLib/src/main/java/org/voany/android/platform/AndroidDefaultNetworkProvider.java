package org.voany.android.platform;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

/**
 * Reports Android's current default Internet network. This initial provider
 * does not claim that per-subscription network binding is available.
 */
public final class AndroidDefaultNetworkProvider implements NetworkProvider {
    private final ConnectivityManager connectivity;

    public AndroidDefaultNetworkProvider(Context context) {
        connectivity = context.getApplicationContext()
                .getSystemService(ConnectivityManager.class);
    }

    @Override public String getId() { return "android-default-network"; }
    @Override public String getDisplayName() { return "Android default Internet network"; }

    @Override public boolean isAvailable() {
        if (connectivity == null) return false;
        Network active = connectivity.getActiveNetwork();
        if (active == null) return false;
        NetworkCapabilities capabilities = connectivity.getNetworkCapabilities(active);
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    @Override public boolean canSelectUnderlyingNetwork() {
        return false;
    }
}

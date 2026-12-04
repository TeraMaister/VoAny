package org.voany.android.platform;

import android.os.Bundle;
import android.os.RemoteException;
import org.voany.android.ISimBridge;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Adapter for the existing Shizuku-backed Android telephony bridge. */
public final class ShizukuSimProvider implements SimProvider {
    private final ISimBridge bridge;

    public ShizukuSimProvider(ISimBridge bridge) {
        this.bridge = bridge;
    }

    @Override public String getId() { return "android-shizuku"; }
    @Override public String getDisplayName() { return "Android SIM (Shizuku)"; }
    @Override public boolean isAvailable() { return bridge != null; }

    @Override public List<Bundle> getSubscriptions() {
        if (bridge == null) return Collections.emptyList();
        try {
            List<Bundle> result = bridge.getSubscriptions();
            return result == null ? Collections.emptyList() : new ArrayList<>(result);
        } catch (RemoteException e) {
            throw new ProviderException(SessionError.SHIZUKU_UNAVAILABLE, e);
        }
    }

    @Override public Bundle getSim(int subscriptionId) {
        return call(() -> bridge.getSim(subscriptionId));
    }

    @Override public byte[] authenticate(int subscriptionId, byte[] rand, byte[] autn) {
        return call(() -> bridge.authenticate(subscriptionId, rand, autn));
    }

    @Override public byte[] authenticateIms(int subscriptionId, byte[] rand, byte[] autn) {
        return call(() -> bridge.authenticateIms(subscriptionId, rand, autn));
    }

    private <T> T call(RemoteCall<T> operation) {
        if (bridge == null) throw new ProviderException(SessionError.SHIZUKU_UNAVAILABLE, null);
        try {
            return operation.run();
        } catch (RemoteException e) {
            throw new ProviderException(SessionError.SHIZUKU_UNAVAILABLE, e);
        }
    }

    private interface RemoteCall<T> { T run() throws RemoteException; }

    public static final class ProviderException extends RuntimeException {
        private final SessionError error;
        ProviderException(SessionError error, Throwable cause) {
            super(error.name(), cause);
            this.error = error;
        }
        public SessionError getError() { return error; }
    }
}

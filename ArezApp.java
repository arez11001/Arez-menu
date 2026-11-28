package com.aresb.arez;

import android.app.Application;
import java.security.Security;
import org.conscrypt.Conscrypt;

public class ArezApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        try {
            // Conscrypt provides the TLS 1.3 stack that Wireless Debugging pairing needs.
            Security.insertProviderAt(Conscrypt.newProvider(), 1);
        } catch (Throwable ignored) { }
    }
}

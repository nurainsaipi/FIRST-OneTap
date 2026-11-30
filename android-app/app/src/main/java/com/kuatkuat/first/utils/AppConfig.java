package com.kuatkuat.first.utils;

public class AppConfig {
    /**
     * Switch between simulated realistic sample data (true) and real Cloud Firestore backend (false).
     * Set to true by default for demonstration and evaluation.
     */
    public static boolean USE_SAMPLE_DATA = false;

    /**
     * SOS cancellation countdown window in seconds.
     */
    public static int SOS_CANCEL_WINDOW_SECONDS = 5;

    /**
     * Placeholder phone number for Dispatcher communication (Dialer Intent).
     */
    public static String DISPATCH_PHONE = "112";
}

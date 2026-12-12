package com.example.clashoffline;

/**
 * Optional account/cloud integration seam. Intentionally disabled: this class
 * has no Google/Firebase SDK references, credentials, network calls, or
 * persistence side effects, so the game always builds and runs offline.
 * Enable only after configuring the owner's OAuth/Firebase project and server
 * validation; do not flip these flags as a substitute for implementation.
 */
final class CloudIntegration {
    static final boolean GOOGLE_SIGN_IN_ENABLED = false;
    static final boolean FIREBASE_SYNC_ENABLED = false;

    private CloudIntegration() { }

    static String statusText() {
        return "Google Sign-In and Firebase sync are disabled. Playing as a local guest.";
    }
}

package com.qshield;

/**
 * Non-JavaFX launcher entry point for QShield.
 *
 * <p>Delegating from a plain {@code main} class to {@link QShieldApp} allows IDEs
 * (IntelliJ IDEA, VS Code) to run the application directly from the classpath
 * without requiring manual {@code --module-path} VM arguments.</p>
 */
public final class Main {

    private Main() {
        // Entry point class; not meant to be instantiated.
    }

    /**
     * Starts the QShield desktop application.
     *
     * @param args command-line arguments forwarded to JavaFX
     */
    public static void main(String[] args) {
        QShieldApp.launchApp(args);
    }
}

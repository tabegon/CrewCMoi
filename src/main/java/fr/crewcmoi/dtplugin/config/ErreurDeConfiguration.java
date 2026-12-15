package fr.crewcmoi.dtplugin.config;

public final class ErreurDeConfiguration extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ErreurDeConfiguration(String message) {
        super(message);
    }

    public ErreurDeConfiguration(String message, Throwable cause) {
        super(message, cause);
    }
}

package fr.crewcmoi.dtplugin.persistence;

public final class ErreurDeStockage extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ErreurDeStockage(String message, Throwable cause) {
        super(message, cause);
    }
}

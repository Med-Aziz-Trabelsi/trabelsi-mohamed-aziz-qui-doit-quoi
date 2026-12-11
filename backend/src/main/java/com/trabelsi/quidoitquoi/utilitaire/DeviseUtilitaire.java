package com.trabelsi.quidoitquoi.utilitaire;

import java.util.Currency;

public final class DeviseUtilitaire {

    private static final int PRECISION_DEVISE_PERSONNALISEE = 2;

    private DeviseUtilitaire() {
    }

    public static int nombreDecimales(String codeDevise) {
        try {
            int precision = Currency.getInstance(codeDevise).getDefaultFractionDigits();
            return precision >= 0 ? precision : PRECISION_DEVISE_PERSONNALISEE;
        } catch (IllegalArgumentException exception) {
            return PRECISION_DEVISE_PERSONNALISEE;
        }
    }
}

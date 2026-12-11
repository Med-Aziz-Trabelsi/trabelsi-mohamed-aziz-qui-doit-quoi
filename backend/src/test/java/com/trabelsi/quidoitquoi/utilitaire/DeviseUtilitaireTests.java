package com.trabelsi.quidoitquoi.utilitaire;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DeviseUtilitaireTests {

    @Test
    void retourneLaPrecisionConnueOuDeuxDecimalesPourUnCodePersonnalise() {
        assertEquals(2, DeviseUtilitaire.nombreDecimales("USD"));
        assertEquals(3, DeviseUtilitaire.nombreDecimales("TND"));
        assertEquals(0, DeviseUtilitaire.nombreDecimales("JPY"));
        assertEquals(2, DeviseUtilitaire.nombreDecimales("XYZ"));
    }
}

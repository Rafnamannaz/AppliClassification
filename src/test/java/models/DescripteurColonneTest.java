package models;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DescripteurColonneTest {

    @ParameterizedTest
    @ValueSource(strings = {"numérique", "numerique", " Numérique "})
    void litLeTypeNumerique(String texte) {
        assertSame(DescripteurColonne.NUMERIQUE, DescripteurColonne.lire(texte));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ignoré", "ignore", "IGNORÉ"})
    void litLeTypeIgnore(String texte) {
        assertSame(DescripteurColonne.IGNORE, DescripteurColonne.lire(texte));
    }

    @Test
    void litLesValeursOrdinalesDansLOrdre() {
        DescripteurColonne d = DescripteurColonne.lire("ordinal( petit ; moyen ; grand )");

        assertEquals(DescripteurColonne.Type.ORDINAL, d.getType());
        assertEquals(List.of("petit", "moyen", "grand"), d.getValeursOrdinales());
        assertEquals(0, d.numeriser("petit"));
        assertEquals(2, d.numeriser(" grand "));
    }

    @ParameterizedTest
    @ValueSource(strings = {"texte", "ordinal()", "ordinal(a;;b)", "ordinal(a;a)", "ordinal(a;b"})
    void refuseUnTypeInvalide(String texte) {
        assertThrows(IllegalArgumentException.class, () -> DescripteurColonne.lire(texte));
    }

    @Test
    void numeriserAccepteLaVirguleDecimale() {
        assertEquals(1.5, DescripteurColonne.NUMERIQUE.numeriser("1,5"));
    }

    @Test
    void numeriserRefuseUnTexteDansUneColonneNumerique() {
        assertThrows(IllegalArgumentException.class, () -> DescripteurColonne.NUMERIQUE.numeriser("abc"));
    }
}

package models;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AbstractObservableTest {

    private static final class Sujet extends AbstractObservable {
    }

    @Test
    void notifieTousLesObservateursEnLeurPassantLaSource() {
        Sujet sujet = new Sujet();
        List<Observable> sources = new ArrayList<>();
        sujet.ajouterObservateur(sources::add);
        sujet.ajouterObservateur(sources::add);

        sujet.notifierObservateurs();

        assertEquals(2, sources.size());
        assertSame(sujet, sources.get(0));
        assertSame(sujet, sources.get(1));
    }

    @Test
    void notifieDansLOrdreDAbonnement() {
        Sujet sujet = new Sujet();
        List<String> ordre = new ArrayList<>();
        sujet.ajouterObservateur(s -> ordre.add("premier"));
        sujet.ajouterObservateur(s -> ordre.add("deuxieme"));
        sujet.ajouterObservateur(s -> ordre.add("troisieme"));

        sujet.notifierObservateurs();

        assertEquals(List.of("premier", "deuxieme", "troisieme"), ordre);
    }

    @Test
    void unObservateurAjouteDeuxFoisNEstNotifieQuUneFois() {
        Sujet sujet = new Sujet();
        AtomicInteger n = new AtomicInteger();
        Observateur o = s -> n.incrementAndGet();
        sujet.ajouterObservateur(o);
        sujet.ajouterObservateur(o);

        sujet.notifierObservateurs();

        assertEquals(1, n.get());
    }

    @Test
    void unObservateurRetireNEstPlusNotifie() {
        Sujet sujet = new Sujet();
        AtomicInteger n = new AtomicInteger();
        Observateur o = s -> n.incrementAndGet();
        sujet.ajouterObservateur(o);
        sujet.notifierObservateurs();

        sujet.retirerObservateur(o);
        sujet.notifierObservateurs();

        assertEquals(1, n.get());
    }

    @Test
    void retirerUnObservateurInconnuNeFaitRien() {
        Sujet sujet = new Sujet();

        assertDoesNotThrow(() -> sujet.retirerObservateur(s -> { }));
    }

    @Test
    void unObservateurPeutSeRetirerPendantLaNotification() {
        Sujet sujet = new Sujet();
        AtomicInteger n = new AtomicInteger();
        Observateur[] soi = new Observateur[1];
        soi[0] = s -> {
            n.incrementAndGet();
            sujet.retirerObservateur(soi[0]);
        };
        sujet.ajouterObservateur(soi[0]);

        sujet.notifierObservateurs();
        sujet.notifierObservateurs();

        assertEquals(1, n.get()); 
    }

    @Test
    void unObservateurRetirePendantLaNotificationNeBloquePasLesAutres() {
        Sujet sujet = new Sujet();
        AtomicInteger appeles = new AtomicInteger();
        Observateur[] premier = new Observateur[1];
        premier[0] = s -> sujet.retirerObservateur(premier[0]);
        sujet.ajouterObservateur(premier[0]);
        sujet.ajouterObservateur(s -> appeles.incrementAndGet());

        sujet.notifierObservateurs();

        assertEquals(1, appeles.get());
    }

    @Test
    void ajouterUnObservateurNulEstRefuse() {
        assertThrows(NullPointerException.class, () -> new Sujet().ajouterObservateur(null));
    }

    @Test
    void notifierSansObservateurNeFaitRien() {
        assertDoesNotThrow(() -> new Sujet().notifierObservateurs());
    }
}

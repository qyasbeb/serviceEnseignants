package champollion;

import java.time.LocalDateTime;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class ChampollionJUnitTest {
    Enseignant untel;
    UE uml, java;
    Salle salle;
    LocalDateTime date;

    @BeforeEach
    public void setUp() {
        untel = new Enseignant("untel", "untel@gmail.com");
        uml = new UE("UML");
        java = new UE("Programmation en java");
        salle = new Salle("B12", 30);
        date = LocalDateTime.of(2026, 1, 12, 8, 0);
    }

    private Intervention inter(UE ue, TypeIntervention type, int duree) {
        return new Intervention(ue, type, salle, date, duree);
    }

    @Test
    public void testNouvelEnseignantSansService() {
        assertEquals(0, untel.heuresPrevues(), "Un nouvel enseignant doit avoir 0 heures prévues");
    }

    @Test
    public void testAjouteHeures() {

        untel.ajouteEnseignement(uml, 0, 10, 0);
        assertEquals(10, untel.heuresPrevuesPourUE(uml));
        untel.ajouteEnseignement(uml, 0, 20, 0);
        assertEquals(30, untel.heuresPrevuesPourUE(uml));
    }

    @Test
    public void testEquivalentTD() {
        untel.ajouteEnseignement(uml, 10, 20, 20); // 15 + 20 + 15
        assertEquals(50, untel.heuresPrevues());
        assertEquals(50, untel.heuresPrevuesPourUE(uml));
    }

    @Test
    public void testHeuresPrevuesSurPlusieursUE() {
        untel.ajouteEnseignement(uml, 10, 0, 0);  // 15
        untel.ajouteEnseignement(java, 0, 20, 4); // 23
        assertEquals(38, untel.heuresPrevues());
        assertEquals(15, untel.heuresPrevuesPourUE(uml));
        assertEquals(23, untel.heuresPrevuesPourUE(java));
    }

    @Test
    public void testHeuresPrevuesPourUEInconnue() {
        untel.ajouteEnseignement(uml, 0, 10, 0);
        assertEquals(0, untel.heuresPrevuesPourUE(java));
    }

    @Test
    public void testArrondi() {
        untel.ajouteEnseignement(uml, 0, 0, 1);  // 0,75 -> 1
        assertEquals(1, untel.heuresPrevues());

        untel.ajouteEnseignement(java, 0, 0, 1); // 1,5 -> 2
        assertEquals(2, untel.heuresPrevues());
    }

    @Test
    public void testSousService() {
        untel.ajouteEnseignement(uml, 0, 191, 0);
        assertTrue(untel.enSousService());
        untel.ajouteEnseignement(java, 0, 1, 0); // 192h
        assertFalse(untel.enSousService());
    }

    @Test
    public void testResteAPlanifierSansIntervention() {
        untel.ajouteEnseignement(uml, 10, 20, 30);
        assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.CM));
        assertEquals(20, untel.resteAPlanifier(uml, TypeIntervention.TD));
        assertEquals(30, untel.resteAPlanifier(uml, TypeIntervention.TP));
    }

    @Test
    public void testResteAPlanifierUEInconnue() {
        assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.CM));
    }

    @Test
    public void testAjouteIntervention() {
        untel.ajouteEnseignement(uml, 10, 20, 30);
        Intervention i = inter(uml, TypeIntervention.TD, 4);
        untel.ajouteIntervention(i);
        assertEquals(16, untel.resteAPlanifier(uml, TypeIntervention.TD));
        assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.CM));

        assertSame(untel, i.getIntervenant());
    }

    @Test
    public void testAjouteInterventionPourChaqueType() {
        untel.ajouteEnseignement(uml, 2, 3, 4);
        untel.ajouteIntervention(inter(uml, TypeIntervention.CM, 2));
        untel.ajouteIntervention(inter(uml, TypeIntervention.TD, 3));
        untel.ajouteIntervention(inter(uml, TypeIntervention.TP, 4));
        assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.CM));
        assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.TD));
        assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.TP));
    }

    @Test
    public void testInterventionExactementLeReste() {
        untel.ajouteEnseignement(uml, 0, 4, 0);
        assertDoesNotThrow(() -> untel.ajouteIntervention(inter(uml, TypeIntervention.TD, 4)));
    }

    @Test
    public void testInterventionTropLongue() {
        untel.ajouteEnseignement(uml, 0, 4, 0);
        assertThrows(IllegalArgumentException.class,
                () -> untel.ajouteIntervention(inter(uml, TypeIntervention.TD, 5)));
        assertEquals(4, untel.resteAPlanifier(uml, TypeIntervention.TD));
    }

    @Test
    public void testDepassementCumule() {
        untel.ajouteEnseignement(uml, 0, 4, 0);
        untel.ajouteIntervention(inter(uml, TypeIntervention.TD, 3));

        assertThrows(IllegalArgumentException.class,
                () -> untel.ajouteIntervention(inter(uml, TypeIntervention.TD, 2)));
    }

    @Test
    public void testInterventionSansServicePrevuPourCeType() {
        untel.ajouteEnseignement(uml, 0, 4, 0);
        assertThrows(IllegalArgumentException.class,
                () -> untel.ajouteIntervention(inter(uml, TypeIntervention.CM, 1)));
    }

    @Test
    public void testInterventionSansServicePrevuPourCetteUE() {
        untel.ajouteEnseignement(uml, 0, 4, 0);
        assertThrows(IllegalArgumentException.class,
                () -> untel.ajouteIntervention(inter(java, TypeIntervention.TD, 1)));
    }

    @Test
    public void testAutreUEOuAutreTypeNeComptentPas() {
        untel.ajouteEnseignement(uml, 4, 4, 0);
        untel.ajouteEnseignement(java, 0, 4, 0);
        untel.ajouteIntervention(inter(uml, TypeIntervention.CM, 4));  // même UE, autre type
        untel.ajouteIntervention(inter(java, TypeIntervention.TD, 4)); // autre UE, même type
        assertEquals(4, untel.resteAPlanifier(uml, TypeIntervention.TD));
    }

    @Test
    public void testInterventionAnnuleeNeComptePas() {
        untel.ajouteEnseignement(uml, 0, 4, 0);
        Intervention i = inter(uml, TypeIntervention.TD, 4);
        untel.ajouteIntervention(i);

        assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.TD));
        i.setAnnulee(true);
        assertEquals(4, untel.resteAPlanifier(uml, TypeIntervention.TD));
    }
}

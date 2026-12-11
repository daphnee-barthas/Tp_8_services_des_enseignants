package champollion;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;

public class ChampollionJUnitTest {
	Enseignant untel;
	UE uml, java;
		
	@BeforeEach
	public void setUp() {
		untel = new Enseignant("untel", "untel@gmail.com");
		uml = new UE("UML");
		java = new UE("Programmation en java");		
	}
	

	@Test
	public void testNouvelEnseignantSansService() {
		assertEquals(0, untel.heuresPrevues(),
                        "Un nouvel enseignant doit avoir 0 heures prévues");
	}
	
	@Test
	public void testAjouteHeures() {
                // 10h TD pour UML
		untel.ajouteEnseignement(uml, 0, 10, 0);

		assertEquals(10, untel.heuresPrevuesPourUE(uml),
                        "L'enseignant doit maintenant avoir 10 heures prévues pour l'UE 'uml'");

		// 20h TD pour UML
        untel.ajouteEnseignement(uml, 0, 20, 0);
                
		assertEquals(10 + 20, untel.heuresPrevuesPourUE(uml),
                         "L'enseignant doit maintenant avoir 30 heures prévues pour l'UE 'uml'");		
		
	}

	@Test
	public void testCalculHeuresEquivalentesEtArrondi() {
		untel.ajouteEnseignement(uml, 1, 0, 0);
		untel.ajouteEnseignement(java, 0, 0, 2);

		assertEquals(2, untel.heuresPrevuesPourUE(uml));
		assertEquals(2, untel.heuresPrevuesPourUE(java));
		assertEquals(3, untel.heuresPrevues());
		assertEquals(0, untel.heuresPrevuesPourUE(new UE("Autre UE")));
	}

	@Test
	public void testSousServiceEtSeuilAnnuel() {
		assertTrue(untel.enSousService());
		untel.ajouteEnseignement(uml, 128, 0, 0);
		assertEquals(192, untel.heuresPrevues());
		assertFalse(untel.enSousService());
	}

	@Test
	public void testResteAPlanifierParUeEtTypeEtAnnulation() {
		untel.ajouteEnseignement(uml, 0, 4, 3);
		Intervention td = intervention(uml, TypeIntervention.TD, 2);
		Intervention tp = intervention(uml, TypeIntervention.TP, 1);
		untel.ajouteIntervention(td);
		untel.ajouteIntervention(tp);

		assertEquals(2, untel.resteAPlanifier(uml, TypeIntervention.TD));
		assertEquals(2, untel.resteAPlanifier(uml, TypeIntervention.TP));
		assertEquals(0, untel.resteAPlanifier(java, TypeIntervention.TD));
		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.CM));
		assertSame(untel, td.getIntervenant());

		td.setAnnulee(true);
		assertEquals(4, untel.resteAPlanifier(uml, TypeIntervention.TD));
	}

	@Test
	public void testRefuseDeDepasserServicePrevu() {
		untel.ajouteEnseignement(uml, 0, 2, 0);

		assertThrows(IllegalArgumentException.class,
				() -> untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 3)));
		assertEquals(2, untel.resteAPlanifier(uml, TypeIntervention.TD));
	}

	@Test
	public void testInterventionAnnuleeNeConsommePasLeService() {
		Intervention annulee = intervention(uml, TypeIntervention.TD, 1);
		annulee.setAnnulee(true);

		untel.ajouteIntervention(annulee);
		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.TD));
	}

	@Test
	public void testRefuseInterventionDejaAjoutee() {
		untel.ajouteEnseignement(uml, 0, 2, 0);
		Intervention intervention = intervention(uml, TypeIntervention.TD, 1);
		untel.ajouteIntervention(intervention);

		assertThrows(IllegalArgumentException.class, () -> untel.ajouteIntervention(intervention));
		assertEquals(1, untel.resteAPlanifier(uml, TypeIntervention.TD));
	}

	@Test
	public void testRefuseVolumesNegatifs() {
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteEnseignement(uml, -1, 0, 0));
		untel.ajouteEnseignement(uml, 0, 1, 0);
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteEnseignement(uml, 0, -1, 0));
		assertEquals(1, untel.heuresPrevuesPourUE(uml));
	}

	@Test
	public void testRefuseInterventionAffecteeAUnAutreEnseignant() {
		untel.ajouteEnseignement(uml, 0, 2, 0);
		Intervention intervention = intervention(uml, TypeIntervention.TD, 1);
		untel.ajouteIntervention(intervention);
		Enseignant autre = new Enseignant("autre", "autre@gmail.com");
		autre.ajouteEnseignement(uml, 0, 2, 0);

		assertThrows(IllegalArgumentException.class, () -> autre.ajouteIntervention(intervention));
		assertEquals(2, autre.resteAPlanifier(uml, TypeIntervention.TD));
		assertEquals(1, untel.resteAPlanifier(uml, TypeIntervention.TD));
	}

	@Test
	public void testRejetteArgumentsNull() {
		assertThrows(NullPointerException.class, () -> untel.ajouteEnseignement(null, 0, 0, 0));
		assertThrows(NullPointerException.class, () -> untel.heuresPrevuesPourUE(null));
		assertThrows(NullPointerException.class, () -> untel.ajouteIntervention(null));
		assertThrows(NullPointerException.class, () -> untel.resteAPlanifier(null, TypeIntervention.TD));
		assertThrows(NullPointerException.class, () -> untel.resteAPlanifier(uml, null));
	}

	private static Intervention intervention(UE ue, TypeIntervention type, int duree) {
		return new Intervention(new Date(), 10, duree, ue, new Salle("A101", 30), type);
	}
	
}

package info.openrocket.core.rocketcomponent;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import info.openrocket.core.document.OpenRocketDocument;
import info.openrocket.core.file.GeneralRocketLoader;
import info.openrocket.core.util.BaseTestCase;

public class CenteringRingTest extends BaseTestCase {
	private static final String DESIGN = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
			+ "<openrocket version=\"1.4\" creator=\"OpenRocket test\"><rocket><name>Centering ring test</name>"
			+ "<subcomponents><stage><name>Sustainer</name><subcomponents><bodytube><name>Body tube</name>"
			+ "<length>0.3</length><thickness>0.001</thickness><radius>0.04</radius><subcomponents>"
			+ "<innertube><name>Inner tube</name><position type=\"top\">0.0</position><length>0.1</length>"
			+ "<outerradius>0.01</outerradius><thickness>0.001</thickness></innertube>"
			+ "<centeringring><name>Centering ring</name><position type=\"top\">0.0</position><length>0.002</length>"
			+ "<outerradius>auto</outerradius><innerradius>auto</innerradius></centeringring>"
			+ "</subcomponents></bodytube></subcomponents></stage></subcomponents></rocket></openrocket>";

	@TempDir
	Path tempDir;

	@Test
	public void testSettingLoadedAutomaticRadiusToDisplayedValueDisablesAutomaticMode() throws Exception {
		Path designFile = tempDir.resolve("centering-ring.ork");
		Files.writeString(designFile, DESIGN);
		OpenRocketDocument document = new GeneralRocketLoader(designFile.toFile()).load();
		CenteringRing ring = findAutomaticCenteringRing(document.getRocket());
		assertNotNull(ring, "Expected an automatic centering ring in the loaded design");
		assertTrue(ring.isInnerRadiusAutomatic(), "Opening the file should leave its radius automatic");

		double displayedRadius = ring.getInnerRadius();
		assertTrue(ring.isInnerRadiusAutomatic(), "Reading the computed radius should not disable automatic mode");

		ring.setInnerRadius(displayedRadius);

		assertFalse(ring.isInnerRadiusAutomatic(), "Setting the displayed value should make the radius fixed");
	}

	private static CenteringRing findAutomaticCenteringRing(RocketComponent component) {
		if (component instanceof CenteringRing ring && ring.isInnerRadiusAutomatic()) {
			return ring;
		}
		for (RocketComponent child : component.getChildren()) {
			CenteringRing ring = findAutomaticCenteringRing(child);
			if (ring != null) {
				return ring;
			}
		}
		return null;
	}
}
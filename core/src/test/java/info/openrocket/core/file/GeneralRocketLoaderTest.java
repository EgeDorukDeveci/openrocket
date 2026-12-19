package info.openrocket.core.file;

import info.openrocket.core.document.OpenRocketDocument;
import info.openrocket.core.util.BaseTestCase;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class GeneralRocketLoaderTest extends BaseTestCase {
	private static final String DESIGN = "<?xml version='1.0' encoding='utf-8'?>\n"
			+ "<openrocket version=\"1.6\" creator=\"OpenRocket 13.04\"><rocket><name>Zip test</name>"
			+ "<subcomponents><stage><name>Sustainer</name></stage></subcomponents></rocket></openrocket>";

	/** The design does not have to be the first entry of the container. */
	@Test
	public void testDesignAfterOtherZipEntries() throws Exception {
		OpenRocketDocument document = load("decals/", "decals/beta.png", "rocket.ork");

		assertEquals("Zip test", document.getRocket().getName());
		assertEquals(1, document.getRocket().getStageCount());
	}

	/** A container without a design must be reported instead of loading an empty rocket. */
	@Test
	public void testZipWithoutDesign() {
		assertThrows(RocketLoadException.class, () -> load("decals/", "decals/beta.png"));
	}

	private static OpenRocketDocument load(String... entryNames) throws IOException, RocketLoadException {
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
			for (String name : entryNames) {
				zip.putNextEntry(new ZipEntry(name));
				if (name.endsWith(".ork")) {
					zip.write(DESIGN.getBytes(StandardCharsets.UTF_8));
				}
				zip.closeEntry();
			}
		}
		return new GeneralRocketLoader(new File("test.ork")).load(new ByteArrayInputStream(bytes.toByteArray()), "test");
	}
}

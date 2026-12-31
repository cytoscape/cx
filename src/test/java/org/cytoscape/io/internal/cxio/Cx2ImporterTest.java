package org.cytoscape.io.internal.cxio;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.Test;
import org.ndexbio.cxio.aspects.datamodels.ATTRIBUTE_DATA_TYPE;

public class Cx2ImporterTest {

	/** A style can map a column that the network doesn't have, without stating its type. */
	@Test
	public void theTypeOfAnUnknownColumnComesFromTheMappedValues() {
		assertEquals(ATTRIBUTE_DATA_TYPE.BOOLEAN, typeOf(false, true));
		assertEquals(ATTRIBUTE_DATA_TYPE.INTEGER, typeOf(1, 2));
		assertEquals(ATTRIBUTE_DATA_TYPE.LONG, typeOf(1, 3_000_000_000L));
		assertEquals(ATTRIBUTE_DATA_TYPE.DOUBLE, typeOf(1, 2.5));
		assertEquals(ATTRIBUTE_DATA_TYPE.STRING, typeOf("a", "b"));
		assertEquals(ATTRIBUTE_DATA_TYPE.STRING, typeOf("a", 1));
		assertEquals(ATTRIBUTE_DATA_TYPE.STRING, typeOf());
	}

	private static ATTRIBUTE_DATA_TYPE typeOf(Object... values) {
		final List<Map<String, Object>> mappings = new ArrayList<>();
		for (Object value : values)
			mappings.add(Collections.singletonMap("v", value));
		return Cx2Importer.getValueType(mappings);
	}
}

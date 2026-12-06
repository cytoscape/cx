package org.cytoscape.io.cx;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.StreamSupport;

import org.cytoscape.io.cx.helpers.TestUtil;
import org.cytoscape.io.internal.cxio.Cx2Importer;
import org.cytoscape.io.internal.cx_writer.CxNetworkWriter;
import org.cytoscape.model.CyNetwork;
import org.cytoscape.work.TaskMonitor;
import org.junit.BeforeClass;
import org.junit.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.MissingNode;

public class Cx2OpaqueAspectsTest {

	@BeforeClass
	public static void init() {
		TestUtil.init();
	}

	@Test
	public void preservesOpaqueAspectsWhenReExportingCX2() throws Exception {
		String cx2 = "[{\"CXVersion\":\"2.0\"},"
				+ "{\"metaData\":[{\"name\":\"nodes\",\"elementCount\":1},"
				+ "{\"name\":\"customAspects\",\"elementCount\":2}]},"
				+ "{\"attributeDeclarations\":[{\"nodes\":{\"probeLabel\":{\"d\":\"string\"}}}]},"
				+ "{\"nodes\":[{\"id\":0,\"v\":{\"probeLabel\":\"node\"}}]},"
				+ "{\"customAspects\":[{\"value\":1},{\"value\":2}]},"
				+ "{\"status\":[{\"success\":true}]}]";

		CyNetwork network = new Cx2Importer(
				new ByteArrayInputStream(cx2.getBytes(StandardCharsets.UTF_8)), false).importNetwork();
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		new CxNetworkWriter(output, network, false, false, true).run(mock(TaskMonitor.class));

		ObjectMapper mapper = new ObjectMapper();
		JsonNode exported = mapper.readTree(output.toByteArray());
		assertTrue(aspect(exported, "status").path(0).path("success").asBoolean());
		assertEquals(aspect(mapper.readTree(cx2), "customAspects"), aspect(exported, "customAspects"));
		assertTrue(StreamSupport.stream(aspect(exported, "metaData").spliterator(), false)
				.anyMatch(entry -> "customAspects".equals(entry.path("name").asText())
						&& entry.path("elementCount").asInt() == 2));

		JsonNode nodes = aspect(exported, "nodes");
		assertEquals(1, nodes.size());
		assertEquals("node", nodes.path(0).path("v").path("probeLabel").asText());
	}

	private static JsonNode aspect(JsonNode document, String name) {
		for (JsonNode fragment : document) {
			if (fragment.has(name)) {
				return fragment.get(name);
			}
		}
		return MissingNode.getInstance();
	}
}

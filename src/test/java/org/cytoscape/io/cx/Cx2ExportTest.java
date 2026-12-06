package org.cytoscape.io.cx;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import org.cytoscape.io.cx.helpers.TestUtil;
import org.cytoscape.io.internal.CyServiceModule;
import org.cytoscape.io.internal.cx_writer.CxNetworkWriter;
import org.cytoscape.io.internal.cxio.Cx2Importer;
import org.cytoscape.io.internal.cxio.CxUtil;
import org.cytoscape.model.CyNetwork;
import org.cytoscape.model.CyNetworkFactory;
import org.cytoscape.model.CyNode;
import org.cytoscape.work.TaskMonitor;
import org.junit.BeforeClass;
import org.junit.Test;

public class Cx2ExportTest {

	@BeforeClass
	public static void init() {
		TestUtil.init();
	}

	@Test
	public void preservesRepresentsOnNodeExport() throws Exception {
		CyNetwork network = CyServiceModule.getService(CyNetworkFactory.class).createNetwork();
		CyNode node = network.addNode();
		network.getDefaultNodeTable().createColumn(CxUtil.REPRESENTS, String.class, false);
		network.getDefaultNodeTable().createColumn("label", String.class, false);
		network.getRow(node).set(CxUtil.REPRESENTS, "example:123");
		network.getRow(node).set("label", "Example");

		ByteArrayOutputStream output = new ByteArrayOutputStream();
		new CxNetworkWriter(output, network, false, false, true).run(mock(TaskMonitor.class));

		CyNetwork imported = new Cx2Importer(
				new ByteArrayInputStream(output.toByteArray()), false).importNetwork();
		assertEquals(1, imported.getNodeCount());
		CyNode importedNode = imported.getNodeList().get(0);
		assertEquals("Example", imported.getRow(importedNode).get("label", String.class));
		assertEquals("example:123", imported.getRow(importedNode).get(CxUtil.REPRESENTS, String.class));
	}
}

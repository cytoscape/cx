package org.cytoscape.io.cx;

import org.cytoscape.io.DataCategory;
import org.cytoscape.io.cx.helpers.TestUtil;
import org.cytoscape.io.internal.cx_reader.CytoscapeCx2FileFilter;
import org.cytoscape.io.internal.cx_reader.CytoscapeCxFileFilter;
import org.cytoscape.io.util.StreamUtil;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FilenameFilter;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;


public class CxFileFilterTest {
	
	private CytoscapeCxFileFilter filter;

	
	@Before
	public void init() {
		StreamUtil streamUtil = mock(StreamUtil.class);
		filter = new CytoscapeCxFileFilter(streamUtil);
	}
	
	@Test
	public void FileFilterTest() throws FileNotFoundException {
		
		File dir = TestUtil.getResource("subnets");
		checkFiles(dir, true);

		checkFile(TestUtil.getResource("specialCases", "empty.cx"), false);
		
	}
	
	@Test
	public void eachFormatIsAcceptedByItsOwnFilterOnly() {
		final CytoscapeCxFileFilter cx2Filter = new CytoscapeCx2FileFilter(mock(StreamUtil.class));
		final String cx1 = "[{\"numberVerification\":[{\"longNumber\":281474976710655}]},{\"metaData\":[{\"name\":\"nodes\"}]}]";
		final String cx2 = "[{\"CXVersion\":\"2.0\",\"hasFragments\":false},{\"metaData\":[{\"name\":\"nodes\"}]}]";
		assertEquals(true, accepts(filter, cx1));
		assertEquals(false, accepts(filter, cx2));
		assertEquals(false, accepts(cx2Filter, cx1));
		assertEquals(true, accepts(cx2Filter, cx2));
	}

	private static boolean accepts(CytoscapeCxFileFilter filter, String content) {
		return filter.accepts(new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)), DataCategory.NETWORK);
	}
	
	public void checkFile(File f, boolean valid) throws FileNotFoundException {
		InputStream stream = new FileInputStream(f);
		assertEquals(f.getName() + " incorrectly read by CxFileFilter", valid, filter.accepts(stream, DataCategory.NETWORK));
	}
	
	public void checkFiles(File dir, boolean valid) throws FileNotFoundException {
		File [] files = dir.listFiles(new FilenameFilter() {
		    @Override
		    public boolean accept(File dir, String name) {
		        return name.endsWith(".cx");
		    }
		});
		for (File file : files) {
			checkFile(file, valid);
		}
	}
}
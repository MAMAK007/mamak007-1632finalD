package main;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MainTest {

	@TempDir
	static Path tempDir; // JUnit-managed scratch folder for CSV fixtures

	/** Write a CSV fixture to the temp dir and return its path. */
	private static String csv(String content) throws IOException {
		Path f = tempDir.resolve("test.csv");
		Files.writeString(f, content);
		return f.toString();
	}

	@Test
	void parsesMultiplePolygonsSeparatedByNameChange() throws IOException {
		List<Polygon> gifts = Main.parseCsv(csv(
				"gift1,0,0\ngift1,10,0\ngift1,10,10\n"
					+ "gift2,0,0\ngift2,5,0\ngift2,5,5\n"));
		assertEquals(2, gifts.size());
		assertEquals(3, gifts.get(0).getPoints().size());
		assertEquals(3, gifts.get(1).getPoints().size());
	}

	@Test
	void blankLinesSeparateGiftsWithTheSameName() throws IOException {
		// Two gifts sharing a name, separated only by a blank line
		List<Polygon> gifts = Main.parseCsv(csv(
				"tri,0,0\ntri,10,0\ntri,0,10\n\ntri,1,1\ntri,4,1\ntri,1,4\n"));
		assertEquals(2, gifts.size());
	}

	@Test
	void commentsAndWhitespaceAreIgnored() throws IOException {
		List<Polygon> gifts = Main.parseCsv(csv(
				"# a comment\n   \ntri, 0 , 0 \ntri,10,0\ntri,0,10\n"));
		assertEquals(1, gifts.size());
		assertEquals(3, gifts.get(0).getPoints().size());
	}

	@Test
	void malformedLinesAreSkippedNotFatal() throws IOException {
		// One junk line between valid vertices must not lose the gift
		List<Polygon> gifts = Main.parseCsv(csv(
				"tri,0,0\nnot,enough\ntri,10,abc\ntri,0,10\n"));
		assertEquals(1, gifts.size());
		// Only the two good lines survive
		assertEquals(2, gifts.get(0).getPoints().size());
	}

	@Test
	void missingFileReturnsEmptyList() {
		List<Polygon> gifts = Main.parseCsv(tempDir.resolve("nope.csv").toString());
		assertTrue(gifts.isEmpty());
	}

	@Test
	void emptyFileReturnsEmptyList() throws IOException {
		List<Polygon> gifts = Main.parseCsv(csv(""));
		assertTrue(gifts.isEmpty());
	}
}

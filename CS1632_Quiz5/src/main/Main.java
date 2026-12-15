package main;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

	public static void main(String[] args) {
		if (args.length > 0) {
			// Mode 1: a CSV path was given as a program argument
			List<Polygon> gifts = parseCsv(args[0]);
			if (gifts.isEmpty()) {
				System.err.println("No polygons found in \"" + args[0] + "\" - is the file empty or missing?");
				return;
			}
			int giftNum = 1;
			for (Polygon poly : gifts) {
				printResult(giftNum, PackageCalculator.calc(poly));
				giftNum++;
			}
		} else {
			// Mode 2: no arguments - interactive manual entry
			manualEntry();
		}
	}

	/** Shared printing so both modes produce identical output. */
	private static void printResult(int giftNum, PackageCalculator.MinMax result) {
		System.out.println("Gift " + giftNum);
		System.out.printf("Minimum area = %.3f%n", result.minArea()); // %.3f = 3 decimals
		System.out.printf("Maximum area = %.3f%n", result.maxArea());
		System.out.println(); // blank line after each test case
	}

	/**
	 * Mode 2: prompt the user for vertices one gift at a time, 0 to quit.
	 */
	private static void manualEntry() {
		Scanner sc = new Scanner(System.in);
		int giftNum = 1;
		while (true) {
			// 1) Ask how many vertices this gift has
			System.out.print("How many vertices does the gift have? (0 to quit): ");
			int n = sc.nextInt();
			if (n == 0) {
				break; // user is done entering gifts
			}
			if (n < 3) {
				// A polygon needs at least 3 vertices; guard against bad input
				System.out.println("A gift needs at least 3 vertices - try again.");
				continue;
			}

			// 2) Ask for each vertex, in the order they are connected
			Polygon poly = new Polygon();
			System.out.println("Enter the coordinates for each vertex in order of connection:");
			for (int i = 0; i < n; i++) {
				System.out.print("  Vertex " + (i + 1) + " (x y): ");
				double x = sc.nextDouble();
				double y = sc.nextDouble();
				poly.addPoint(x, y);
			}

			printResult(giftNum, PackageCalculator.calc(poly));
			giftNum++;
		}

		System.out.println("Goodbye!");
		sc.close();
	}

	/**
	 * Mode 1: parse one or more polygons from a CSV file.
	 *
	 * Expected format - one vertex per line:
	 *   name,x,y
	 * Lines starting with '#' are comments. Blank lines separate gifts;
	 * a line whose name differs from the previous one also starts a new gift.
	 * Invalid lines are skipped with a warning rather than crashing - one
	 * typo shouldn't lose the whole run.
	 */
	static List<Polygon> parseCsv(String csvPath) { // package-private so SanityCheck/tests can call it
		List<Polygon> gifts = new ArrayList<>();
		String currentName = null;
		Polygon current = null;

		try {
			List<String> lines = Files.readAllLines(Path.of(csvPath));
			for (int i = 0; i < lines.size(); i++) {
				String line = lines.get(i).trim();
				if (line.isEmpty() || line.startsWith("#")) {
				continue; // skip comments and blank separators
			}

				String[] parts = line.split(",");
			if (parts.length < 3) {
				System.err.println("Skipping malformed line " + (i + 1) + ": \"" + line + "\"");
				continue;
			}

				try {
					double x = Double.parseDouble(parts[1].trim());
					double y = Double.parseDouble(parts[2].trim());

				// New gift when the name changes or we have none in progress
				if (current == null || !parts[0].trim().equals(currentName)) {
					current = new Polygon();
					currentName = parts[0].trim();
					gifts.add(current);
				}
					current.addPoint(x, y);
			}
			catch (NumberFormatException nfe) {
				System.err.println("Skipping line " + (i + 1) + " with bad number: \"" + line + "\"");
			}
		}
		} catch (IOException ioe) {
			// Missing/unreadable file: report clearly and return an empty list
			System.err.println("Could not read file \"" + csvPath + "\": " + ioe.getMessage());
			return gifts;
		}

		return gifts;
	}
}

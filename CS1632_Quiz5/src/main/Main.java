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
			manualEntry();
		}
	}

	/** Shared printing so both modes produce identical output. */
	private static void printResult(int giftNum, PackageCalculator.MinMax result) {
		System.out.println("Gift " + giftNum);
		System.out.printf("Minimum area = %.3f%n", result.minArea());
		System.out.printf("Maximum area = %.3f%n", result.maxArea());
		System.out.println();
	}

	/** Interactive mode: prompt for vertices one gift at a time, 0 to quit. */
	private static void manualEntry() {
		Scanner sc = new Scanner(System.in);
		int giftNum = 1;
		while (true) {
			System.out.print("How many vertices does the gift have? (0 to quit): ");
			int n = sc.nextInt();
			if (n == 0) {
				break;
			}
			if (n < 3) {
				System.out.println("A gift needs at least 3 vertices - try again.");
			continue;
			}

			Polygon poly = new Polygon();
			System.out.println("Enter the coordinates for each vertex in order of connection:");
			for (int i = 0; i < n; i++) {
				System.out.print("  Vertex " + (i + 1) + " (x y): ");
				poly.addPoint(sc.nextDouble(), sc.nextDouble());
			}

			printResult(giftNum++, PackageCalculator.calc(poly));
		}

		System.out.println("Goodbye!");
		sc.close();
	}

	/**
	 * Parse one or more polygons from a CSV file. One vertex per line:
	 *   name,x,y
	 * '#' lines are comments; blank lines separate gifts; a changed name
	 * also starts a new gift. Malformed lines are skipped with a warning.
	 */
	public static List<Polygon> parseCsv(String csvPath) {
		List<Polygon> gifts = new ArrayList<>();
		String currentName = null;
		Polygon current = null;
		boolean pendingBreak = false; // set by a blank line; starts a new gift

		try {
			List<String> lines = Files.readAllLines(Path.of(csvPath));
			for (int i = 0; i < lines.size(); i++) {
				String line = lines.get(i).trim();
				if (line.isEmpty()) {
					pendingBreak = true;
					continue;
				}
				if (line.startsWith("#")) {
					continue;
				}

				String[] parts = line.split(",");
				if (parts.length < 3) {
					System.err.println("Skipping malformed line " + (i + 1) + ": \"" + line + "\"");
					continue;
				}

				try {
					double x = Double.parseDouble(parts[1].trim());
					double y = Double.parseDouble(parts[2].trim());

					// New gift on a changed name, or after a blank line
					if (pendingBreak || current == null || !parts[0].trim().equals(currentName)) {
						current = new Polygon();
						currentName = parts[0].trim();
						gifts.add(current);
						pendingBreak = false;
					}
					current.addPoint(x, y);
				}
				catch (NumberFormatException nfe) {
					System.err.println("Skipping line " + (i + 1) + " with bad number: \"" + line + "\"");
				}
			}
		} catch (IOException ioe) {
			System.err.println("Could not read file \"" + csvPath + "\": " + ioe.getMessage());
			return gifts;
		}

		return gifts;
	}
}

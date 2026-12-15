package main;

import java.util.Scanner;

public class Main {

	public static void main(String[] args) {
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

			// Solve and report, same output format as the problem statement
			PackageCalculator.MinMax result = PackageCalculator.calc(poly);
			System.out.println();
			System.out.println("Gift " + giftNum);
			System.out.printf("Minimum area = %.3f%n", result.minArea()); // %.3f = 3 decimals
			System.out.printf("Maximum area = %.3f%n", result.maxArea());
			System.out.println(); // blank line after each test case
			giftNum++;
		}

		System.out.println("Goodbye!");
		sc.close();
	}
}

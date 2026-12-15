package main;

import java.util.List;

/**
 * TEMPORARY sanity harness (delete after verification).
 * Exercises the real parseCsv path from a fixed working directory and
 * checks the algorithm against the sample output in the problem statement.
 */
public class SanityCheck {

	public static void main(String[] args) {
		int failures = 0;

		// --- Test 1: CSV parsing produces 2 polygons with the right vertices ---
		List<Polygon> gifts = Main.parseCsv("src/data/gifts.csv");
		if (gifts.size() != 2) {
			System.out.println("FAIL: expected 2 polygons from CSV, got " + gifts.size());
			failures++;
		} else {
			System.out.println("PASS: CSV parsed into " + gifts.size() + " polygons");
			System.out.println("  triangle has " + gifts.get(0).getPoints().size() + " vertices");
			System.out.println("  square has " + gifts.get(1).getPoints().size() + " vertices");
		}

		// --- Test 2: sample triangle (-3,5) (7,9) (17,5): min 80, max 200 ---
		Polygon tri = new Polygon();
		tri.addPoint(-3, 5);
		tri.addPoint(7, 9);
		tri.addPoint(17, 5);
		PackageCalculator.MinMax r1 = PackageCalculator.calc(tri);
		failures += check("triangle", r1, 80.0, 200.0);

		// --- Test 3: sample square 10..20: min 100, max 200 ---
		Polygon sq = new Polygon();
		sq.addPoint(10, 10);
		sq.addPoint(10, 20);
		sq.addPoint(20, 20);
		sq.addPoint(20, 10);
		PackageCalculator.MinMax r2 = PackageCalculator.calc(sq);
		failures += check("square", r2, 100.0, 200.0);

		// --- Test 4: check CSV-driven results equal the direct-input results ---
		if (gifts.size() == 2) {
			PackageCalculator.MinMax c1 = PackageCalculator.calc(gifts.get(0));
			PackageCalculator.MinMax c2 = PackageCalculator.calc(gifts.get(1));
			failures += check("csv triangle", c1, 80.0, 200.0);
			failures += check("csv square", c2, 100.0, 200.0);
		}

		// --- Test 5: adversarial - concave polygon (hull must dominate) ---
		// A 'plus'-shaped dented polygon: hull is the 4 outer corners,
		// the dent points must not shrink the boxes.
		Polygon concave = new Polygon();
		concave.addPoint(0, 0);
		concave.addPoint(10, 0);
		concave.addPoint(10, 10);
		concave.addPoint(6, 6);   // dent toward center
		concave.addPoint(0, 10);
		PackageCalculator.MinMax r3 = PackageCalculator.calc(concave);
		// Hull is the 10x10 square: min box 100, and max over hull-edge
		// orientations of a square: side 10, diagonal-orientation box = 200
		failures += check("concave (hull is square)", r3, 100.0, 200.0);

		// --- Test 6: clockwise vs counter-clockwise input must not matter ---
		Polygon cw = new Polygon();
		cw.addPoint(-3, 5);
		cw.addPoint(17, 5);
		cw.addPoint(7, 9);
		PackageCalculator.MinMax r4 = PackageCalculator.calc(cw);
		failures += check("cw-order triangle", r4, 80.0, 200.0);

		System.out.println();
		if (failures == 0) {
			System.out.println("ALL CHECKS PASSED");
		} else {
			System.out.println(failures + " CHECK(S) FAILED");
		}
	}

	/** Compare with a small tolerance, as any float math deserves. */
	private static int check(String label, PackageCalculator.MinMax r, double expMin, double expMax) {
		boolean ok = Math.abs(r.minArea() - expMin) < 1e-6 && Math.abs(r.maxArea() - expMax) < 1e-6;
		if (ok) {
			System.out.printf("PASS: %-24s min=%.3f max=%.3f (expected %.3f / %.3f)%n",
					label, r.minArea(), r.maxArea(), expMin, expMax);
		} else {
			System.out.printf("FAIL: %-24s min=%.3f max=%.3f but expected %.3f / %.3f%n",
					label, r.minArea(), r.maxArea(), expMin, expMax);
		}
		return ok ? 0 : 1;
	}
}

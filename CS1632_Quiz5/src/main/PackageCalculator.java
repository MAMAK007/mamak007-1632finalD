package main;

import java.util.List;

public class PackageCalculator {

	/** Result record: lets main() print min/max without knowing how they were found. */
	public record MinMax(double minArea, double maxArea) {}

	/**
	 * Rotating-calipers core, simplified for teaching.
	 *
	 * Key theorem: if a rectangle wraps a convex polygon TIGHTLY, then at
	 * least one side of the rectangle is parallel to (flush with) an edge
	 * of the polygon. So we do not need to try every rotation angle - only
	 * one candidate orientation per hull edge. For each orientation we
	 * measure the axis-aligned bounding box area, then keep the smallest
	 * and largest over all orientations.
	 *
	 * Trick: instead of rotating the polygon (needs sin/cos), we PROJECT each
	 * point onto the edge direction and its perpendicular - same geometry,
	 * exact, and no floating-point drift from trig functions.
	 */
	public static MinMax calc(Polygon poly) {
		List<Polygon.Pt> hull = poly.convexHull();
		int n = hull.size();

		double bestMin = Double.MAX_VALUE;
		double bestMax = 0;

		for (int i = 0; i < n; i++) {
			Polygon.Pt a = hull.get(i);
			Polygon.Pt b = hull.get((i + 1) % n);

			// Unit direction vector along this hull edge. Dividing by the
			// edge length normalizes it, so rx below measures real distance.
			double len = Math.hypot(b.x() - a.x(), b.y() - a.y());
			if (len < 1e-12) {
				continue; // duplicate points guard
			}
			double dx = (b.x() - a.x()) / len;
			double dy = (b.y() - a.y()) / len;

			double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE;
			double minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;

			// Bounding box in the ROTATED coordinate frame: rx = how far
			// along the edge direction, ry = how far along the perpendicular.
			for (Polygon.Pt p : hull) {
				double rx = dx * p.x() + dy * p.y();       // projection onto edge direction
				double ry = -dy * p.x() + dx * p.y();      // projection onto perpendicular
				if (rx < minX) minX = rx;
				if (rx > maxX) maxX = rx;
				if (ry < minY) minY = ry;
				if (ry > maxY) maxY = ry;
			}

			double area = (maxX - minX) * (maxY - minY);
			bestMin = Math.min(bestMin, area);
			bestMax = Math.max(bestMax, area);
		}

		return new MinMax(bestMin, bestMax);
	}
}

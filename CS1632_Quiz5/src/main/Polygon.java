package main;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Polygon {

	// One polygon vertex. A 'record' gives us a constructor, accessors,
	// equals() and hashCode() for free - perfect for plain data carriers.
	public record Pt(double x, double y) {}

	private final List<Pt> pts = new ArrayList<>();

	public void addPoint(double x, double y) {
		pts.add(new Pt(x, y));
	}

	public List<Pt> getPoints() {
		return pts;
	}

	/** Sort lexicographically: by x, ties broken by y (needed for monotone chain). */
	private static final Comparator<Pt> XY = Comparator
			.comparingDouble(Pt::x).thenComparingDouble(Pt::y);

	/**
	 * Andrew's monotone-chain convex hull.
	 * Returns hull vertices in counter-clockwise order.
	 *
	 * The classic trick here is building the hull as a STACK:
	 * - push a point, then while the top two points plus the incoming point
	 *   stop turning left, pop - exactly like a matching-brackets problem.
	 * A point that breaks the invariant gets popped, and anything popped can
	 * never be a hull point again, so each point is pushed/popped at most
	 * once (O(n log n) total, dominated by the sort).
	 */
	public List<Pt> convexHull() {
		int n = pts.size();
		if (n < 3) {
			return new ArrayList<>(pts);
		}

		List<Pt> p = new ArrayList<>(pts);
		p.sort(XY);

		List<Pt> hull = new ArrayList<>();
		// Lower hull
		for (Pt q : p) {
			while (hull.size() >= 2 && cross(hull.get(hull.size() - 2), hull.get(hull.size() - 1), q) <= 0) {
				hull.remove(hull.size() - 1); // pop
			}
			hull.add(q);                     // push
		}
		// Upper hull
		int lowerSize = hull.size() + 1;
		for (int i = n - 2; i >= 0; i--) {
			Pt q = p.get(i);
			while (hull.size() >= lowerSize && cross(hull.get(hull.size() - 2), hull.get(hull.size() - 1), q) <= 0) {
				hull.remove(hull.size() - 1);
			}
			hull.add(q);
		}
		hull.remove(hull.size() - 1);      // last point == first point, drop it
		return hull;
	}

	/**
	 * Positive = q is to the LEFT of ray a->b (counter-clockwise turn).
	 * We use <= 0 in the hull loop so collinear points (lying flat on a hull
	 * edge) are discarded: they can never tighten or loosen a bounding box.
	 * This is the z-component of the 3D cross product:
	 * (b-a) x (q-a) = (bx-ax)(qy-ay) - (by-ay)(qx-ax)
	 */
	private static double cross(Pt a, Pt b, Pt q) {
		return (b.x() - a.x()) * (q.y() - a.y()) - (b.y() - a.y()) * (q.x() - a.x());
	}
}

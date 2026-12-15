package main;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Polygon {

	/** A single polygon vertex (x, y). */
	public record Pt(double x, double y) {}

	private final List<Pt> pts = new ArrayList<>();

	public void addPoint(double x, double y) {
		pts.add(new Pt(x, y));
	}

	public List<Pt> getPoints() {
		return pts;
	}

	/** Sort by x, then y (required by monotone chain). */
	private static final Comparator<Pt> XY = Comparator
			.comparingDouble(Pt::x).thenComparingDouble(Pt::y);

	/**
	 * Convex hull via Andrew's monotone chain, counter-clockwise.
	 * Stack-based: pop while the last two points stop turning left.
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
				hull.remove(hull.size() - 1);
			}
			hull.add(q);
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
		hull.remove(hull.size() - 1);
		return hull;
	}

	/** Cross product (b-a) x (q-a); positive = left turn. */
	private static double cross(Pt a, Pt b, Pt q) {
		return (b.x() - a.x()) * (q.y() - a.y()) - (b.y() - a.y()) * (q.x() - a.x());
	}
}

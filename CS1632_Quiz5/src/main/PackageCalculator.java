package main;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PackageCalculator {

	/** Result record: lets main() print min/max without knowing how they were found. */
	public record MinMax(double minArea, double maxArea) {}

	/**
	 * Computes the smallest and largest rectangles that touch all four sides of
	 * the gift's polygon (a "tight" fit), over EVERY possible orientation.
	 *
	 * Key facts that make an exhaustive-but-exact search possible:
	 *
	 * 1) Only the convex hull matters - interior/reflex vertices can never
	 *    touch a tight rectangle, and the support distances only change at hull
	 *    vertices.
	 *
	 * 2) As a rectangle at angle t rotates, WHICH hull vertex touches each of
	 *    the four sides only changes at "event" angles - when a side sits flush
	 *    with a hull edge (or perpendicular to one). Between consecutive event
	 *    angles the four contacts are FIXED points, and the area becomes a
	 *    closed-form function:
	 *        f(t) = (A cos t + B sin t)(D cos t - C sin t)
	 *    whose derivative f'(t) = (BC-AD) sin 2t + (BD-AC) cos 2t vanishes at
	 *    t = atan2(AC-BD, BC-AD)/2 (+ multiples of 90 degrees).
	 *
	 * 3) So the global min/max area is attained either AT an event angle or at
	 *    one of these interior stationary points - both computable EXACTLY.
	 *
	 * NOTE: trying only edge-flush boxes (classic rotating calipers) is
	 * sufficient for the MINIMUM tight rectangle but NOT for the MAXIMUM -
	 * the largest tight rectangle can touch all four sides at plain vertices
	 * with no side flush with any edge (see the sample: the triangle's max,
	 * 200.000, occurs at exactly 45 degrees).
	 */
	public static MinMax calc(Polygon poly) {
		List<Polygon.Pt> hull = poly.convexHull();
		int n = hull.size();
		if (n == 0) {
			return new MinMax(0, 0);
		}

		// --- Step 1: collect event angles in [0, PI) -------------------------
		// Rectangles repeat every 180 degrees, so [0, PI) covers all shapes.
		List<Double> events = new ArrayList<>();
		events.add(0.0);
		for (int i = 0; i < n; i++) {
			Polygon.Pt a = hull.get(i);
			Polygon.Pt b = hull.get((i + 1) % n);
			if (b.x() == a.x() && b.y() == a.y()) {
				continue; // duplicate point guard
			}
			// The edge direction and its perpendicular are both angles where a
			// rectangle side can sit flush / perpendicular to this edge.
			double t = Math.atan2(b.y() - a.y(), b.x() - a.x());
			if (t < 0) t += Math.PI;
			if (t >= Math.PI) t -= Math.PI;
			events.add(t);
			t = (t + Math.PI / 2) % Math.PI;
			events.add(t);
		}
		Collections.sort(events);
		// Deduplicate (rounding can create near-twins)
		List<Double> uniq = new ArrayList<>();
		for (double t : events) {
			if (uniq.isEmpty() || t - uniq.get(uniq.size() - 1) > 1e-12) {
				uniq.add(t);
			}
		}

		// --- Step 2: evaluate AT every event angle (direct scan is always valid)
		double bestMin = Double.MAX_VALUE;
		double bestMax = 0;
		for (double t : uniq) {
			double area = directArea(hull, t);
			bestMin = Math.min(bestMin, area);
			bestMax = Math.max(bestMax, area);
		}

		// --- Step 3: interior stationary points of each interval ---------------
		// Between consecutive events the contacts are fixed, so the closed-form
		// f(t) is valid; its max/min inside the open interval can be found by
		// solving f'(t) == 0. We discover the contacts by sampling the midpoint.
		List<Double> bounds = new ArrayList<>(uniq);
		bounds.add(uniq.get(0) + Math.PI); // wrap-around interval closes the circle

		for (int k = 0; k + 1 < bounds.size(); k++) {
			double lo = bounds.get(k);
			double hi = bounds.get(k + 1);
			if (hi - lo < 1e-12) {
				continue;
			}

			// Discover the fixed contacts at the interval midpoint
			double mid = (lo + hi) / 2;
			double cu = Math.cos(mid), su = Math.sin(mid);
			double puMin = Double.MAX_VALUE, puMax = -Double.MAX_VALUE;
			double pvMin = Double.MAX_VALUE, pvMax = -Double.MAX_VALUE;
			Polygon.Pt umin = null, umax = null, vmin = null, vmax = null;
			for (Polygon.Pt p : hull) {
				// u = (cos, sin) is the width axis, v = (-sin, cos) the height axis
				double pu = p.x() * cu + p.y() * su;     // projection on u
				double pv = -p.x() * su + p.y() * cu;    // projection on v
				if (pu < puMin) { puMin = pu; umin = p; }
				if (pu > puMax) { puMax = pu; umax = p; }
				if (pv < pvMin) { pvMin = pv; vmin = p; }
				if (pv > pvMax) { pvMax = pv; vmax = p; }
			}

			// Contact deltas: width(t) = deltaU.u(t), height(t) = deltaV.v(t)
			double A = umax.x() - umin.x();
			double B = umax.y() - umin.y();
			double C = vmax.x() - vmin.x();
			double D = vmax.y() - vmin.y();

			// f(t)  = (A cos t + B sin t)(D cos t - C sin t)
			//        = AD cos^2 t + (BD-AC) cos t sin t - BC sin^2 t
			// f'(t) = (BD-AC) cos 2t - (AD+BC) sin 2t = 0
			//   =>  tan 2t = (BD-AC)/(AD+BC), solved exactly with atan2
			double w = A * D + B * C;   // coefficient of -sin 2t
			double e = B * D - A * C;   // coefficient of +cos 2t
			if (Math.abs(w) < 1e-15 && Math.abs(e) < 1e-15) {
				continue; // f is constant in this interval; events already cover it
			}

			double t0 = 0.5 * Math.atan2(e, w); // one solution of f' == 0
			// f' has period 180 degrees (sin 2t, cos 2t), so try all four
			// stationary angles, keeping those INSIDE this open interval.
			for (int j = 0; j < 4; j++) {
				double t = t0 + j * Math.PI / 2;
				// normalize to [lo, lo + 2PI) so membership is easy to test
				while (t < lo) t += 2 * Math.PI;
				while (t >= lo + 2 * Math.PI) t -= 2 * Math.PI;
				if (t > lo + 1e-12 && t < hi - 1e-12) {
					double val = f(t, A, B, C, D);
					if (val > 0) {
						bestMin = Math.min(bestMin, val);
						bestMax = Math.max(bestMax, val);
					}
				}
			}
		}

		return new MinMax(bestMin, bestMax);
	}

	/**
	 * Area of the tight rectangle at EXACT angle t: project every hull point
	 * onto u and v and take the extents. Valid at any angle, including event
	 * angles where contact assignments are ambiguous.
	 */
	private static double directArea(List<Polygon.Pt> hull, double t) {
		double cu = Math.cos(t), su = Math.sin(t);
		double puMin = Double.MAX_VALUE, puMax = -Double.MAX_VALUE;
		double pvMin = Double.MAX_VALUE, pvMax = -Double.MAX_VALUE;
		for (Polygon.Pt p : hull) {
			double pu = p.x() * cu + p.y() * su;
		double pv = -p.x() * su + p.y() * cu;
			puMin = Math.min(puMin, pu);
			puMax = Math.max(puMax, pu);
			pvMin = Math.min(pvMin, pv);
			pvMax = Math.max(pvMax, pv);
		}
		return (puMax - puMin) * (pvMax - pvMin);
	}

	/** Area of the tight rectangle at orientation t, given fixed contacts A,B,C,D. */
	private static double f(double t, double A, double B, double C, double D) {
		double c = Math.cos(t), s = Math.sin(t);
		return (A * c + B * s) * (D * c - C * s);
	}
}

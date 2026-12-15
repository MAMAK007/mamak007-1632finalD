package main;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PackageCalculator {

	/** Smallest and largest tight-rectangle areas found. */
	public record MinMax(double minArea, double maxArea) {}

	/**
	 * Smallest and largest rectangles touching all four sides of the polygon,
	 * over every orientation. Only the convex hull matters (Step 1 of this
	 * file's reasoning is in the git history and class comments); the optimal
	 * orientation is always either at an "event angle" (a hull-edge direction
	 * or its perpendicular, where the extreme-contact vertices change) or at
	 * an interior stationary point of the area function between events, which
	 * is solved exactly with atan2. Trying only edge-flush boxes is enough
	 * for the MINIMUM but not the MAXIMUM (sample: max 200 at exactly 45 deg).
	 */
	public static MinMax calc(Polygon poly) {
		List<Polygon.Pt> hull = poly.convexHull();
		if (hull.isEmpty()) {
			return new MinMax(0, 0);
		}
		int n = hull.size();

		// Event angles in [0, PI): rectangles repeat every 180 degrees.
		List<Double> events = new ArrayList<>();
		events.add(0.0);
		for (int i = 0; i < n; i++) {
			Polygon.Pt a = hull.get(i);
			Polygon.Pt b = hull.get((i + 1) % n);
			if (b.x() == a.x() && b.y() == a.y()) {
				continue;
			}
			double t = Math.atan2(b.y() - a.y(), b.x() - a.x());
			if (t < 0) t += Math.PI;
			if (t >= Math.PI) t -= Math.PI;
			events.add(t);
			events.add((t + Math.PI / 2) % Math.PI);
		}
		Collections.sort(events);
		List<Double> uniq = new ArrayList<>();
		for (double t : events) {
			if (uniq.isEmpty() || t - uniq.get(uniq.size() - 1) > 1e-12) {
				uniq.add(t);
			}
		}

		// Direct measurement at every event angle.
		double bestMin = Double.MAX_VALUE;
		double bestMax = 0;
		for (double t : uniq) {
			double area = directArea(hull, t);
			bestMin = Math.min(bestMin, area);
			bestMax = Math.max(bestMax, area);
		}

		// Interior stationary points between consecutive events.
		List<Double> bounds = new ArrayList<>(uniq);
		bounds.add(uniq.get(0) + Math.PI);

		for (int k = 0; k + 1 < bounds.size(); k++) {
			double lo = bounds.get(k);
			double hi = bounds.get(k + 1);
			if (hi - lo < 1e-12) {
				continue;
			}

			double mid = (lo + hi) / 2;
			double cu = Math.cos(mid), su = Math.sin(mid);
			double puMin = Double.MAX_VALUE, puMax = -Double.MAX_VALUE;
			double pvMin = Double.MAX_VALUE, pvMax = -Double.MAX_VALUE;
			Polygon.Pt umin = null, umax = null, vmin = null, vmax = null;
			for (Polygon.Pt p : hull) {
				double pu = p.x() * cu + p.y() * su;      // projection on width axis u
				double pv = -p.x() * su + p.y() * cu;     // projection on height axis v
				if (pu < puMin) { puMin = pu; umin = p; }
				if (pu > puMax) { puMax = pu; umax = p; }
				if (pv < pvMin) { pvMin = pv; vmin = p; }
				if (pv > pvMax) { pvMax = pv; vmax = p; }
			}

			double A = umax.x() - umin.x();
			double B = umax.y() - umin.y();
			double C = vmax.x() - vmin.x();
			double D = vmax.y() - vmin.y();

			// f(t) = (A cos t + B sin t)(D cos t - C sin t);
			// f'(t) = (BD-AC) cos 2t - (AD+BC) sin 2t = 0
			double w = A * D + B * C;
			double e = B * D - A * C;
			if (Math.abs(w) < 1e-15 && Math.abs(e) < 1e-15) {
				continue;
			}

			double t0 = 0.5 * Math.atan2(e, w);
			for (int j = 0; j < 4; j++) {
				double t = t0 + j * Math.PI / 2;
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

	/** Tight-box area at exact angle t, by direct projection of all hull points. */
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

	/** Area at orientation t for fixed contacts A,B,C,D. */
	private static double f(double t, double A, double B, double C, double D) {
		double c = Math.cos(t), s = Math.sin(t);
		return (A * c + B * s) * (D * c - C * s);
	}
}

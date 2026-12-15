package main;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

class PolygonTest {

	@Test
	void squareHullKeepsFourCorners() {
		Polygon p = new Polygon();
		p.addPoint(0, 0);
		p.addPoint(10, 0);
		p.addPoint(10, 10);
		p.addPoint(0, 10);
		List<Polygon.Pt> hull = p.convexHull();
		assertEquals(4, hull.size());
	}

	@Test
	void collinearAndInteriorPointsAreDiscarded() {
		// Square with a mid-edge point and a center point: hull must stay 4 corners
		Polygon p = new Polygon();
		p.addPoint(0, 0);
		p.addPoint(5, 0);
		p.addPoint(10, 0);
		p.addPoint(10, 10);
		p.addPoint(5, 5);
		p.addPoint(0, 10);
		assertEquals(4, p.convexHull().size());
	}

	@Test
	void fewerThanThreePointsAreReturnedAsIs() {
		Polygon p = new Polygon();
		p.addPoint(1, 2);
		p.addPoint(3, 4);
		assertEquals(2, p.convexHull().size());
	}

	@Test
	void addPointAndgetPointsRoundTrip() {
		Polygon p = new Polygon();
		p.addPoint(-1.5, 2.5);
		p.addPoint(0, 0);
		List<Polygon.Pt> pts = p.getPoints();
		assertEquals(2, pts.size());
		assertEquals(new Polygon.Pt(-1.5, 2.5), pts.get(0));
		assertEquals(new Polygon.Pt(0, 0), pts.get(1));
	}
}

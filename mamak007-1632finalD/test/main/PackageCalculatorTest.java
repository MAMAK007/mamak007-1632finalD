package main;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PackageCalculatorTest {

	private static final double EPS = 1e-6;

	private static void assertMinMax(Polygon p, double expMin, double expMax) {
		PackageCalculator.MinMax r = PackageCalculator.calc(p);
		assertEquals(expMin, r.minArea(), EPS, "min area");
		assertEquals(expMax, r.maxArea(), EPS, "max area");
	}

	@Test
	void sampleTriangleFromProblemStatement() {
		// Expected output from the PDF: min 80.000, max 200.000
		Polygon p = new Polygon();
		p.addPoint(-3, 5);
		p.addPoint(7, 9);
		p.addPoint(17, 5);
		assertMinMax(p, 80.0, 200.0);
	}

	@Test
	void sampleSquareFromProblemStatement() {
		// Expected output from the PDF: min 100.000, max 200.000
		Polygon p = new Polygon();
		p.addPoint(10, 10);
		p.addPoint(10, 20);
		p.addPoint(20, 20);
		p.addPoint(20, 10);
		assertMinMax(p, 100.0, 200.0);
	}

	@Test
	void vertexOrderDoesNotMatter() {
		// Same triangle, clockwise order: results must be identical
		Polygon p = new Polygon();
		p.addPoint(-3, 5);
		p.addPoint(17, 5);
		p.addPoint(7, 9);
		assertMinMax(p, 80.0, 200.0);
	}

	@Test
	void concavePolygonUsesHullOnly() {
		// Dented square: the dent point must not shrink the boxes
		Polygon p = new Polygon();
		p.addPoint(0, 0);
		p.addPoint(10, 0);
		p.addPoint(10, 10);
		p.addPoint(6, 6);
		p.addPoint(0, 10);
		assertMinMax(p, 100.0, 200.0);
	}

	@Test
	void axisAlignedRectangleIsItsOwnMinBox() {
		// 30x10 rectangle: min 300; max is the 45-degree box: (30+10)^2 / 2 = 800
		Polygon p = new Polygon();
		p.addPoint(0, 0);
		p.addPoint(30, 0);
		p.addPoint(30, 10);
		p.addPoint(0, 10);
		assertMinMax(p, 300.0, 800.0);
	}

	@Test
	void degenerateEmptyPolygon() {
		// No points: must not crash
		PackageCalculator.MinMax r = PackageCalculator.calc(new Polygon());
		assertEquals(0.0, r.minArea(), EPS);
		assertEquals(0.0, r.maxArea(), EPS);
	}
}

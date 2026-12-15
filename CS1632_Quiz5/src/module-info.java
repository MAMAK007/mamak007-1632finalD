/**
 * CS1632_Quiz5 - Gifts Large and Small (ACM 2000 Problem D).
 */
module CS1632_Quiz5 {
	// JUnit 5 for the tests in the separate test source folder
	requires org.junit.jupiter.api;
	exports main;
	opens main; // allow JUnit reflective access to the package
}

package bank.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Basis path tests for calculateTransferFee: one test per basis path P1-P16 (V(G) = 16).
 * The path column lists CFG nodes (source lines). Derivation: docs/assignment2.md.
 * Expected fees: Assignment 2, "The business logic: fee requirements", Transfer.
 */
class TransferBasisPathTest {
	private static final double TOLERANCE = 1e-9;

	private final FeesCalculator calculator = new FeesCalculator();

	@ParameterizedTest(name = "{0} [{1}]")
	@CsvSource({
		"TC-T01, P1: 75-79-80-81-82-83-142-144, true, 50, 500, 500, 0.05",
		"TC-T02, P2: 75-79-110-111-112-113-142-144, false, 50, 500, 500, 0.10",
		"TC-T03, P3: 75-79-80-95-96-97-142-144, true, 200, 500, 500, 0.10",
		"TC-T04, P4: 75-79-80-81-88-89-142-144, true, 50, 2000, 500, 0.25",
		"TC-T05, P5: 75-79-80-81-82-85-142-144, true, 50, 500, 2000, 0.025",
		"TC-T06, P6: 75-79-80-81-88-91-142-144, true, 50, 2000, 2000, 0.125",
		"TC-T07, P7: 75-79-80-95-102-103-142-144, true, 200, 2000, 500, 0.50",
		"TC-T08, P8: 75-79-80-95-96-99-142-144, true, 200, 500, 2000, 0.05",
		"TC-T09, P9: 75-79-80-95-102-105-142-144, true, 200, 2000, 2000, 0.25",
		"TC-T10, P10: 75-79-110-125-126-127-142-144, false, 200, 500, 500, 0.20",
		"TC-T11, P11: 75-79-110-111-118-119-142-144, false, 50, 2000, 500, 0.50",
		"TC-T12, P12: 75-79-110-111-112-115-142-144, false, 50, 500, 2000, 0.05",
		"TC-T13, P13: 75-79-110-111-118-121-142-144, false, 50, 2000, 2000, 0.25",
		"TC-T14, P14: 75-79-110-125-132-133-142-144, false, 200, 2000, 500, 1.00",
		"TC-T15, P15: 75-79-110-125-126-129-142-144, false, 200, 500, 2000, 0.10",
		"TC-T16, P16: 75-79-110-125-132-135-142-144, false, 200, 2000, 2000, 0.50"
	})
	void basisPathTest(String id, String path, boolean student, double amount, double fromBalance,
			double toBalance, double expectedFee) {
		assertEquals(expectedFee,
				calculator.calculateTransferFee(amount, fromBalance, toBalance, student), TOLERANCE);
	}
}

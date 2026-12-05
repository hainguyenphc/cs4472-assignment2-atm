package bank.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * DU-path tests for interestPercentage in calculateDepositInterest: one test per DU-path,
 * from each definition to the use at line 70. Derivation: docs/assignment2.md.
 * Expected fees: Assignment 2, "The business logic: fee requirements", Deposit.
 */
class DepositDuPathTest {
	private static final double TOLERANCE = 1e-9;

	private final FeesCalculator calculator = new FeesCalculator();

	@ParameterizedTest(name = "{0} [{1}]")
	@CsvSource({
		"TC-D01, DU1: 42-70, true, 200, 2000, 2.00",
		"TC-D02, DU2: 44-70, true, 200, 500, 1.00",
		"TC-D03, DU3: 48-70, true, 50, 6000, 0.25",
		"TC-D04, DU4: 50-70, true, 50, 2000, 0.00",
		"TC-D05, DU5: 56-70, false, 1000, 6000, 10.00",
		"TC-D06, DU6: 58-70, false, 1000, 2000, 5.00",
		"TC-D07, DU7: 62-70, false, 200, 20000, 1.00",
		"TC-D08, DU8: 64-70, false, 200, 5000, 0.00"
	})
	void duPathTest(String id, String duPath, boolean student, double amount, double balance,
			double expectedFee) {
		assertEquals(expectedFee,
				calculator.calculateDepositInterest(amount, balance, student), TOLERANCE);
	}
}

package bank.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Calendar;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Statement coverage of the backward slice S(fee, 30) of calculateWithdrawalFee.
 * The slice column lists the slice statements each test executes. Derivation: docs/assignment2.md.
 * Expected fees: Assignment 2, "The business logic: fee requirements", Withdrawal.
 */
class WithdrawalSliceTest {
	private static final double TOLERANCE = 1e-9;

	private final FeesCalculator calculator = new FeesCalculator();

	static Stream<Arguments> sliceCases() {
		return Stream.of(
			Arguments.of("TC-W01", "6-10-12-13-28-30", true, 200, 500, Calendar.SATURDAY, 0.00),
			Arguments.of("TC-W02", "6-10-12-15-28-30", true, 200, 500, Calendar.MONDAY, 0.20),
			Arguments.of("TC-W03", "6-10-18-19-28-30", false, 200, 500, Calendar.MONDAY, 0.40),
			Arguments.of("TC-W04", "6-10-18-20-21-28-30", false, 200, 5000, Calendar.MONDAY, 0.20),
			Arguments.of("TC-W05", "6-10-18-20-23-28-30", false, 200, 20000, Calendar.MONDAY, 0.00)
		);
	}

	@ParameterizedTest(name = "{0} [slice {1}]")
	@MethodSource("sliceCases")
	void sliceStatementTest(String id, String slice, boolean student, double amount, double balance,
			int dayOfWeek, double expectedFee) {
		assertEquals(expectedFee,
				calculator.calculateWithdrawalFee(amount, balance, student, dayOfWeek), TOLERANCE);
	}
}

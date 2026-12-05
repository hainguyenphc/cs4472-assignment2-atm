package bank.transactions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import bank.db.DBHandler;
import bank.transactions.utils.AccountType;
import bank.transactions.utils.TransactionData;
import bank.transactions.utils.TransactionResult;
import bank.transactions.utils.TransactionType;
import bank.utils.FeesCalculator;

/**
 * Bonus: DU-path tests for faults outside FeesCalculator. They use the real FeesCalculator.
 * Only DBHandler is mocked, because its constructor opens the real database.
 */
class BankTransactionDataFlowTest {
	private static final double TOLERANCE = 1e-9;
	private static final String CARD = "4000000000000000";
	private static final String USER = "user";

	private DBHandler dbHandler;

	@BeforeEach
	void setUp() throws Exception {
		dbHandler = Mockito.mock(DBHandler.class);
		Mockito.when(dbHandler.getCardOwner(CARD)).thenReturn(USER);
		Mockito.when(dbHandler.isStudent(USER)).thenReturn(false);
	}

	// TC-B01: BankTransfer, DU-path 46-47-48-50-51 of newFromAmount.
	// The balance saved for the source account must be the one reported for it (assumption BA1).
	@Test
	void transferSavesSourceBalanceToSourceAccount() throws Exception {
		Mockito.when(dbHandler.getBalance(USER, AccountType.Chequing)).thenReturn(5000.0);
		Mockito.when(dbHandler.getBalance(USER, AccountType.Savings)).thenReturn(2000.0);

		TransactionResult result = new BankTransfer(new FeesCalculator(), dbHandler)
				.perform(new TransactionData(CARD, new char[0], TransactionType.Transfer,
						new AccountType[] {AccountType.Chequing, AccountType.Savings}, 200));

		assertEquals(result.getAccountBalances()[0], savedBalance(AccountType.Chequing), TOLERANCE);
	}

	// TC-B02: BankWithdrawal, DU-path 44-47-48-50 of amountRequired.
	// Spec, Withdrawal (and BA2): non-student, balance below $1,000. The fee is 0.2% of 200 = 0.40, so 500 - 200 - 0.40 is left.
	@Test
	void withdrawalChargesFeeToAccount() throws Exception {
		Mockito.when(dbHandler.getBalance(USER, AccountType.Chequing)).thenReturn(500.0);

		new BankWithdrawal(new FeesCalculator(), dbHandler)
				.perform(new TransactionData(CARD, new char[0], TransactionType.Withdrawal,
						new AccountType[] {AccountType.Chequing}, 200));

		assertEquals(299.60, savedBalance(AccountType.Chequing), TOLERANCE);
	}

	private double savedBalance(AccountType account) throws Exception {
		ArgumentCaptor<Double> balance = ArgumentCaptor.forClass(Double.class);
		Mockito.verify(dbHandler).setBalance(Mockito.eq(USER), Mockito.eq(account), balance.capture());
		return balance.getValue();
	}
}

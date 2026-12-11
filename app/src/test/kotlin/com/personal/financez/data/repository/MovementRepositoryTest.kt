package com.personal.financez.data.repository

import com.personal.financez.data.local.AccountDao
import com.personal.financez.data.local.AccountEntity
import com.personal.financez.data.local.AccountMovementDao
import com.personal.financez.data.local.AccountMovementEntity
import com.personal.financez.data.local.AccountMovementType
import com.personal.financez.data.local.AccountType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MovementRepositoryTest {

    @Test
    fun registerExpense_deducts_balance_to_positive_zero_and_negative() = runTest {
        val account = AccountEntity(
            id = "acc-1",
            name = "Ahorros",
            type = AccountType.CUENTA_BANCARIA,
            balance = 50_000_00L
        )
        val accountDao = TransactionalFakeAccountDao(listOf(account))
        val movementDao = FakeAccountMovementDao()
        val repository = DefaultMovementRepository(accountDao, movementDao)

        val first = repository.registerExpense(
            accountId = "acc-1",
            amountCents = 30_000_00L,
            concept = "  Mercado  ",
            timestamp = 1_000L,
            note = "   "
        )
        assertEquals(AccountMovementType.GASTO, first.type)
        assertEquals("Mercado", first.concept)
        assertNull(first.note)
        assertEquals(20_000_00L, accountDao.getById("acc-1")?.balance)

        repository.registerExpense(
            accountId = "acc-1",
            amountCents = 20_000_00L,
            concept = "Transporte",
            timestamp = 2_000L,
            note = "  Bus  "
        )
        assertEquals(0L, accountDao.getById("acc-1")?.balance)

        val third = repository.registerExpense(
            accountId = "acc-1",
            amountCents = 50_000_00L,
            concept = "Cena",
            timestamp = 3_000L,
            note = "  Con amigos "
        )
        assertEquals(-50_000_00L, accountDao.getById("acc-1")?.balance)
        assertEquals("Con amigos", third.note)
        assertEquals(3, movementDao.observeRecent().first().size)
    }

    @Test
    fun registerExpense_rolls_back_movement_and_balance_on_transaction_failure() = runTest {
        val account = AccountEntity(
            id = "acc-1",
            name = "Billetera",
            type = AccountType.EFECTIVO,
            balance = 100_000_00L
        )
        val accountDao = TransactionalFakeAccountDao(listOf(account), failOnUpdate = true)
        val movementDao = FakeAccountMovementDao()
        val repository = DefaultMovementRepository(
            accountDao = accountDao,
            accountMovementDao = movementDao,
            runInTransaction = { block ->
                val accountSnapshot = accountDao.snapshot()
                val movementSnapshot = movementDao.snapshot()
                try {
                    block()
                } catch (e: Throwable) {
                    accountDao.restore(accountSnapshot)
                    movementDao.restore(movementSnapshot)
                    throw e
                }
            }
        )

        var failed = false
        try {
            repository.registerExpense("acc-1", 10_000_00L, "Café", 1_000L)
        } catch (_: IllegalStateException) {
            failed = true
        }

        assertTrue(failed)
        assertEquals(100_000_00L, accountDao.getById("acc-1")?.balance)
        assertTrue(movementDao.observeRecent().first().isEmpty())
    }

    @Test
    fun registerExpense_rejects_missing_account_non_positive_amount_and_underflow() = runTest {
        val minAccount = AccountEntity(
            id = "acc-min",
            name = "Tope",
            type = AccountType.CUENTA_BANCARIA,
            balance = Long.MIN_VALUE + 50L
        )
        val accountDao = TransactionalFakeAccountDao(listOf(minAccount))
        val movementDao = FakeAccountMovementDao()
        val repository = DefaultMovementRepository(accountDao, movementDao)

        var missingThrown = false
        try {
            repository.registerExpense("unknown", 100L, "Test", 1_000L)
        } catch (_: IllegalStateException) {
            missingThrown = true
        }
        assertTrue(missingThrown)

        var zeroThrown = false
        try {
            repository.registerExpense("acc-min", 0L, "Test", 1_000L)
        } catch (_: IllegalArgumentException) {
            zeroThrown = true
        }
        assertTrue(zeroThrown)

        var overflowThrown = false
        try {
            repository.registerExpense("acc-min", 100L, "Exceso", 1_000L)
        } catch (_: BalanceOverflowException) {
            overflowThrown = true
        }
        assertTrue(overflowThrown)
        assertEquals(Long.MIN_VALUE + 50L, accountDao.getById("acc-min")?.balance)
        assertTrue(movementDao.observeRecent().first().isEmpty())
    }

    @Test
    fun registerIncome_adds_balance_from_negative_to_zero_and_positive() = runTest {
        val account = AccountEntity(
            id = "acc-1",
            name = "Ahorros",
            type = AccountType.CUENTA_BANCARIA,
            balance = -30_000_00L
        )
        val accountDao = TransactionalFakeAccountDao(listOf(account))
        val movementDao = FakeAccountMovementDao()
        val repository = DefaultMovementRepository(accountDao, movementDao)

        val first = repository.registerIncome(
            accountId = "acc-1",
            amountCents = 10_000_00L,
            concept = "  Reembolso  ",
            timestamp = 1_000L,
            note = "   "
        )
        assertEquals(AccountMovementType.INGRESO, first.type)
        assertEquals("acc-1", first.originAccountId)
        assertNull(first.destinationAccountId)
        assertEquals("Reembolso", first.concept)
        assertNull(first.note)
        assertEquals(-20_000_00L, accountDao.getById("acc-1")?.balance)

        repository.registerIncome(
            accountId = "acc-1",
            amountCents = 20_000_00L,
            concept = "Venta",
            timestamp = 2_000L,
            note = "  Cliente  "
        )
        assertEquals(0L, accountDao.getById("acc-1")?.balance)

        val third = repository.registerIncome(
            accountId = "acc-1",
            amountCents = 50_000_00L,
            concept = "Nómina",
            timestamp = 3_000L,
            note = "  Quincena "
        )
        assertEquals(50_000_00L, accountDao.getById("acc-1")?.balance)
        assertEquals("Quincena", third.note)

        repository.registerIncome(
            accountId = "acc-1",
            amountCents = 25_000_00L,
            concept = "Bono",
            timestamp = 4_000L
        )
        assertEquals(75_000_00L, accountDao.getById("acc-1")?.balance)
        assertEquals(4, movementDao.observeRecent().first().size)
    }

    @Test
    fun registerIncome_rolls_back_movement_and_balance_on_transaction_failure() = runTest {
        val account = AccountEntity(
            id = "acc-1",
            name = "Billetera",
            type = AccountType.EFECTIVO,
            balance = 100_000_00L
        )
        val accountDao = TransactionalFakeAccountDao(listOf(account), failOnUpdate = true)
        val movementDao = FakeAccountMovementDao()
        val repository = DefaultMovementRepository(
            accountDao = accountDao,
            accountMovementDao = movementDao,
            runInTransaction = { block ->
                val accountSnapshot = accountDao.snapshot()
                val movementSnapshot = movementDao.snapshot()
                try {
                    block()
                } catch (e: Throwable) {
                    accountDao.restore(accountSnapshot)
                    movementDao.restore(movementSnapshot)
                    throw e
                }
            }
        )

        var failed = false
        try {
            repository.registerIncome("acc-1", 10_000_00L, "Venta", 1_000L)
        } catch (_: IllegalStateException) {
            failed = true
        }

        assertTrue(failed)
        assertEquals(100_000_00L, accountDao.getById("acc-1")?.balance)
        assertTrue(movementDao.observeRecent().first().isEmpty())
    }

    @Test
    fun registerIncome_rejects_missing_account_non_positive_amount_blank_concept_and_overflow() = runTest {
        val maxAccount = AccountEntity(
            id = "acc-max",
            name = "Tope",
            type = AccountType.CUENTA_BANCARIA,
            balance = Long.MAX_VALUE - 50L
        )
        val accountDao = TransactionalFakeAccountDao(listOf(maxAccount))
        val movementDao = FakeAccountMovementDao()
        val repository = DefaultMovementRepository(accountDao, movementDao)

        var missingThrown = false
        try {
            repository.registerIncome("unknown", 100L, "Test", 1_000L)
        } catch (_: IllegalStateException) {
            missingThrown = true
        }
        assertTrue(missingThrown)

        var zeroThrown = false
        try {
            repository.registerIncome("acc-max", 0L, "Test", 1_000L)
        } catch (_: IllegalArgumentException) {
            zeroThrown = true
        }
        assertTrue(zeroThrown)

        var negativeThrown = false
        try {
            repository.registerIncome("acc-max", -100L, "Test", 1_000L)
        } catch (_: IllegalArgumentException) {
            negativeThrown = true
        }
        assertTrue(negativeThrown)

        var blankConceptThrown = false
        try {
            repository.registerIncome("acc-max", 10L, "   ", 1_000L)
        } catch (_: IllegalArgumentException) {
            blankConceptThrown = true
        }
        assertTrue(blankConceptThrown)

        var overflowThrown = false
        try {
            repository.registerIncome("acc-max", 100L, "Exceso", 1_000L)
        } catch (_: BalanceOverflowException) {
            overflowThrown = true
        }
        assertTrue(overflowThrown)
        assertEquals(Long.MAX_VALUE - 50L, accountDao.getById("acc-max")?.balance)
        assertTrue(movementDao.observeRecent().first().isEmpty())
    }
}

private class TransactionalFakeAccountDao(
    initial: List<AccountEntity>,
    private val failOnUpdate: Boolean = false
) : AccountDao {
    private val data = MutableStateFlow(initial)

    fun snapshot(): List<AccountEntity> = data.value
    fun restore(snapshot: List<AccountEntity>) {
        data.value = snapshot
    }

    override fun observeAll(): Flow<List<AccountEntity>> = data
    override suspend fun getById(id: String): AccountEntity? = data.value.find { it.id == id }
    override fun observeById(id: String): Flow<AccountEntity?> = data.map { list -> list.find { it.id == id } }
    override suspend fun insert(account: AccountEntity) {
        data.value = data.value.filterNot { it.id == account.id } + account
    }
    override suspend fun insertAll(accounts: List<AccountEntity>) {
        val map = data.value.associateBy { it.id }.toMutableMap()
        accounts.forEach { map[it.id] = it }
        data.value = map.values.toList()
    }
    override suspend fun update(account: AccountEntity) {
        if (failOnUpdate) throw IllegalStateException("Fallo simulado de escritura")
        insert(account)
    }
    override suspend fun delete(account: AccountEntity) {
        data.value = data.value.filterNot { it.id == account.id }
    }
}

private class FakeAccountMovementDao : AccountMovementDao {
    private val data = MutableStateFlow<List<AccountMovementEntity>>(emptyList())

    fun snapshot(): List<AccountMovementEntity> = data.value
    fun restore(snapshot: List<AccountMovementEntity>) {
        data.value = snapshot
    }

    override fun observeRecent(limit: Int): Flow<List<AccountMovementEntity>> = data.map { it.take(limit) }
    override fun observeBetween(startTime: Long, endTime: Long): Flow<List<AccountMovementEntity>> =
        data.map { list -> list.filter { it.timestamp in startTime..endTime }.sortedByDescending { it.timestamp } }
    override fun observeTotalCount(): Flow<Int> = data.map { it.size }
    override fun observeByAccount(accountId: String): Flow<List<AccountMovementEntity>> =
        data.map { list -> list.filter { it.originAccountId == accountId || it.destinationAccountId == accountId } }
    override suspend fun insert(movement: AccountMovementEntity) {
        data.value = listOf(movement) + data.value
    }
    override suspend fun delete(movement: AccountMovementEntity) {
        data.value = data.value.filterNot { it.id == movement.id }
    }
}

class MovementRepositoryObservationTest {

    @Test
    fun observeMovementsBetween_and_observeTotalMovementCount_reflect_range_and_total() = runTest {
        val account = AccountEntity(
            id = "acc-1",
            name = "Ahorros",
            type = AccountType.CUENTA_BANCARIA,
            balance = 500_000_00L
        )
        val accountDao = TransactionalFakeAccountDao(listOf(account))
        val movementDao = FakeAccountMovementDao()
        val repository = DefaultMovementRepository(accountDao, movementDao)

        repository.registerIncome("acc-1", 100_000_00L, "Nómina", 1_000L)
        repository.registerExpense("acc-1", 25_000_00L, "Almuerzo", 2_000L)
        repository.registerExpense("acc-1", 15_000_00L, "Café", 5_000L)

        assertEquals(3, repository.observeTotalMovementCount().first())
        val filtered = repository.observeMovementsBetween(1_500L, 3_000L).first()
        assertEquals(1, filtered.size)
        assertEquals("Almuerzo", filtered.first().concept)
    }
}

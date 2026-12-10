package com.personal.financez.data.repository

import com.personal.financez.data.local.AccountDao
import com.personal.financez.data.local.AccountEntity
import com.personal.financez.data.local.FinancialInstitutionEntity
import com.personal.financez.data.local.InstitutionDao
import com.personal.financez.data.local.AccountType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountRepositoryTest {

    @Test
    fun load_institutions_from_assets_seeds_reference_institutions() = runTest {
        val fakeDao = FakeInstitutionDao()
        val repository = DefaultAccountRepository(
            institutionDao = fakeDao,
            accountDao = FakeAccountDao(),
            institutionJsonProvider = {
                """
                [
                    {"id": "bancolombia", "name": "Bancolombia"},
                    {"id": "nu", "name": "Nu"},
                    {"id": "davivienda", "name": "Davivienda"},
                    {"id": "nequi", "name": "Nequi"},
                    {"id": "lulo", "name": "Lulo Bank"}
                ]
                """.trimIndent()
            }
        )

        repository.seedInstitutionsIfEmpty()

        val institutions = repository.observeInstitutions().first()
        assertEquals(5, institutions.size)
        val names = institutions.map { it.name }.toSet()
        assertTrue(names.containsAll(listOf("Bancolombia", "Nu", "Davivienda", "Nequi", "Lulo Bank")))
    }

    @Test
    fun create_bank_account_persists_institution_balance_and_financial_attributes() = runTest {
        val repository = DefaultAccountRepository(
            institutionDao = FakeInstitutionDao(),
            accountDao = FakeAccountDao()
        )

        val account = AccountEntity(
            id = "acc-bank-1",
            name = "Ahorros Nu",
            type = AccountType.CUENTA_BANCARIA,
            institutionId = "nu",
            balance = 1_500_000_00L,
            currency = "COP",
            isGmfExempt = true,
            annualEffectiveRate = 13.0
        )

        repository.createAccount(account)

        val stored = repository.getAccountById("acc-bank-1")
        assertNotNull(stored)
        assertEquals("Ahorros Nu", stored?.name)
        assertEquals(AccountType.CUENTA_BANCARIA, stored?.type)
        assertEquals("nu", stored?.institutionId)
        assertEquals(1_500_000_00L, stored?.balance)
        assertEquals("COP", stored?.currency)
        assertEquals(true, stored?.isGmfExempt)
        assertEquals(13.0, stored?.annualEffectiveRate)
    }

    @Test
    fun create_cash_account_persists_without_requiring_institution() = runTest {
        val repository = DefaultAccountRepository(
            institutionDao = FakeInstitutionDao(),
            accountDao = FakeAccountDao()
        )

        val account = AccountEntity(
            id = "acc-cash-1",
            name = "Billetera Efectivo",
            type = AccountType.EFECTIVO,
            institutionId = null,
            balance = 250_000_00L,
            currency = "COP"
        )

        repository.createAccount(account)

        val stored = repository.getAccountById("acc-cash-1")
        assertNotNull(stored)
        assertEquals("Billetera Efectivo", stored?.name)
        assertEquals(AccountType.EFECTIVO, stored?.type)
        assertEquals(null, stored?.institutionId)
        assertEquals(250_000_00L, stored?.balance)
    }

    @Test
    fun create_bank_account_without_institution_persists_successfully() = runTest {
        val repository = DefaultAccountRepository(
            institutionDao = FakeInstitutionDao(),
            accountDao = FakeAccountDao()
        )

        val bankAccountWithoutInstitution = AccountEntity(
            id = "acc-bank-no-inst",
            name = "Cuenta Bancaria General",
            type = AccountType.CUENTA_BANCARIA,
            institutionId = null,
            balance = 100_000_00L
        )

        repository.createAccount(bankAccountWithoutInstitution)

        val stored = repository.getAccountById("acc-bank-no-inst")
        assertNotNull(stored)
        assertEquals("Cuenta Bancaria General", stored?.name)
        assertEquals(AccountType.CUENTA_BANCARIA, stored?.type)
        assertEquals(null, stored?.institutionId)
        assertEquals(100_000_00L, stored?.balance)
    }

    @Test
    fun calculate_consolidated_net_worth_sums_only_matching_currency_balances() = runTest {
        val repository = DefaultAccountRepository(
            institutionDao = FakeInstitutionDao(),
            accountDao = FakeAccountDao()
        )

        val acc1 = AccountEntity(
            id = "acc-1",
            name = "Bancolombia",
            type = AccountType.CUENTA_BANCARIA,
            institutionId = "bancolombia",
            balance = 1_500_000_00L,
            currency = "COP"
        )
        val acc2 = AccountEntity(
            id = "acc-2",
            name = "Efectivo",
            type = AccountType.EFECTIVO,
            balance = 250_000_00L,
            currency = "COP"
        )
        val accForeign = AccountEntity(
            id = "acc-3",
            name = "Cuenta USD",
            type = AccountType.CUENTA_BANCARIA,
            balance = 500_00L,
            currency = "USD"
        )

        repository.createAccount(acc1)
        repository.createAccount(acc2)
        repository.createAccount(accForeign)

        val totalCop = repository.observeConsolidatedNetWorth("COP").first()
        assertEquals(1_750_000_00L, totalCop)
    }

    @Test
    fun observeConsolidatedNetWorth_saturates_at_long_max_without_negative_overflow() = runTest {
        val repository = DefaultAccountRepository(
            institutionDao = FakeInstitutionDao(),
            accountDao = FakeAccountDao()
        )
        val large1 = AccountEntity(
            id = "large-1",
            name = "Cuenta Grande 1",
            type = AccountType.CUENTA_BANCARIA,
            balance = 50_000_000_000_000_000_00L,
            currency = "COP"
        )
        val large2 = AccountEntity(
            id = "large-2",
            name = "Cuenta Grande 2",
            type = AccountType.EFECTIVO,
            balance = 50_000_000_000_000_000_00L,
            currency = "COP"
        )

        repository.createAccount(large1)
        repository.createAccount(large2)

        val totalCop = repository.observeConsolidatedNetWorth("COP").first()
        assertEquals(Long.MAX_VALUE, totalCop)
    }
}

class FakeInstitutionDao : InstitutionDao {
    private val data = MutableStateFlow<List<FinancialInstitutionEntity>>(emptyList())

    override fun observeAll(): Flow<List<FinancialInstitutionEntity>> = data

    override suspend fun getById(id: String): FinancialInstitutionEntity? {
        return data.value.find { it.id == id }
    }

    override suspend fun insert(institution: FinancialInstitutionEntity) {
        data.value = data.value.filterNot { it.id == institution.id } + institution
    }

    override suspend fun insertAll(institutions: List<FinancialInstitutionEntity>) {
        val map = data.value.associateBy { it.id }.toMutableMap()
        institutions.forEach { map[it.id] = it }
        data.value = map.values.toList()
    }

    override suspend fun update(institution: FinancialInstitutionEntity) {
        insert(institution)
    }

    override suspend fun delete(institution: FinancialInstitutionEntity) {
        data.value = data.value.filterNot { it.id == institution.id }
    }
}

class FakeAccountDao : AccountDao {
    private val data = MutableStateFlow<List<AccountEntity>>(emptyList())

    override fun observeAll(): Flow<List<AccountEntity>> = data

    override suspend fun getById(id: String): AccountEntity? {
        return data.value.find { it.id == id }
    }

    override fun observeById(id: String): Flow<AccountEntity?> {
        return data.map { list -> list.find { it.id == id } }
    }

    override suspend fun insert(account: AccountEntity) {
        data.value = data.value.filterNot { it.id == account.id } + account
    }

    override suspend fun insertAll(accounts: List<AccountEntity>) {
        val map = data.value.associateBy { it.id }.toMutableMap()
        accounts.forEach { map[it.id] = it }
        data.value = map.values.toList()
    }

    override suspend fun update(account: AccountEntity) {
        insert(account)
    }

    override suspend fun delete(account: AccountEntity) {
        data.value = data.value.filterNot { it.id == account.id }
    }
}

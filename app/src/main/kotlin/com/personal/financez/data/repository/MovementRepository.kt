package com.personal.financez.data.repository

import com.personal.financez.data.local.AccountDao
import com.personal.financez.data.local.AccountMovementDao
import com.personal.financez.data.local.AccountMovementEntity
import com.personal.financez.data.local.AccountMovementType
import kotlinx.coroutines.flow.Flow
import java.math.BigInteger

class BalanceOverflowException(message: String) : IllegalStateException(message)

interface MovementRepository {
    suspend fun registerExpense(
        accountId: String,
        amountCents: Long,
        concept: String,
        timestamp: Long,
        note: String? = null
    ): AccountMovementEntity

    suspend fun registerIncome(
        accountId: String,
        amountCents: Long,
        concept: String,
        timestamp: Long,
        note: String? = null
    ): AccountMovementEntity

    fun observeMovementsBetween(startTime: Long, endTime: Long): Flow<List<AccountMovementEntity>>

    fun observeTotalMovementCount(): Flow<Int>
}

class DefaultMovementRepository(
    private val accountDao: AccountDao,
    private val accountMovementDao: AccountMovementDao,
    private val runInTransaction: suspend (suspend () -> Unit) -> Unit = { block -> block() }
) : MovementRepository {

    override suspend fun registerExpense(
        accountId: String,
        amountCents: Long,
        concept: String,
        timestamp: Long,
        note: String?
    ): AccountMovementEntity {
        require(amountCents > 0L) { "El monto del gasto debe ser mayor a cero" }
        val trimmedConcept = concept.trim()
        require(trimmedConcept.isNotEmpty()) { "El concepto del gasto es obligatorio" }
        val normalizedNote = note?.trim()?.takeIf { it.isNotEmpty() }

        lateinit var createdMovement: AccountMovementEntity

        runInTransaction {
            val account = accountDao.getById(accountId)
                ?: throw IllegalStateException("La cuenta seleccionada no existe")

            val newBalanceBig = BigInteger.valueOf(account.balance)
                .subtract(BigInteger.valueOf(amountCents))

            if (newBalanceBig < BigInteger.valueOf(Long.MIN_VALUE)) {
                throw BalanceOverflowException("El saldo resultante excede el límite mínimo permitido")
            }

            val movement = AccountMovementEntity(
                type = AccountMovementType.GASTO,
                amount = amountCents,
                originAccountId = account.id,
                destinationAccountId = null,
                yieldBoxId = null,
                categoryId = null,
                exchangeRate = null,
                timestamp = timestamp,
                concept = trimmedConcept,
                note = normalizedNote
            )

            accountMovementDao.insert(movement)
            accountDao.update(account.copy(balance = newBalanceBig.toLong()))
            createdMovement = movement
        }

        return createdMovement
    }

    override suspend fun registerIncome(
        accountId: String,
        amountCents: Long,
        concept: String,
        timestamp: Long,
        note: String?
    ): AccountMovementEntity {
        require(amountCents > 0L) { "El monto del ingreso debe ser mayor a cero" }
        val trimmedConcept = concept.trim()
        require(trimmedConcept.isNotEmpty()) { "El concepto del ingreso es obligatorio" }
        val normalizedNote = note?.trim()?.takeIf { it.isNotEmpty() }

        lateinit var createdMovement: AccountMovementEntity

        runInTransaction {
            val account = accountDao.getById(accountId)
                ?: throw IllegalStateException("La cuenta seleccionada no existe")

            val newBalanceBig = BigInteger.valueOf(account.balance)
                .add(BigInteger.valueOf(amountCents))

            if (newBalanceBig > BigInteger.valueOf(Long.MAX_VALUE)) {
                throw BalanceOverflowException("El saldo resultante excede el límite máximo permitido")
            }

            val movement = AccountMovementEntity(
                type = AccountMovementType.INGRESO,
                amount = amountCents,
                originAccountId = account.id,
                destinationAccountId = null,
                yieldBoxId = null,
                categoryId = null,
                exchangeRate = null,
                timestamp = timestamp,
                concept = trimmedConcept,
                note = normalizedNote
            )

            accountMovementDao.insert(movement)
            accountDao.update(account.copy(balance = newBalanceBig.toLong()))
            createdMovement = movement
        }

        return createdMovement
    }

    override fun observeMovementsBetween(
        startTime: Long,
        endTime: Long
    ): Flow<List<AccountMovementEntity>> {
        return accountMovementDao.observeBetween(startTime = startTime, endTime = endTime)
    }

    override fun observeTotalMovementCount(): Flow<Int> {
        return accountMovementDao.observeTotalCount()
    }
}

package com.example.myapplication.data

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    val standardPrice: Int,
    val highSeasonPrice: Int? = null,
    val lowSeasonPrice: Int? = null,
    val durationMinutes: Int,
    val isActive: Boolean = true,
    val displayOrder: Int = 0,
    val description: String? = null,
)

@Entity(tableName = "staff_members")
data class StaffMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val role: String = "Therapist",
    val payoutPercent: Int = 50,
    val isActive: Boolean = true,
    val startDateMillis: Long = System.currentTimeMillis(),
    val notes: String? = null,
)

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateTimeMillis: Long = System.currentTimeMillis(),
    val serviceId: Int,
    val staffId: Int,
    val listedPrice: Int,
    val finalPrice: Int,
    val discountAmount: Int = 0,
    val therapistShareAmount: Int,
    val houseShareAmount: Int,
    val paymentMethod: String = "Cash",
    val customerType: String? = null,
    val seasonTag: String,
    val note: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateTimeMillis: Long = System.currentTimeMillis(),
    val category: String,
    val amount: Int,
    val paymentMethod: String = "Cash",
    val recurringFlag: Boolean = false,
    val note: String? = null,
    val seasonTag: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "season_config")
data class SeasonConfigEntity(
    @PrimaryKey val monthNumber: Int,
    val seasonTag: String,
)

data class SaleRecord(
    @Embedded val sale: SaleEntity,
    @ColumnInfo(name = "serviceName") val serviceName: String,
    @ColumnInfo(name = "staffName") val staffName: String,
)

@Dao
interface ServiceDao {
    @Query("SELECT * FROM services WHERE isActive = 1 ORDER BY displayOrder ASC, name ASC")
    fun observeActiveServices(): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services ORDER BY displayOrder ASC, name ASC")
    fun observeAllServices(): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): ServiceEntity?

    @Query("SELECT COUNT(*) FROM services")
    suspend fun count(): Int

    @Query("UPDATE services SET standardPrice = :newPrice WHERE id = :serviceId")
    suspend fun updateStandardPrice(serviceId: Int, newPrice: Int)

    @Query("UPDATE services SET isActive = 0 WHERE id = :serviceId")
    suspend fun deactivateById(serviceId: Int)

    @Query("SELECT COALESCE(MAX(displayOrder), 0) FROM services")
    suspend fun maxDisplayOrder(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ServiceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ServiceEntity>)
}

@Dao
interface StaffDao {
    @Query("SELECT * FROM staff_members WHERE isActive = 1 ORDER BY name ASC")
    fun observeActiveStaff(): Flow<List<StaffMemberEntity>>

    @Query("SELECT * FROM staff_members ORDER BY name ASC")
    fun observeAllStaff(): Flow<List<StaffMemberEntity>>

    @Query("SELECT * FROM staff_members WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): StaffMemberEntity?

    @Query("SELECT COUNT(*) FROM staff_members")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<StaffMemberEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: StaffMemberEntity)

    @Update
    suspend fun update(item: StaffMemberEntity)

    @Query("UPDATE staff_members SET isActive = 0 WHERE id = :staffId")
    suspend fun deactivateById(staffId: Int)
}

@Dao
interface SaleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SaleEntity): Long

    @Query("SELECT * FROM sales WHERE dateTimeMillis BETWEEN :start AND :end ORDER BY dateTimeMillis DESC")
    fun observeSalesBetween(start: Long, end: Long): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales ORDER BY dateTimeMillis DESC")
    fun observeAllSales(): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales ORDER BY dateTimeMillis DESC")
    suspend fun getAllSalesOnce(): List<SaleEntity>

    @Query("DELETE FROM sales")
    suspend fun deleteAllSales()

    @Query(
        """
        SELECT sales.*, services.name AS serviceName, staff_members.name AS staffName
        FROM sales
        INNER JOIN services ON services.id = sales.serviceId
        INNER JOIN staff_members ON staff_members.id = sales.staffId
        WHERE sales.dateTimeMillis BETWEEN :start AND :end
        ORDER BY sales.dateTimeMillis DESC
        """
    )
    fun observeSaleRecordsBetween(start: Long, end: Long): Flow<List<SaleRecord>>

    @Query(
        """
        SELECT sales.*, services.name AS serviceName, staff_members.name AS staffName
        FROM sales
        INNER JOIN services ON services.id = sales.serviceId
        INNER JOIN staff_members ON staff_members.id = sales.staffId
        ORDER BY sales.dateTimeMillis DESC
        """
    )
    fun observeAllSaleRecords(): Flow<List<SaleRecord>>

    @Query(
        """
        SELECT sales.*, services.name AS serviceName, staff_members.name AS staffName
        FROM sales
        INNER JOIN services ON services.id = sales.serviceId
        INNER JOIN staff_members ON staff_members.id = sales.staffId
        ORDER BY sales.dateTimeMillis DESC
        """
    )
    suspend fun getAllSaleRecordsOnce(): List<SaleRecord>
}

@Dao
interface ExpenseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ExpenseEntity): Long

    @Query("SELECT * FROM expenses WHERE dateTimeMillis BETWEEN :start AND :end ORDER BY dateTimeMillis DESC")
    fun observeExpensesBetween(start: Long, end: Long): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY dateTimeMillis DESC")
    fun observeAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY dateTimeMillis DESC")
    suspend fun getAllExpensesOnce(): List<ExpenseEntity>

    @Query("DELETE FROM expenses")
    suspend fun deleteAllExpenses()
}

@Dao
interface SeasonConfigDao {
    @Query("SELECT * FROM season_config ORDER BY monthNumber ASC")
    fun observeAll(): Flow<List<SeasonConfigEntity>>

    @Query("SELECT seasonTag FROM season_config WHERE monthNumber = :monthNumber LIMIT 1")
    suspend fun seasonForMonth(monthNumber: Int): String?

    @Query("SELECT COUNT(*) FROM season_config")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SeasonConfigEntity>)

    @Update
    suspend fun update(item: SeasonConfigEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: SeasonConfigEntity)
}

@Database(
    entities = [
        ServiceEntity::class,
        StaffMemberEntity::class,
        SaleEntity::class,
        ExpenseEntity::class,
        SeasonConfigEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun serviceDao(): ServiceDao
    abstract fun staffDao(): StaffDao
    abstract fun saleDao(): SaleDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun seasonConfigDao(): SeasonConfigDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ts_massage_tracker.db",
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
        }
    }
}

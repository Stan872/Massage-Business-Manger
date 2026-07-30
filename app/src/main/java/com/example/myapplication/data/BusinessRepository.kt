package com.example.myapplication.data

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.Flow

class BusinessRepository(
    private val db: AppDatabase,
) {
    private val services = db.serviceDao()
    private val staff = db.staffDao()
    private val sales = db.saleDao()
    private val expenses = db.expenseDao()
    private val seasons = db.seasonConfigDao()

    fun observeActiveServices(): Flow<List<ServiceEntity>> = services.observeActiveServices()

    fun observeAllServices(): Flow<List<ServiceEntity>> = services.observeAllServices()

    fun observeActiveStaff(): Flow<List<StaffMemberEntity>> = staff.observeActiveStaff()

    fun observeAllStaff(): Flow<List<StaffMemberEntity>> = staff.observeAllStaff()

    fun observeSeasons(): Flow<List<SeasonConfigEntity>> = seasons.observeAll()

    fun observeSalesBetween(start: Long, end: Long): Flow<List<SaleEntity>> =
        sales.observeSalesBetween(start, end)

    fun observeSaleRecordsBetween(start: Long, end: Long): Flow<List<SaleRecord>> =
        sales.observeSaleRecordsBetween(start, end)

    fun observeAllSaleRecords(): Flow<List<SaleRecord>> = sales.observeAllSaleRecords()

    fun observeAllSales(): Flow<List<SaleEntity>> = sales.observeAllSales()

    fun observeExpensesBetween(start: Long, end: Long): Flow<List<ExpenseEntity>> =
        expenses.observeExpensesBetween(start, end)

    fun observeAllExpenses(): Flow<List<ExpenseEntity>> = expenses.observeAllExpenses()

    suspend fun seedDefaultsIfNeeded() {
        if (services.count() == 0) {
            services.insertAll(defaultServices())
        }
        if (staff.count() == 0) {
            staff.insertAll(defaultStaff())
        }
        if (seasons.count() == 0) {
            seasons.insertAll(defaultSeasons())
        }
    }

    suspend fun addSale(
        serviceId: Int,
        staffId: Int,
        enteredPrice: Int?,
        discountAmount: Int,
        paymentMethod: String,
        customerType: String?,
        note: String?,
        dateTimeMillis: Long = System.currentTimeMillis(),
    ): Boolean {
        val service = services.getById(serviceId) ?: return false
        val staffMember = staff.getById(staffId) ?: return false

        val listedPrice = service.standardPrice
        val priceBeforeDiscount = (enteredPrice ?: listedPrice).coerceAtLeast(0)
        val safeDiscount = discountAmount.coerceAtLeast(0)
        val finalPrice = (priceBeforeDiscount - safeDiscount).coerceAtLeast(0)
        val payoutPercent = staffMember.payoutPercent.coerceIn(0, 100)
        val therapistShareAmount = (finalPrice * payoutPercent) / 100
        val houseShareAmount = finalPrice - therapistShareAmount

        sales.insert(
            SaleEntity(
                dateTimeMillis = dateTimeMillis,
                serviceId = service.id,
                staffId = staffMember.id,
                listedPrice = listedPrice,
                finalPrice = finalPrice,
                discountAmount = safeDiscount,
                therapistShareAmount = therapistShareAmount,
                houseShareAmount = houseShareAmount,
                paymentMethod = paymentMethod.ifBlank { "Cash" },
                customerType = customerType?.trim()?.ifBlank { null },
                seasonTag = seasonTagFor(dateTimeMillis),
                note = note?.trim()?.ifBlank { null },
            )
        )
        return true
    }

    suspend fun addExpense(
        amount: Int,
        category: String,
        paymentMethod: String,
        recurring: Boolean,
        note: String?,
        dateTimeMillis: Long = System.currentTimeMillis(),
    ) {
        expenses.insert(
            ExpenseEntity(
                dateTimeMillis = dateTimeMillis,
                category = category.ifBlank { "Miscellaneous" },
                amount = amount.coerceAtLeast(0),
                paymentMethod = paymentMethod.ifBlank { "Cash" },
                recurringFlag = recurring,
                note = note?.trim()?.ifBlank { null },
                seasonTag = seasonTagFor(dateTimeMillis),
            )
        )
    }

    suspend fun addStaff(
        name: String,
        payoutPercent: Int,
        role: String,
        notes: String?,
    ) {
        staff.insert(
            StaffMemberEntity(
                name = name.trim(),
                payoutPercent = payoutPercent.coerceIn(0, 100),
                role = role.ifBlank { "Therapist" },
                notes = notes?.trim()?.ifBlank { null },
            )
        )
    }

    suspend fun updateStaff(
        staffId: Int,
        name: String,
        payoutPercent: Int,
        role: String,
        notes: String?,
    ): Boolean {
        val existing = staff.getById(staffId) ?: return false
        staff.update(
            existing.copy(
                name = name.trim(),
                payoutPercent = payoutPercent.coerceIn(0, 100),
                role = role.ifBlank { "Therapist" },
                notes = notes?.trim()?.ifBlank { null },
            )
        )
        return true
    }

    suspend fun deactivateStaff(staffId: Int) {
        staff.deactivateById(staffId)
    }

    suspend fun updateServiceRate(serviceId: Int, newPrice: Int) {
        services.updateStandardPrice(serviceId = serviceId, newPrice = newPrice.coerceAtLeast(0))
    }

    suspend fun addService(
        name: String,
        price: Int,
        category: String,
        durationMinutes: Int,
    ) {
        services.insert(
            ServiceEntity(
                name = name.trim(),
                category = category.ifBlank { "General" },
                standardPrice = price.coerceAtLeast(0),
                durationMinutes = durationMinutes.coerceAtLeast(0),
                displayOrder = services.maxDisplayOrder() + 1,
            )
        )
    }

    suspend fun deactivateService(serviceId: Int) {
        services.deactivateById(serviceId)
    }

    suspend fun resetAllSales() {
        sales.deleteAllSales()
    }

    suspend fun resetAllExpenses() {
        expenses.deleteAllExpenses()
    }

    suspend fun updateSeasonTag(monthNumber: Int, tag: String) {
        seasons.upsert(SeasonConfigEntity(monthNumber = monthNumber, seasonTag = tag))
    }

    suspend fun exportCsv(context: Context): File {
        return writeCsv(
            context = context,
            fileNamePrefix = "mbm_export_all",
            saleRecords = sales.getAllSaleRecordsOnce(),
            expenseRows = expenses.getAllExpensesOnce(),
        )
    }

    suspend fun exportRangeCsv(context: Context, start: Long, end: Long, rangeName: String): File {
        val saleRecords = sales.getAllSaleRecordsOnce().filter { it.sale.dateTimeMillis in start..end }
        val expenseRows = expenses.getAllExpensesOnce().filter { it.dateTimeMillis in start..end }
        return writeCsv(
            context = context,
            fileNamePrefix = "mbm_report_$rangeName",
            saleRecords = saleRecords,
            expenseRows = expenseRows,
        )
    }

    private fun writeCsv(
        context: Context,
        fileNamePrefix: String,
        saleRecords: List<SaleRecord>,
        expenseRows: List<ExpenseEntity>,
    ): File {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val outputDir = context.getExternalFilesDir(null) ?: context.filesDir
        val file = File(outputDir, "${fileNamePrefix}_$timestamp.csv")
        val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

        val csv = buildString {
            appendLine("Section,DateTime,Type,Service,Staff,Category,Amount,Discount,TherapistShare,HouseShare,PaymentMethod,Season,Note")
            saleRecords.forEach { item ->
                appendLine(
                    listOf(
                        "Sales",
                        timeFormat.format(Date(item.sale.dateTimeMillis)),
                        "Sale",
                        item.serviceName.csvSafe(),
                        item.staffName.csvSafe(),
                        "",
                        item.sale.finalPrice,
                        item.sale.discountAmount,
                        item.sale.therapistShareAmount,
                        item.sale.houseShareAmount,
                        item.sale.paymentMethod.csvSafe(),
                        item.sale.seasonTag.csvSafe(),
                        (item.sale.note ?: "").csvSafe(),
                    ).joinToString(",")
                )
            }
            expenseRows.forEach { item ->
                appendLine(
                    listOf(
                        "Expenses",
                        timeFormat.format(Date(item.dateTimeMillis)),
                        "Expense",
                        "",
                        "",
                        item.category.csvSafe(),
                        item.amount,
                        "",
                        "",
                        "",
                        item.paymentMethod.csvSafe(),
                        item.seasonTag.csvSafe(),
                        (item.note ?: "").csvSafe(),
                    ).joinToString(",")
                )
            }
        }

        file.writeText(csv)
        return file
    }

    private suspend fun seasonTagFor(timestamp: Long): String {
        val monthNumber = java.time.Instant.ofEpochMilli(timestamp)
            .atZone(java.time.ZoneId.systemDefault())
            .monthValue
        return seasons.seasonForMonth(monthNumber) ?: "High"
    }

    private fun defaultServices(): List<ServiceEntity> {
        return listOf(
            ServiceEntity(name = "Traditional Thai Massage", category = "Traditional", standardPrice = 400, durationMinutes = 60, displayOrder = 1),
            ServiceEntity(name = "Oil Massage", category = "Oil", standardPrice = 400, durationMinutes = 60, displayOrder = 2),
            ServiceEntity(name = "Foot Massage", category = "Foot", standardPrice = 400, durationMinutes = 60, displayOrder = 3),
            ServiceEntity(name = "Head & Shoulders Massage", category = "Head/Shoulders", standardPrice = 400, durationMinutes = 60, displayOrder = 4),
            ServiceEntity(name = "Coconut Oil Massage", category = "Oil", standardPrice = 500, durationMinutes = 60, displayOrder = 5),
            ServiceEntity(name = "Aroma Massage", category = "Aroma", standardPrice = 600, durationMinutes = 60, displayOrder = 6),
            ServiceEntity(name = "Aloe Vera Massage", category = "Aloe Vera", standardPrice = 600, durationMinutes = 60, displayOrder = 7),
            ServiceEntity(name = "Hot Stone Massage", category = "Stone", standardPrice = 600, durationMinutes = 60, displayOrder = 8),
            ServiceEntity(name = "Relax Package", category = "Package", standardPrice = 700, durationMinutes = 90, displayOrder = 9),
            ServiceEntity(name = "Full Relax Package", category = "Package", standardPrice = 1000, durationMinutes = 120, displayOrder = 10),
        )
    }

    private fun defaultStaff(): List<StaffMemberEntity> {
        return emptyList()
    }

    private fun defaultSeasons(): List<SeasonConfigEntity> {
        return listOf(
            SeasonConfigEntity(1, "High"),
            SeasonConfigEntity(2, "High"),
            SeasonConfigEntity(3, "High"),
            SeasonConfigEntity(4, "High"),
            SeasonConfigEntity(5, "Shoulder"),
            SeasonConfigEntity(6, "Shoulder"),
            SeasonConfigEntity(7, "High"),
            SeasonConfigEntity(8, "High"),
            SeasonConfigEntity(9, "Shoulder"),
            SeasonConfigEntity(10, "Low"),
            SeasonConfigEntity(11, "Low"),
            SeasonConfigEntity(12, "High"),
        )
    }
}

private fun String.csvSafe(): String {
    return "\"${replace("\"", "\"\"")}\""
}

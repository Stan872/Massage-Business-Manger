package com.example.myapplication.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.BusinessRepository
import com.example.myapplication.data.ExpenseEntity
import com.example.myapplication.data.SaleRecord
import com.example.myapplication.data.SeasonConfigEntity
import com.example.myapplication.data.ServiceEntity
import com.example.myapplication.data.StaffMemberEntity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ReportRange {
    DAY,
    WEEK,
    MONTH,
    YEAR,
}

data class DashboardUiState(
    val todayRevenue: Int = 0,
    val todayExpenses: Int = 0,
    val todayPayouts: Int = 0,
    val todayOperatingNet: Int = 0,
    val monthRevenue: Int = 0,
    val monthExpenses: Int = 0,
    val monthNet: Int = 0,
    val customersToday: Int = 0,
    val averageTherapyToday: Int = 0,
    val topServiceToday: String = "-",
    val topTherapistToday: String = "-",
    val revenueVsYesterday: Int = 0,
)

data class ReportUiState(
    val grossRevenue: Int = 0,
    val therapistPayouts: Int = 0,
    val operatingNet: Int = 0,
    val expenses: Int = 0,
    val averageTherapy: Int = 0,
    val completedSales: Int = 0,
    val revenueByService: List<Pair<String, Int>> = emptyList(),
    val revenueByStaff: List<Pair<String, Int>> = emptyList(),
)

class AppViewModel(
    application: Application,
) : AndroidViewModel(application) {
    private val repository = BusinessRepository(AppDatabase.getDatabase(application))
    private val zoneId = ZoneId.systemDefault()
    private val reportRange = MutableStateFlow(ReportRange.MONTH)

    val selectedReportRange: StateFlow<ReportRange> = reportRange

    val services: StateFlow<List<ServiceEntity>> =
        repository.observeActiveServices()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val staffMembers: StateFlow<List<StaffMemberEntity>> =
        repository.observeActiveStaff()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allExpenses: StateFlow<List<ExpenseEntity>> =
        repository.observeAllExpenses()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allSaleRecords: StateFlow<List<SaleRecord>> =
        repository.observeAllSaleRecords()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val seasonConfig: StateFlow<List<SeasonConfigEntity>> =
        repository.observeSeasons()
            .map { items ->
                if (items.isEmpty()) {
                    (1..12).map { month -> SeasonConfigEntity(month, "High") }
                } else {
                    items.sortedBy { it.monthNumber }
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val staffJobCounts: StateFlow<Map<Int, Int>> =
        repository.observeAllSales()
            .map { sales -> sales.groupingBy { it.staffId }.eachCount() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val dashboardUiState: StateFlow<DashboardUiState> by lazy {
        val now = LocalDate.now(zoneId)
        val today = dayBounds(now)
        val yesterday = dayBounds(now.minusDays(1))
        val month = monthBounds(now)

        combine(
            repository.observeSaleRecordsBetween(today.first, today.second),
            repository.observeExpensesBetween(today.first, today.second),
            repository.observeSaleRecordsBetween(yesterday.first, yesterday.second),
            repository.observeSaleRecordsBetween(month.first, month.second),
            repository.observeExpensesBetween(month.first, month.second),
        ) { todaySales, todayExpenses, yesterdaySales, monthSales, monthExpenses ->
            val todayRevenue = todaySales.sumOf { it.sale.finalPrice }
            val todayPayouts = todaySales.sumOf { it.sale.therapistShareAmount }
            val todayExpenseAmount = todayExpenses.sumOf { it.amount }
            val todayOperatingNet = todayRevenue - todayPayouts - todayExpenseAmount
            val todayCustomers = todaySales.size
            val avgTherapyToday = if (todayCustomers == 0) 0 else todayRevenue / todayCustomers

            val monthRevenue = monthSales.sumOf { it.sale.finalPrice }
            val monthPayouts = monthSales.sumOf { it.sale.therapistShareAmount }
            val monthExpenseAmount = monthExpenses.sumOf { it.amount }
            val monthNet = monthRevenue - monthPayouts - monthExpenseAmount

            val topService = todaySales
                .groupBy { it.serviceName }
                .maxByOrNull { (_, list) -> list.sumOf { it.sale.finalPrice } }
                ?.key
                ?: "-"
            val topTherapist = todaySales
                .groupBy { it.staffName }
                .maxByOrNull { (_, list) -> list.sumOf { it.sale.finalPrice } }
                ?.key
                ?: "-"
            val yesterdayRevenue = yesterdaySales.sumOf { it.sale.finalPrice }

            DashboardUiState(
                todayRevenue = todayRevenue,
                todayExpenses = todayExpenseAmount,
                todayPayouts = todayPayouts,
                todayOperatingNet = todayOperatingNet,
                monthRevenue = monthRevenue,
                monthExpenses = monthExpenseAmount,
                monthNet = monthNet,
                customersToday = todayCustomers,
                averageTherapyToday = avgTherapyToday,
                topServiceToday = topService,
                topTherapistToday = topTherapist,
                revenueVsYesterday = todayRevenue - yesterdayRevenue,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())
    }

    val reportUiState: StateFlow<ReportUiState> =
        reportRange
            .flatMapLatest { range ->
                val bounds = reportBounds(range)
                combine(
                    repository.observeSaleRecordsBetween(bounds.first, bounds.second),
                    repository.observeExpensesBetween(bounds.first, bounds.second),
                ) { sales, expenses ->
                    val grossRevenue = sales.sumOf { it.sale.finalPrice }
                    val therapistPayouts = sales.sumOf { it.sale.therapistShareAmount }
                    val totalExpenses = expenses.sumOf { it.amount }
                    val operatingNet = grossRevenue - therapistPayouts - totalExpenses
                    val completedSales = sales.size
                    val averageTherapy = if (completedSales == 0) 0 else grossRevenue / completedSales
                    val revenueByService = sales
                        .groupBy { it.serviceName }
                        .mapValues { (_, list) -> list.sumOf { it.sale.finalPrice } }
                        .toList()
                        .sortedByDescending { it.second }
                    val revenueByStaff = sales
                        .groupBy { it.staffName }
                        .mapValues { (_, list) -> list.sumOf { it.sale.finalPrice } }
                        .toList()
                        .sortedByDescending { it.second }

                    ReportUiState(
                        grossRevenue = grossRevenue,
                        therapistPayouts = therapistPayouts,
                        operatingNet = operatingNet,
                        expenses = totalExpenses,
                        averageTherapy = averageTherapy,
                        completedSales = completedSales,
                        revenueByService = revenueByService,
                        revenueByStaff = revenueByStaff,
                    )
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReportUiState())

    init {
        viewModelScope.launch {
            repository.seedDefaultsIfNeeded()
        }
    }

    fun setReportRange(value: ReportRange) {
        reportRange.value = value
    }

    suspend fun submitSale(
        serviceId: Int?,
        staffId: Int?,
        enteredPriceText: String,
        discountText: String,
        paymentMethod: String,
        customerType: String,
        note: String,
    ): String {
        if (serviceId == null) return "Select a therapy."
        if (staffId == null) return "Select a therapist."

        val price = enteredPriceText.toIntOrNull() ?: return "Enter a valid price."
        val discount = if (discountText.isBlank()) 0 else discountText.toIntOrNull()
            ?: return "Enter a valid discount."

        val entryTime = System.currentTimeMillis()
        val saved = repository.addSale(
            serviceId = serviceId,
            staffId = staffId,
            enteredPrice = price,
            discountAmount = discount,
            paymentMethod = paymentMethod,
            customerType = customerType,
            note = note,
            dateTimeMillis = entryTime,
        )
        return if (saved) "Sale saved at ${formatDateTime(entryTime)}." else "Could not save sale."
    }

    suspend fun submitExpense(
        amountText: String,
        category: String,
        paymentMethod: String,
        recurring: Boolean,
        note: String,
    ): String {
        val amount = amountText.toIntOrNull() ?: return "Enter a valid amount."
        repository.addExpense(
            amount = amount,
            category = category,
            paymentMethod = paymentMethod,
            recurring = recurring,
            note = note,
        )
        return "Expense saved."
    }

    suspend fun submitStaff(
        name: String,
        payoutPercentText: String,
        role: String,
        notes: String,
    ): String {
        if (name.isBlank()) return "Enter a staff name."
        val payoutPercent = payoutPercentText.toIntOrNull() ?: return "Enter a valid payout percent."
        repository.addStaff(name = name, payoutPercent = payoutPercent, role = role, notes = notes)
        return "Staff member added."
    }

    suspend fun updateStaff(
        staffId: Int,
        name: String,
        payoutPercentText: String,
        role: String,
        notes: String,
    ): String {
        if (name.isBlank()) return "Enter a staff name."
        val payoutPercent = payoutPercentText.toIntOrNull() ?: return "Enter a valid payout percent."
        val updated = repository.updateStaff(
            staffId = staffId,
            name = name,
            payoutPercent = payoutPercent,
            role = role,
            notes = notes,
        )
        return if (updated) "Staff updated." else "Could not update staff."
    }

    fun deleteStaff(staffId: Int) {
        viewModelScope.launch {
            repository.deactivateStaff(staffId)
        }
    }

    suspend fun updateServiceRate(serviceId: Int, rateText: String): String {
        val rate = rateText.toIntOrNull() ?: return "Enter a valid rate."
        repository.updateServiceRate(serviceId = serviceId, newPrice = rate)
        return "Rate updated."
    }

    suspend fun submitService(
        nameText: String,
        priceText: String,
        durationText: String,
    ): String {
        if (nameText.isBlank()) return "Enter a therapy name."
        val price = priceText.toIntOrNull() ?: return "Enter a valid price."
        val duration = durationText.toIntOrNull() ?: 60
        repository.addService(
            name = nameText,
            price = price,
            category = "General",
            durationMinutes = duration,
        )
        return "Therapy added."
    }

    fun deleteService(serviceId: Int) {
        viewModelScope.launch {
            repository.deactivateService(serviceId)
        }
    }

    suspend fun resetSales(): String {
        repository.resetAllSales()
        return "All sales deleted."
    }

    suspend fun resetExpenses(): String {
        repository.resetAllExpenses()
        return "All expenses deleted."
    }

    fun updateSeason(monthNumber: Int, tag: String) {
        viewModelScope.launch {
            repository.updateSeasonTag(monthNumber = monthNumber, tag = tag)
        }
    }

    suspend fun exportCsv(context: Context): String {
        val file = repository.exportCsv(context)
        return file.absolutePath
    }

    suspend fun exportReportCsv(context: Context): String {
        val range = reportRange.value
        val bounds = reportBounds(range)
        val file = repository.exportRangeCsv(
            context = context,
            start = bounds.first,
            end = bounds.second,
            rangeName = range.name.lowercase(),
        )
        return file.absolutePath
    }

    private fun reportBounds(range: ReportRange): Pair<Long, Long> {
        val today = LocalDate.now(zoneId)
        return when (range) {
            ReportRange.DAY -> dayBounds(today)
            ReportRange.WEEK -> weekBounds(today)
            ReportRange.MONTH -> monthBounds(today)
            ReportRange.YEAR -> yearBounds(today)
        }
    }

    private fun dayBounds(day: LocalDate): Pair<Long, Long> {
        val start = day.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val end = day.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1
        return start to end
    }

    private fun weekBounds(day: LocalDate): Pair<Long, Long> {
        val weekStart = day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekEnd = weekStart.plusDays(6)
        val start = weekStart.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val end = weekEnd.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1
        return start to end
    }

    private fun monthBounds(day: LocalDate): Pair<Long, Long> {
        val monthStart = day.withDayOfMonth(1)
        val monthEnd = day.withDayOfMonth(day.lengthOfMonth())
        val start = monthStart.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val end = monthEnd.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1
        return start to end
    }

    private fun yearBounds(day: LocalDate): Pair<Long, Long> {
        val yearStart = day.withDayOfYear(1)
        val yearEnd = day.withDayOfYear(day.lengthOfYear())
        val start = yearStart.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val end = yearEnd.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1
        return start to end
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application =
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as Application
                AppViewModel(application)
            }
        }
    }
}

fun formatDateTime(epochMillis: Long): String {
    val zone = ZoneId.systemDefault()
    val dateTime = Instant.ofEpochMilli(epochMillis).atZone(zone)
    return "${dateTime.toLocalDate()} ${dateTime.toLocalTime().withNano(0)}"
}

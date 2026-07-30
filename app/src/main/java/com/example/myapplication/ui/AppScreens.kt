package com.example.myapplication.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.ExpenseEntity
import com.example.myapplication.data.SaleRecord
import com.example.myapplication.data.SeasonConfigEntity
import com.example.myapplication.data.ServiceEntity
import com.example.myapplication.data.StaffMemberEntity
import com.example.myapplication.ui.theme.Amber600
import com.example.myapplication.ui.theme.BorderBase
import com.example.myapplication.ui.theme.ExpenseRed400
import com.example.myapplication.ui.theme.IncomeTeal400
import com.example.myapplication.ui.theme.MoneyBodyStyle
import com.example.myapplication.ui.theme.MoneyLargeStyle
import com.example.myapplication.ui.theme.OffWhite
import com.example.myapplication.ui.theme.Teal50
import com.example.myapplication.ui.theme.Teal600
import com.example.myapplication.ui.theme.TextMuted
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import kotlinx.coroutines.launch

private enum class AppDestination(
    val route: String,
    val icon: ImageVector,
) {
    DASHBOARD("dashboard", Icons.Default.Home),
    ADD_SALE("add_sale", Icons.Default.MonetizationOn),
    EXPENSES("expenses", Icons.Default.ReceiptLong),
    REPORTS("reports", Icons.Default.Assessment),
    STAFF("staff", Icons.Default.People),
    SETTINGS("settings", Icons.Default.Settings),
}

private val ScreenPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
private val SectionSpacing = 24.dp
private val ItemSpacing = 12.dp

private enum class MetricTone {
    Neutral,
    Positive,
    Negative,
    Warning,
}

private val LocalUseThai = compositionLocalOf { false }
private val LocalCurrency = compositionLocalOf { AppLanguagePreferences.DEFAULT_CURRENCY }

@Composable
private fun t(english: String, thai: String): String {
    return if (LocalUseThai.current) thai else english
}

// Maps the English status strings returned by the ViewModel to the active
// language for display. Raw English is kept in state (some screens compare it),
// so translation happens only here at render time.
@Composable
private fun localizedStatus(raw: String): String {
    if (raw.isBlank()) return raw
    if (raw.startsWith("Sale saved")) return t("Sale saved.", "บันทึกการขายแล้ว")
    return when (raw) {
        "Select a therapy." -> t("Select a therapy.", "เลือกทรีตเมนต์")
        "Select a therapist." -> t("Select a therapist.", "เลือกหมอนวด")
        "Enter a valid price." -> t("Enter a valid price.", "กรอกราคาที่ถูกต้อง")
        "Enter a valid discount." -> t("Enter a valid discount.", "กรอกส่วนลดที่ถูกต้อง")
        "Could not save sale." -> t("Could not save sale.", "ไม่สามารถบันทึกการขายได้")
        "Enter a valid amount." -> t("Enter a valid amount.", "กรอกจำนวนเงินที่ถูกต้อง")
        "Expense saved." -> t("Expense saved.", "บันทึกค่าใช้จ่ายแล้ว")
        "Enter a staff name." -> t("Enter a staff name.", "กรอกชื่อพนักงาน")
        "Enter a valid payout percent." -> t("Enter a valid payout percent.", "กรอกเปอร์เซ็นต์ส่วนแบ่งที่ถูกต้อง")
        "Staff member added." -> t("Staff member added.", "เพิ่มพนักงานแล้ว")
        "Staff updated." -> t("Staff updated.", "อัปเดตพนักงานแล้ว")
        "Could not update staff." -> t("Could not update staff.", "ไม่สามารถอัปเดตพนักงานได้")
        "Enter a valid rate." -> t("Enter a valid rate.", "กรอกอัตราที่ถูกต้อง")
        "Rate updated." -> t("Rate updated.", "อัปเดตอัตราแล้ว")
        "Enter a therapy name." -> t("Enter a therapy name.", "กรอกชื่อทรีตเมนต์")
        "Therapy added." -> t("Therapy added.", "เพิ่มทรีตเมนต์แล้ว")
        "All sales deleted." -> t("All sales deleted.", "ลบการขายทั้งหมดแล้ว")
        "All expenses deleted." -> t("All expenses deleted.", "ลบค่าใช้จ่ายทั้งหมดแล้ว")
        else -> raw
    }
}

@Composable
private fun destinationLabel(destination: AppDestination): String {
    return when (destination) {
        AppDestination.DASHBOARD -> t("Dashboard", "แดชบอร์ด")
        AppDestination.ADD_SALE -> t("Add Sale", "เพิ่มการขาย")
        AppDestination.EXPENSES -> t("Expenses", "ค่าใช้จ่าย")
        AppDestination.REPORTS -> t("Reports", "รายงาน")
        AppDestination.STAFF -> t("Staff", "พนักงาน")
        AppDestination.SETTINGS -> t("Settings", "ตั้งค่า")
    }
}

@Composable
fun MassageBusinessApp(
    viewModel: AppViewModel = viewModel(factory = AppViewModel.Factory),
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val dashboard by viewModel.dashboardUiState.collectAsStateWithLifecycle()
    val report by viewModel.reportUiState.collectAsStateWithLifecycle()
    val reportRange by viewModel.selectedReportRange.collectAsStateWithLifecycle()
    val services by viewModel.services.collectAsStateWithLifecycle()
    val staff by viewModel.staffMembers.collectAsStateWithLifecycle()
    val saleRecords by viewModel.allSaleRecords.collectAsStateWithLifecycle()
    val expenses by viewModel.allExpenses.collectAsStateWithLifecycle()
    val seasons by viewModel.seasonConfig.collectAsStateWithLifecycle()
    val staffJobCounts by viewModel.staffJobCounts.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableStateOf(AppDestination.DASHBOARD) }
    var languageModeValue by rememberSaveable {
        mutableStateOf(AppLanguagePreferences.getLanguageMode(context).preferenceValue)
    }
    var currencyCode by rememberSaveable {
        mutableStateOf(AppLanguagePreferences.getCurrency(context))
    }
    val seasonTypes = remember {
        mutableStateListOf<String>().apply { addAll(AppLanguagePreferences.getSeasonTypes(context)) }
    }
    val languageMode = AppLanguageMode.fromPreference(languageModeValue)
    val useThai = when (languageMode) {
        AppLanguageMode.THAI -> true
        AppLanguageMode.ENGLISH -> false
        AppLanguageMode.SYSTEM -> {
            configuration.locales[0]?.language?.startsWith("th", ignoreCase = true) == true
        }
    }

    CompositionLocalProvider(
        LocalUseThai provides useThai,
        LocalCurrency provides currencyCode,
    ) {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    tonalElevation = 0.dp,
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    AppDestination.entries.forEach { destination ->
                        val label = destinationLabel(destination)
                        NavigationBarItem(
                            selected = selectedTab == destination,
                            onClick = { selectedTab = destination },
                            icon = { Icon(destination.icon, contentDescription = label) },
                            label = { Text(label) },
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when (selectedTab) {
                    AppDestination.DASHBOARD -> DashboardScreen(state = dashboard)
                    AppDestination.ADD_SALE -> AddSaleScreen(
                        services = services,
                        staffMembers = staff,
                        saleRecords = saleRecords,
                        onSaveSale = viewModel::submitSale,
                        onResetSales = viewModel::resetSales,
                    )

                    AppDestination.EXPENSES -> ExpensesScreen(
                        expenses = expenses,
                        onSaveExpense = viewModel::submitExpense,
                        onResetExpenses = viewModel::resetExpenses,
                    )
                    AppDestination.REPORTS -> ReportsScreen(
                        state = report,
                        selectedRange = reportRange,
                        onRangeChange = viewModel::setReportRange,
                        onExportReport = viewModel::exportReportCsv,
                    )

                    AppDestination.STAFF -> StaffScreen(
                        staffMembers = staff,
                        staffJobCounts = staffJobCounts,
                        onAddStaff = viewModel::submitStaff,
                        onUpdateStaff = viewModel::updateStaff,
                        onDeleteStaff = viewModel::deleteStaff,
                    )

                    AppDestination.SETTINGS -> SettingsScreen(
                        services = services,
                        seasonConfig = seasons,
                        onSeasonUpdate = viewModel::updateSeason,
                        seasonTypes = seasonTypes,
                        onAddSeasonType = { name ->
                            val trimmed = name.trim()
                            if (trimmed.isNotEmpty() && seasonTypes.none { it.equals(trimmed, ignoreCase = true) }) {
                                seasonTypes.add(trimmed)
                                AppLanguagePreferences.setSeasonTypes(context, seasonTypes.toList())
                            }
                        },
                        onRemoveSeasonType = { name ->
                            if (seasonTypes.size > 1) {
                                seasonTypes.remove(name)
                                AppLanguagePreferences.setSeasonTypes(context, seasonTypes.toList())
                            }
                        },
                        onUpdateServiceRate = viewModel::updateServiceRate,
                        onAddService = viewModel::submitService,
                        onDeleteService = viewModel::deleteService,
                        onExportCsv = viewModel::exportCsv,
                        languageMode = languageMode,
                        onLanguageModeChange = { mode ->
                            languageModeValue = mode.preferenceValue
                            AppLanguagePreferences.setLanguageMode(context, mode)
                        },
                        currencyCode = currencyCode,
                        onCurrencyChange = { code ->
                            currencyCode = code
                            AppLanguagePreferences.setCurrency(context, code)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardScreen(state: DashboardUiState) {
    val currency = LocalCurrency.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ScreenPadding,
        verticalArrangement = Arrangement.spacedBy(SectionSpacing),
    ) {
        item {
            Text(
                text = t("Massage Business Manager", "ระบบจัดการร้านนวด"),
                style = MaterialTheme.typography.headlineSmall,
            )
        }
        item { MetricCard(t("Today Revenue", "รายได้วันนี้"), formatMoney(state.todayRevenue, currency), tone = MetricTone.Positive) }
        item { MetricCard(t("Today Expenses", "ค่าใช้จ่ายวันนี้"), formatMoney(state.todayExpenses, currency), tone = MetricTone.Negative) }
        item { MetricCard(t("Today Therapist Payouts", "ส่วนแบ่งหมอนวดวันนี้"), formatMoney(state.todayPayouts, currency), tone = MetricTone.Warning) }
        item { MetricCard(t("Daily Net Profit", "กำไรสุทธิรายวัน"), formatMoney(state.todayOperatingNet, currency), tone = if (state.todayOperatingNet >= 0) MetricTone.Positive else MetricTone.Negative) }
        item { MetricCard(t("Month Revenue", "รายได้เดือนนี้"), formatMoney(state.monthRevenue, currency), tone = MetricTone.Positive) }
        item { MetricCard(t("Month Expenses", "ค่าใช้จ่ายเดือนนี้"), formatMoney(state.monthExpenses, currency), tone = MetricTone.Negative) }
        item { MetricCard(t("Month Net", "สุทธิเดือนนี้"), formatMoney(state.monthNet, currency), tone = if (state.monthNet >= 0) MetricTone.Positive else MetricTone.Negative) }
        item { MetricCard(t("Customers Today", "ลูกค้าวันนี้"), state.customersToday.toString(), tone = MetricTone.Warning) }
        item { MetricCard(t("Average per Massage Today", "กำไรเฉลี่ยต่อการนวดวันนี้"), formatMoney(state.averageTherapyToday, currency), tone = MetricTone.Positive) }
        item { MetricCard(t("Top Therapy Today", "ทรีตเมนต์ยอดนิยมวันนี้"), state.topServiceToday, tone = MetricTone.Warning, emphasizeValue = false) }
        item { MetricCard(t("Top Therapist Today", "หมอนวดยอดนิยมวันนี้"), state.topTherapistToday, tone = MetricTone.Warning, emphasizeValue = false) }
        item {
            val sign = if (state.revenueVsYesterday >= 0) "+" else ""
            MetricCard(
                t("Revenue vs Yesterday", "รายได้เทียบเมื่อวาน"),
                "$sign${formatMoney(state.revenueVsYesterday, currency)}",
                tone = if (state.revenueVsYesterday >= 0) MetricTone.Positive else MetricTone.Negative,
            )
        }
    }
}

@Composable
private fun AddSaleScreen(
    services: List<ServiceEntity>,
    staffMembers: List<StaffMemberEntity>,
    saleRecords: List<SaleRecord>,
    onSaveSale: suspend (Int?, Int?, String, String, String, String, String) -> String,
    onResetSales: suspend () -> String,
) {
    var selectedServiceId by rememberSaveable { mutableStateOf<Int?>(null) }
    var selectedStaffId by rememberSaveable { mutableStateOf<Int?>(null) }
    var price by rememberSaveable { mutableStateOf("") }
    var discount by rememberSaveable { mutableStateOf("0") }
    var paymentMethod by rememberSaveable { mutableStateOf("Cash") }
    var customerType by rememberSaveable { mutableStateOf("Walk-in") }
    var note by rememberSaveable { mutableStateOf("") }
    var statusText by rememberSaveable { mutableStateOf("") }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val currency = LocalCurrency.current

    val selectedService = services.firstOrNull { it.id == selectedServiceId }
    val selectedStaff = staffMembers.firstOrNull { it.id == selectedStaffId }

    if (showResetDialog) {
        ConfirmDialog(
            title = t("Reset all sales?", "รีเซ็ตการขายทั้งหมด?"),
            message = t("This permanently deletes every saved sale. This cannot be undone.", "การกระทำนี้จะลบการขายที่บันทึกไว้ทั้งหมดอย่างถาวร และไม่สามารถย้อนกลับได้"),
            confirmLabel = t("Delete all", "ลบทั้งหมด"),
            onConfirm = {
                showResetDialog = false
                scope.launch { statusText = onResetSales() }
            },
            onDismiss = { showResetDialog = false },
        )
    }

    LaunchedEffect(services) {
        if (services.isNotEmpty() && selectedServiceId == null) {
            selectedServiceId = services.first().id
            price = services.first().standardPrice.toString()
        }
    }
    LaunchedEffect(staffMembers) {
        if (staffMembers.isNotEmpty() && selectedStaffId == null) {
            selectedStaffId = staffMembers.first().id
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ScreenPadding,
        verticalArrangement = Arrangement.spacedBy(ItemSpacing),
    ) {
        item {
            Text(
                text = t("Fast Sale Entry", "บันทึกการขายด่วน"),
                style = MaterialTheme.typography.headlineSmall,
            )
        }
        item {
            SelectionField(
                label = t("Therapy", "ทรีตเมนต์"),
                value = selectedService?.let { "${therapyLabel(it.name)} (${formatMoney(it.standardPrice, currency)})" }
                    ?: t("Select therapy", "เลือกทรีตเมนต์"),
                options = services.map { it.id to "${therapyLabel(it.name)} (${formatMoney(it.standardPrice, currency)})" },
                onSelect = { id ->
                    selectedServiceId = id
                    val selected = services.firstOrNull { it.id == id }
                    if (selected != null) price = selected.standardPrice.toString()
                },
            )
        }
        item {
            SelectionField(
                label = t("Therapist", "หมอนวด"),
                value = selectedStaff?.name ?: t("Select therapist", "เลือกหมอนวด"),
                options = staffMembers.map { it.id to it.name },
                onSelect = { selectedStaffId = it },
            )
        }
        item {
            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text(t("Price", "ราคา")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            OutlinedTextField(
                value = discount,
                onValueChange = { discount = it },
                label = { Text(t("Discount", "ส่วนลด")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            SelectionField(
                label = t("Payment Method", "วิธีชำระเงิน"),
                value = when (paymentMethod) {
                    "Cash" -> t("Cash", "เงินสด")
                    "Card" -> t("Card", "บัตร")
                    else -> t("Transfer", "โอนเงิน")
                },
                options = listOf(
                    "Cash" to t("Cash", "เงินสด"),
                    "Card" to t("Card", "บัตร"),
                    "Transfer" to t("Transfer", "โอนเงิน"),
                ).mapIndexed { i, item -> i to item.second },
                onSelect = { index ->
                    paymentMethod = listOf("Cash", "Card", "Transfer")[index]
                },
            )
        }
        item {
            SelectionField(
                label = t("Customer Type", "ประเภทลูกค้า"),
                value = when (customerType) {
                    "Walk-in" -> t("Walk-in", "ลูกค้าใหม่")
                    else -> t("Repeat", "ลูกค้าประจำ")
                },
                options = listOf(
                    "Walk-in" to t("Walk-in", "ลูกค้าใหม่"),
                    "Repeat" to t("Repeat", "ลูกค้าประจำ"),
                ).mapIndexed { i, item -> i to item.second },
                onSelect = { index ->
                    customerType = listOf("Walk-in", "Repeat")[index]
                },
            )
        }
        item {
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(t("Note (optional)", "หมายเหตุ (ไม่บังคับ)")) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            PrimaryActionButton(
                onClick = {
                    scope.launch {
                        statusText = onSaveSale(
                            selectedServiceId,
                            selectedStaffId,
                            price,
                            discount,
                            paymentMethod,
                            customerType,
                            note,
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(t("Save Sale", "บันทึกการขาย"))
            }
        }
        item {
            if (statusText.isNotBlank()) {
                Text(text = localizedStatus(statusText), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            PrimaryActionButton(
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(t("Reset Sales", "รีเซ็ตการขาย"))
            }
        }
        item {
            Spacer(modifier = Modifier.height(SectionSpacing))
            Text(
                text = t("Recent Sales", "การขายล่าสุด"),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        if (saleRecords.isEmpty()) {
            item {
                Text(t("No sales yet.", "ยังไม่มีการขาย"))
            }
        } else {
            items(saleRecords.take(30)) { saleRecord ->
                SaleCard(record = saleRecord)
            }
        }
    }
}

@Composable
private fun ExpensesScreen(
    expenses: List<ExpenseEntity>,
    onSaveExpense: suspend (String, String, String, Boolean, String) -> String,
    onResetExpenses: suspend () -> String,
) {
    var amount by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Rent") }
    var paymentMethod by rememberSaveable { mutableStateOf("Cash") }
    var recurring by rememberSaveable { mutableStateOf(false) }
    var note by rememberSaveable { mutableStateOf("") }
    var statusText by rememberSaveable { mutableStateOf("") }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    val categories = listOf(
        "Rent",
        "Utilities",
        "Electricity",
        "Water",
        "Laundry",
        "Supplies",
        "Oils / Consumables",
        "Salary",
        "Repairs",
        "Marketing",
        "Transport",
        "Miscellaneous",
    )
    val scope = rememberCoroutineScope()

    if (showResetDialog) {
        ConfirmDialog(
            title = t("Reset all expenses?", "รีเซ็ตค่าใช้จ่ายทั้งหมด?"),
            message = t("This permanently deletes every saved expense. This cannot be undone.", "การกระทำนี้จะลบค่าใช้จ่ายที่บันทึกไว้ทั้งหมดอย่างถาวร และไม่สามารถย้อนกลับได้"),
            confirmLabel = t("Delete all", "ลบทั้งหมด"),
            onConfirm = {
                showResetDialog = false
                scope.launch { statusText = onResetExpenses() }
            },
            onDismiss = { showResetDialog = false },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ScreenPadding,
        verticalArrangement = Arrangement.spacedBy(ItemSpacing),
    ) {
        item {
            Text(
                text = t("Expense Entry", "บันทึกค่าใช้จ่าย"),
                style = MaterialTheme.typography.headlineSmall,
            )
        }
        item {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text(t("Amount", "จำนวนเงิน")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            SelectionField(
                label = t("Category", "หมวดหมู่"),
                value = categoryLabel(category),
                options = categories.mapIndexed { index, item -> index to categoryLabel(item) },
                onSelect = { category = categories[it] },
            )
        }
        item {
            SelectionField(
                label = t("Payment Method", "วิธีชำระเงิน"),
                value = when (paymentMethod) {
                    "Cash" -> t("Cash", "เงินสด")
                    "Bank" -> t("Bank", "ธนาคาร")
                    else -> t("Other", "อื่น ๆ")
                },
                options = listOf("Cash", "Bank", "Other").mapIndexed { index, item ->
                    index to when (item) {
                        "Cash" -> t("Cash", "เงินสด")
                        "Bank" -> t("Bank", "ธนาคาร")
                        else -> t("Other", "อื่น ๆ")
                    }
                },
                onSelect = { paymentMethod = listOf("Cash", "Bank", "Other")[it] },
            )
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = recurring, onCheckedChange = { recurring = it })
                Spacer(modifier = Modifier.width(8.dp))
                Text(t("Recurring expense", "ค่าใช้จ่ายประจำ"))
            }
        }
        item {
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(t("Note (optional)", "หมายเหตุ (ไม่บังคับ)")) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            PrimaryActionButton(
                onClick = {
                    scope.launch {
                        statusText = onSaveExpense(amount, category, paymentMethod, recurring, note)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(t("Save Expense", "บันทึกค่าใช้จ่าย"))
            }
        }
        item {
            if (statusText.isNotBlank()) {
                Text(text = localizedStatus(statusText), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            PrimaryActionButton(
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(t("Reset Expenses", "รีเซ็ตค่าใช้จ่าย"))
            }
        }
        item {
            Spacer(modifier = Modifier.height(SectionSpacing))
            Text(
                text = t("Recent Expenses", "ค่าใช้จ่ายล่าสุด"),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        if (expenses.isEmpty()) {
            item {
                Text(t("No expenses yet.", "ยังไม่มีค่าใช้จ่าย"))
            }
        } else {
            items(expenses.take(30)) { expense ->
                ExpenseCard(expense = expense)
            }
        }
    }
}

@Composable
private fun ReportsScreen(
    state: ReportUiState,
    selectedRange: ReportRange,
    onRangeChange: (ReportRange) -> Unit,
    onExportReport: suspend (android.content.Context) -> String,
) {
    val currency = LocalCurrency.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var exportStatus by rememberSaveable { mutableStateOf("") }
    val exportingText = t("Exporting…", "กำลังส่งออก…")
    val exportedPrefix = t("Saved report to:", "บันทึกรายงานไปที่:")
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ScreenPadding,
        verticalArrangement = Arrangement.spacedBy(ItemSpacing),
    ) {
        item {
            Text(
                text = t("Reports", "รายงาน"),
                style = MaterialTheme.typography.headlineSmall,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReportRange.entries.forEach { range ->
                    FilterChip(
                        selected = range == selectedRange,
                        onClick = { onRangeChange(range) },
                        label = { Text(reportRangeLabel(range)) },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Teal50,
                            selectedLabelColor = Teal600,
                            containerColor = OffWhite,
                            labelColor = TextMuted,
                        ),
                    )
                }
            }
        }
        item { MetricCard(t("Gross Revenue", "รายได้รวม"), formatMoney(state.grossRevenue, currency), tone = MetricTone.Positive) }
        item { MetricCard(t("Therapist Payouts", "ส่วนแบ่งหมอนวด"), formatMoney(state.therapistPayouts, currency), tone = MetricTone.Warning) }
        item { MetricCard(t("Expenses", "ค่าใช้จ่าย"), formatMoney(state.expenses, currency), tone = MetricTone.Negative) }
        item { MetricCard(t("Operating Net", "กำไรสุทธิ"), formatMoney(state.operatingNet, currency), tone = if (state.operatingNet >= 0) MetricTone.Positive else MetricTone.Negative) }
        item { MetricCard(t("Completed Sales", "จำนวนการขาย"), state.completedSales.toString(), tone = MetricTone.Warning) }
        item { MetricCard(t("Average per Massage", "กำไรเฉลี่ยต่อการนวด"), formatMoney(state.averageTherapy, currency), tone = MetricTone.Positive) }
        item {
            BreakdownCard(
                title = t("Revenue by Therapy", "รายได้ตามทรีตเมนต์"),
                rows = state.revenueByService.take(5).map { "${it.first}: ${formatMoney(it.second, currency)}" },
                tone = MetricTone.Warning,
            )
        }
        item {
            BreakdownCard(
                title = t("Revenue by Therapist", "รายได้ตามหมอนวด"),
                rows = state.revenueByStaff.take(5).map { "${it.first}: ${formatMoney(it.second, currency)}" },
                tone = MetricTone.Warning,
            )
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
            PrimaryActionButton(
                onClick = {
                    scope.launch {
                        exportStatus = exportingText
                        val path = onExportReport(context)
                        exportStatus = "$exportedPrefix $path"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(t("Export This Report (CSV)", "ส่งออกรายงานนี้ (CSV)"))
            }
        }
        item {
            if (exportStatus.isNotBlank()) {
                Text(text = exportStatus, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun StaffScreen(
    staffMembers: List<StaffMemberEntity>,
    staffJobCounts: Map<Int, Int>,
    onAddStaff: suspend (String, String, String, String) -> String,
    onUpdateStaff: suspend (Int, String, String, String, String) -> String,
    onDeleteStaff: (Int) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var payoutPercent by rememberSaveable { mutableStateOf("50") }
    var role by rememberSaveable { mutableStateOf("Therapist") }
    var notes by rememberSaveable { mutableStateOf("") }
    var statusText by rememberSaveable { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ScreenPadding,
        verticalArrangement = Arrangement.spacedBy(ItemSpacing),
    ) {
        item {
            Text(
                text = t("Staff Management", "จัดการพนักงาน"),
                style = MaterialTheme.typography.headlineSmall,
            )
        }
        item {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(t("Name", "ชื่อ")) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        item {
            OutlinedTextField(
                value = payoutPercent,
                onValueChange = { payoutPercent = it },
                label = { Text(t("Revenue Share (%)", "ส่วนแบ่งรายได้ (%)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        item {
            OutlinedTextField(
                value = role,
                onValueChange = { role = it },
                label = { Text(t("Role", "ตำแหน่ง")) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        item {
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(t("Notes (optional)", "หมายเหตุ (ไม่บังคับ)")) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            PrimaryActionButton(
                onClick = {
                    scope.launch {
                        statusText = onAddStaff(name, payoutPercent, role, notes)
                        if (statusText == "Staff member added.") {
                            name = ""
                            payoutPercent = "50"
                            role = "Therapist"
                            notes = ""
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(t("Add Staff", "เพิ่มพนักงาน"))
            }
        }
        item {
            if (statusText.isNotBlank()) {
                Text(text = localizedStatus(statusText), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        items(staffMembers) { member ->
            EditableStaffCard(
                member = member,
                jobs = staffJobCounts[member.id] ?: 0,
                onUpdateStaff = onUpdateStaff,
                onDeleteStaff = onDeleteStaff,
            )
        }
    }
}

@Composable
private fun SettingsScreen(
    services: List<ServiceEntity>,
    seasonConfig: List<SeasonConfigEntity>,
    onSeasonUpdate: (Int, String) -> Unit,
    seasonTypes: List<String>,
    onAddSeasonType: (String) -> Unit,
    onRemoveSeasonType: (String) -> Unit,
    onUpdateServiceRate: suspend (Int, String) -> String,
    onAddService: suspend (String, String, String) -> String,
    onDeleteService: (Int) -> Unit,
    onExportCsv: suspend (android.content.Context) -> String,
    languageMode: AppLanguageMode,
    onLanguageModeChange: (AppLanguageMode) -> Unit,
    currencyCode: String,
    onCurrencyChange: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var statusText by rememberSaveable { mutableStateOf("") }
    val allowedTags = seasonTypes
    val currencyOptions = AppLanguagePreferences.SUPPORTED_CURRENCIES
    val languageUpdatedText = t("Language updated.", "อัปเดตภาษาแล้ว")
    val exportingText = t("Exporting...", "กำลังส่งออก...")
    val csvExportedTextPrefix = t("CSV exported to:", "ส่งออก CSV ไปที่:")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ScreenPadding,
        verticalArrangement = Arrangement.spacedBy(ItemSpacing),
    ) {
        item {
            Text(
                text = t("Settings", "ตั้งค่า"),
                style = MaterialTheme.typography.headlineSmall,
            )
        }
        item {
            Text(
                text = t("Language", "ภาษา"),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        item {
            SelectionField(
                label = t("App Language", "ภาษาแอป"),
                value = when (languageMode) {
                    AppLanguageMode.SYSTEM -> t("System (Auto)", "ตามระบบ (อัตโนมัติ)")
                    AppLanguageMode.ENGLISH -> t("English", "อังกฤษ")
                    AppLanguageMode.THAI -> t("Thai", "ไทย")
                },
                options = listOf(
                    0 to t("System (Auto)", "ตามระบบ (อัตโนมัติ)"),
                    1 to t("English", "อังกฤษ"),
                    2 to t("Thai", "ไทย"),
                ),
                onSelect = { index ->
                    val selected = when (index) {
                        1 -> AppLanguageMode.ENGLISH
                        2 -> AppLanguageMode.THAI
                        else -> AppLanguageMode.SYSTEM
                    }
                    onLanguageModeChange(selected)
                    statusText = languageUpdatedText
                },
            )
        }
        item {
            SelectionField(
                label = t("Currency", "สกุลเงิน"),
                value = "$currencyCode  (${formatMoney(0, currencyCode)})",
                options = currencyOptions.mapIndexed { index, code -> index to code },
                onSelect = { index -> onCurrencyChange(currencyOptions[index]) },
            )
        }
        item {
            Text(
                text = t("Season Types", "ประเภทฤดูกาล"),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        item {
            SeasonTypesEditor(
                types = seasonTypes,
                onAdd = onAddSeasonType,
                onRemove = onRemoveSeasonType,
            )
        }
        item {
            Text(
                text = t("Season Mapping", "กำหนดฤดูกาล"),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        items(seasonConfig.sortedBy { it.monthNumber }) { entry ->
            SeasonRow(
                monthNumber = entry.monthNumber,
                selectedTag = entry.seasonTag,
                allowedTags = allowedTags,
                onTagSelected = { tag -> onSeasonUpdate(entry.monthNumber, tag) },
            )
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = t("Therapies & Prices", "ทรีตเมนต์และราคา"),
                style = MaterialTheme.typography.titleMedium,
                color = IncomeTeal400,
            )
        }
        item {
            AddServiceCard(onAddService = onAddService)
        }
        items(services, key = { it.id }) { service ->
            EditableServiceRateCard(
                service = service,
                onUpdateServiceRate = onUpdateServiceRate,
                onDeleteService = onDeleteService,
            )
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
            PrimaryActionButton(
                onClick = {
                    scope.launch {
                        statusText = exportingText
                        val path = onExportCsv(context)
                        statusText = "$csvExportedTextPrefix $path"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(t("Export CSV Backup", "ส่งออกไฟล์ CSV สำรอง"))
            }
        }
        item {
            if (statusText.isNotBlank()) {
                Text(text = localizedStatus(statusText), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "About",
                style = MaterialTheme.typography.titleMedium,
            )
        }
        item {
            AboutCard()
        }
    }
}

// About / disclaimer shown in Settings. English only, on purpose.
@Composable
private fun AboutCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Massage Business Manager (MBM)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Track sales, therapist payouts, expenses and profit for your massage or spa business. All data stays on your device — no account, no ads, no tracking.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Disclaimer — use at your own risk",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "This app is provided free of charge, \"AS IS\", without warranty of any kind. The creator accepts no responsibility and no liability for any loss, damage, incorrect calculation, data loss, or business or financial decision arising from its use. All figures are estimates for your own record-keeping only and are not accounting, tax, legal or financial advice. You are responsible for checking every figure and for backing up your data. By using this app you accept that you do so entirely at your own risk.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ExpenseCard(expense: ExpenseEntity) {
    val currency = LocalCurrency.current
    val noteText = expense.note?.takeIf { it.isNotBlank() } ?: t("No note", "ไม่มีหมายเหตุ")
    MetricCard(
        title = "${expense.category} | ${expense.paymentMethod}",
        value = "${formatMoney(expense.amount, currency)} | $noteText | ${formatDateTime(expense.dateTimeMillis)}",
        tone = MetricTone.Negative,
        emphasizeValue = false,
    )
}

@Composable
private fun SaleCard(record: SaleRecord) {
    val currency = LocalCurrency.current
    val noteText = record.sale.note?.takeIf { it.isNotBlank() } ?: t("No note", "ไม่มีหมายเหตุ")
    MetricCard(
        title = "${record.staffName} | ${record.serviceName}",
        value = "${formatMoney(record.sale.finalPrice, currency)} | $noteText | ${record.sale.paymentMethod} | ${formatDateTime(record.sale.dateTimeMillis)}",
        tone = MetricTone.Positive,
        emphasizeValue = false,
    )
}

@Composable
private fun EditableStaffCard(
    member: StaffMemberEntity,
    jobs: Int,
    onUpdateStaff: suspend (Int, String, String, String, String) -> String,
    onDeleteStaff: (Int) -> Unit,
) {
    var name by remember(member.id) { mutableStateOf(member.name) }
    var payout by remember(member.id) { mutableStateOf(member.payoutPercent.toString()) }
    var role by remember(member.id) { mutableStateOf(member.role) }
    var notes by remember(member.id) { mutableStateOf(member.notes ?: "") }
    var status by remember(member.id) { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val staffFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedLabelColor = TextMuted,
        unfocusedLabelColor = TextMuted,
        focusedBorderColor = BorderBase,
        unfocusedBorderColor = BorderBase.copy(alpha = 0.7f),
        cursorColor = MaterialTheme.colorScheme.onSurface,
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = t("Therapist:", "หมอนวด:") + " ${member.name}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(t("Jobs:", "งาน:") + " $jobs", color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(t("Name", "ชื่อ")) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = staffFieldColors,
            )
            OutlinedTextField(
                value = payout,
                onValueChange = { payout = it },
                label = { Text(t("Rate (%)", "เรท (%)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = staffFieldColors,
            )
            OutlinedTextField(
                value = role,
                onValueChange = { role = it },
                label = { Text(t("Role", "ตำแหน่ง")) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = staffFieldColors,
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(t("Notes", "หมายเหตุ")) },
                modifier = Modifier.fillMaxWidth(),
                colors = staffFieldColors,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryActionButton(
                    onClick = {
                        scope.launch {
                            status = onUpdateStaff(member.id, name, payout, role, notes)
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(t("Update", "อัปเดต"))
                }
                PrimaryActionButton(
                    onClick = { onDeleteStaff(member.id) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(t("Delete", "ลบ"))
                }
            }
            if (status.isNotBlank()) {
                Text(text = localizedStatus(status), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SeasonTypesEditor(
    types: List<String>,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
) {
    var newType by rememberSaveable { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            types.forEach { type ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(seasonTagLabel(type), color = MaterialTheme.colorScheme.onSurface)
                    if (types.size > 1) {
                        TextButton(
                            onClick = { onRemove(type) },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                        ) {
                            Text(t("Remove", "ลบ"), color = ExpenseRed400)
                        }
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = newType,
                    onValueChange = { newType = it },
                    label = { Text(t("New season type", "ประเภทฤดูกาลใหม่")) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                PrimaryActionButton(onClick = {
                    onAdd(newType)
                    newType = ""
                }) {
                    Text(t("Add", "เพิ่ม"))
                }
            }
        }
    }
}

@Composable
private fun AddServiceCard(
    onAddService: suspend (String, String, String) -> String,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("") }
    var duration by rememberSaveable { mutableStateOf("60") }
    var statusText by rememberSaveable { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(t("Add a therapy", "เพิ่มทรีตเมนต์"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(t("Therapy name", "ชื่อทรีตเมนต์")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text(t("Price", "ราคา")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text(t("Minutes", "นาที")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
            PrimaryActionButton(
                onClick = {
                    scope.launch {
                        statusText = onAddService(name, price, duration)
                        if (statusText == "Therapy added.") {
                            name = ""
                            price = ""
                            duration = "60"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(t("Add Therapy", "เพิ่มทรีตเมนต์"))
            }
            if (statusText.isNotBlank()) {
                Text(localizedStatus(statusText), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun EditableServiceRateCard(
    service: ServiceEntity,
    onUpdateServiceRate: suspend (Int, String) -> String,
    onDeleteService: (Int) -> Unit,
) {
    var rateText by remember(service.id) { mutableStateOf(service.standardPrice.toString()) }
    var statusText by remember(service.id) { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val currency = LocalCurrency.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(service.name)
                Text(t("Current:", "ปัจจุบัน:") + " ${formatMoney(service.standardPrice, currency)}", style = MoneyBodyStyle, color = IncomeTeal400)
                if (statusText.isNotBlank()) {
                    Text(localizedStatus(statusText), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(
                    onClick = { onDeleteService(service.id) },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                ) {
                    Text(t("Remove", "ลบ"), color = ExpenseRed400)
                }
            }
            OutlinedTextField(
                value = rateText,
                onValueChange = { rateText = it },
                label = { Text(t("Rate", "เรท"), color = IncomeTeal400) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = MoneyBodyStyle.copy(color = IncomeTeal400),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = IncomeTeal400,
                    unfocusedBorderColor = IncomeTeal400.copy(alpha = 0.6f),
                    focusedLabelColor = IncomeTeal400,
                    unfocusedLabelColor = IncomeTeal400,
                    cursorColor = IncomeTeal400,
                ),
                singleLine = true,
                modifier = Modifier.width(110.dp),
            )
            PrimaryActionButton(onClick = {
                scope.launch {
                    statusText = onUpdateServiceRate(service.id, rateText)
                }
            }) {
                Text(t("Save", "บันทึก"))
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    tone: MetricTone = MetricTone.Neutral,
    emphasizeValue: Boolean = true,
) {
    val valueColor = when (tone) {
        MetricTone.Positive -> IncomeTeal400
        MetricTone.Negative -> ExpenseRed400
        MetricTone.Warning -> Amber600
        MetricTone.Neutral -> MaterialTheme.colorScheme.onSurface
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = if (emphasizeValue) MoneyLargeStyle else MoneyBodyStyle,
                color = if (tone == MetricTone.Neutral && !emphasizeValue) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    valueColor
                },
            )
        }
    }
}

@Composable
private fun BreakdownCard(
    title: String,
    rows: List<String>,
    tone: MetricTone = MetricTone.Neutral,
) {
    val textColor = when (tone) {
        MetricTone.Warning -> Amber600
        MetricTone.Positive -> IncomeTeal400
        MetricTone.Negative -> ExpenseRed400
        MetricTone.Neutral -> MaterialTheme.colorScheme.onSurface
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = textColor)
            if (rows.isEmpty()) {
                Text(t("No data for this range.", "ไม่มีข้อมูลสำหรับช่วงนี้"), color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                rows.forEach { row ->
                    Text(row, style = MoneyBodyStyle, color = textColor)
                }
            }
        }
    }
}

@Composable
private fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = ExpenseRed400)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(t("Cancel", "ยกเลิก"))
            }
        },
    )
}

@Composable
private fun PrimaryActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Teal600,
            contentColor = Teal50,
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp,
            disabledElevation = 0.dp,
        ),
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectionField(
    label: String,
    value: String,
    options: List<Pair<Int, String>>,
    onSelect: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            trailingIcon = {
                TextButton(onClick = { expanded = true }) {
                    Text(t("Choose", "เลือก"), color = Teal600)
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.second) },
                    onClick = {
                        onSelect(option.first)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun SeasonRow(
    monthNumber: Int,
    selectedTag: String,
    allowedTags: List<String>,
    onTagSelected: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = monthLabel(monthNumber),
                style = MaterialTheme.typography.bodyLarge,
                color = seasonColorForMonth(monthNumber),
            )
            Box {
                TextButton(onClick = { expanded = true }) {
                    Text(
                        seasonTagLabel(selectedTag),
                        color = when (selectedTag) {
                            "High" -> IncomeTeal400
                            "Shoulder" -> Amber600
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    allowedTags.forEach { tag ->
                        DropdownMenuItem(
                            text = { Text(seasonTagLabel(tag)) },
                            onClick = {
                                onTagSelected(tag)
                                expanded = false
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun monthLabel(monthNumber: Int): String {
    return when (monthNumber) {
        1 -> t("January", "มกราคม")
        2 -> t("February", "กุมภาพันธ์")
        3 -> t("March", "มีนาคม")
        4 -> t("April", "เมษายน")
        5 -> t("May", "พฤษภาคม")
        6 -> t("June", "มิถุนายน")
        7 -> t("July", "กรกฎาคม")
        8 -> t("August", "สิงหาคม")
        9 -> t("September", "กันยายน")
        10 -> t("October", "ตุลาคม")
        11 -> t("November", "พฤศจิกายน")
        12 -> t("December", "ธันวาคม")
        else -> t("Month", "เดือน") + " $monthNumber"
    }
}

@Composable
private fun seasonColorForMonth(monthNumber: Int): Color {
    return when (monthNumber) {
        1, 2, 3, 4, 7, 8, 12 -> IncomeTeal400
        5, 6, 9 -> Amber600
        10, 11 -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}

@Composable
private fun reportRangeLabel(range: ReportRange): String {
    return when (range) {
        ReportRange.DAY -> t("Day", "วัน")
        ReportRange.WEEK -> t("Week", "สัปดาห์")
        ReportRange.MONTH -> t("Month", "เดือน")
        ReportRange.YEAR -> t("Year", "ปี")
    }
}

@Composable
private fun seasonTagLabel(tag: String): String {
    return when (tag) {
        "High" -> t("High", "สูง")
        "Shoulder" -> t("Shoulder", "กลาง")
        "Low" -> t("Low", "ต่ำ")
        else -> tag
    }
}

@Composable
private fun categoryLabel(category: String): String {
    return when (category) {
        "Rent" -> t("Rent", "ค่าเช่า")
        "Utilities" -> t("Utilities", "ค่าสาธารณูปโภค")
        "Electricity" -> t("Electricity", "ค่าไฟฟ้า")
        "Water" -> t("Water", "ค่าน้ำ")
        "Laundry" -> t("Laundry", "ค่าซักผ้า")
        "Supplies" -> t("Supplies", "อุปกรณ์")
        "Oils / Consumables" -> t("Oils / Consumables", "น้ำมัน / วัสดุสิ้นเปลือง")
        "Salary" -> t("Salary", "เงินเดือน")
        "Repairs" -> t("Repairs", "ค่าซ่อม")
        "Marketing" -> t("Marketing", "การตลาด")
        "Transport" -> t("Transport", "การขนส่ง")
        "Miscellaneous" -> t("Miscellaneous", "เบ็ดเตล็ด")
        else -> category
    }
}

@Composable
private fun therapyLabel(serviceName: String): String {
    return when (serviceName) {
        "Traditional Thai Massage" -> t("Traditional Thai Massage", "นวดแผนไทย")
        "Oil Massage" -> t("Oil Massage", "นวดน้ำมัน")
        "Foot Massage" -> t("Foot Massage", "นวดเท้า")
        "Head & Shoulders Massage" -> t("Head & Shoulders Massage", "นวดศีรษะและไหล่")
        "Coconut Oil Massage" -> t("Coconut Oil Massage", "นวดน้ำมันมะพร้าว")
        "Aroma Massage" -> t("Aroma Massage", "นวดอโรม่า")
        "Aloe Vera Massage" -> t("Aloe Vera Massage", "นวดว่านหางจระเข้")
        "Hot Stone Massage" -> t("Hot Stone Massage", "นวดหินร้อน")
        "Relax Package" -> t("Relax Package", "แพ็กเกจผ่อนคลาย")
        "Full Relax Package" -> t("Full Relax Package", "แพ็กเกจผ่อนคลายเต็มรูปแบบ")
        else -> serviceName
    }
}

private fun formatMoney(amount: Int, currencyCode: String): String {
    return try {
        val formatter = NumberFormat.getCurrencyInstance().apply {
            currency = Currency.getInstance(currencyCode)
            maximumFractionDigits = 0
        }
        formatter.format(amount)
    } catch (e: IllegalArgumentException) {
        "$currencyCode ${NumberFormat.getIntegerInstance().format(amount)}"
    }
}

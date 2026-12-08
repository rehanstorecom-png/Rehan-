package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.FinanceEntry
import com.example.ui.InnerSpaceUiState
import com.example.ui.InnerSpaceViewModel
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.SpaceCard
import java.util.Locale

@Composable
fun FinanceScreen(
  state: InnerSpaceUiState,
  viewModel: InnerSpaceViewModel,
) {
  val entries = state.data.financeEntries
  val cur = state.prefs.currencySymbol
  val income = entries.filter { it.entryType == "INCOME" }.sumOf { it.amount }
  val expenses = entries.filter { it.entryType == "EXPENSE" }.sumOf { it.amount }
  val savings = entries.filter { it.entryType == "SAVINGS" }.sumOf { it.amount }
  val budget = state.prefs.monthlyBudget
  val budgetUsage = if (budget <= 0.0) 0f else (expenses / budget).toFloat().coerceIn(0f, 1f)

  val categoryTotals =
    entries.filter { it.entryType == "EXPENSE" }.groupBy { it.category }.mapValues { (_, list) ->
      list.sumOf { it.amount }
    }

  var showAddEntry by remember { mutableStateOf(false) }
  var showBudgetDialog by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      SpaceCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Personal Finance", style = MaterialTheme.typography.titleLarge)
            Text(
              "Income, Expenses, Savings & Monthly Budget",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Button(
            onClick = { showAddEntry = true },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("finance_add_button"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = "Add entry")
            Spacer(Modifier.width(6.dp))
            Text("Entry")
          }
        }
        Spacer(Modifier.height(12.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FinanceMetricBox("Income", "$cur${formatMoney(income)}", Modifier.weight(1f))
          FinanceMetricBox("Expenses", "$cur${formatMoney(expenses)}", Modifier.weight(1f))
          FinanceMetricBox("Savings", "$cur${formatMoney(savings)}", Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            "Monthly Budget: $cur${formatMoney(expenses)} / $cur${formatMoney(budget)}",
            style = MaterialTheme.typography.labelLarge,
          )
          TextButton(onClick = { showBudgetDialog = true }) { Text("Edit Budget") }
        }
        LinearProgressIndicator(progress = { budgetUsage }, modifier = Modifier.fillMaxWidth())
      }
    }

    if (categoryTotals.isNotEmpty()) {
      item {
        SpaceCard {
          Text("Expense Categories Summary", style = MaterialTheme.typography.titleMedium)
          Spacer(Modifier.height(8.dp))
          categoryTotals.forEach { (cat, sum) ->
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(cat, style = MaterialTheme.typography.bodyMedium)
              Text("$cur${formatMoney(sum)}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
          }
        }
      }
    }

    if (entries.isEmpty()) {
      item {
        EmptyStateBanner(
          icon = Icons.Filled.AccountBalanceWallet,
          title = "No transactions recorded",
          hint = "Log income, daily expenses, and savings privately without linking bank accounts.",
          actionLabel = "Add Transaction",
          onAction = { showAddEntry = true },
        )
      }
    } else {
      items(entries, key = { it.id }) { entry ->
        SpaceCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(entry.title, style = MaterialTheme.typography.titleMedium)
              Text(
                "${entry.entryType} • ${entry.category} • ${entry.dateIso}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = (if (entry.entryType == "EXPENSE") "-" else "+") + "$cur${formatMoney(entry.amount)}",
                style = MaterialTheme.typography.titleMedium,
                color = if (entry.entryType == "EXPENSE") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
              )
              IconButton(onClick = { viewModel.deleteFinanceEntry(entry) }) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete finance entry")
              }
            }
          }
        }
      }
    }
  }

  if (showAddEntry) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var entryType by remember { mutableStateOf("EXPENSE") }
    var category by remember { mutableStateOf("Food") }

    AlertDialog(
      onDismissRequest = { showAddEntry = false },
      title = { Text("Add Finance Entry") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title / Description") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("finance_title_input"),
          )
          OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it },
            label = { Text("Amount") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("INCOME", "EXPENSE", "SAVINGS").forEach { t ->
              FilterChip(selected = entryType == t, onClick = { entryType = t }, label = { Text(t) })
            }
          }
          Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Food", "Transport", "Education", "Bills", "Gear", "Salary", "General").forEach { c ->
              FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
            }
          }
        }
      },
      confirmButton = {
        Button(onClick = {
          val amt = amountText.toDoubleOrNull() ?: 0.0
          if (title.isNotBlank() && amt > 0.0) {
            viewModel.saveFinanceEntry(
              FinanceEntry(
                title = title.trim(),
                amount = amt,
                entryType = entryType,
                category = category,
                dateIso = viewModel.todayIso(),
              )
            )
            showAddEntry = false
          }
        }) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { showAddEntry = false }) { Text("Cancel") } },
      shape = RoundedCornerShape(22.dp),
    )
  }

  if (showBudgetDialog) {
    var budgetText by remember { mutableStateOf(state.prefs.monthlyBudget.toString()) }
    var currency by remember { mutableStateOf(state.prefs.currencySymbol) }
    AlertDialog(
      onDismissRequest = { showBudgetDialog = false },
      title = { Text("Monthly Budget") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = budgetText, onValueChange = { budgetText = it }, label = { Text("Monthly limit") }, singleLine = true)
          OutlinedTextField(value = currency, onValueChange = { currency = it }, label = { Text("Currency symbol ($, Rs, ₹)") }, singleLine = true)
        }
      },
      confirmButton = {
        Button(onClick = {
          viewModel.updateMonthlyBudget(budgetText.toDoubleOrNull() ?: 1500.0, currency.trim())
          showBudgetDialog = false
        }) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { showBudgetDialog = false }) { Text("Cancel") } },
    )
  }
}

@Composable
private fun FinanceMetricBox(label: String, value: String, modifier: Modifier = Modifier) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Spacer(Modifier.height(2.dp))
      Text(value, style = MaterialTheme.typography.titleMedium)
    }
  }
}

private fun formatMoney(value: Double): String = String.format(Locale.US, "%.2f", value)

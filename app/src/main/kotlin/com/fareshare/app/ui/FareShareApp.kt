package com.fareshare.app.ui

import android.content.Context
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fareshare.app.ui.components.AestheticBackdrop
import com.fareshare.app.ui.screens.HistoryScreen
import com.fareshare.app.ui.screens.HomeScreen
import com.fareshare.app.ui.screens.LogRideSheet
import com.fareshare.app.ui.screens.SetupScreen
import com.fareshare.app.ui.screens.SpendScreen
import com.fareshare.app.ui.theme.LocalAccentColors
import com.fareshare.app.ui.theme.ThemePreference

@Composable
fun FareShareApp(
  themePreference: ThemePreference,
  onCycleTheme: () -> Unit,
  context: Context = LocalContext.current,
  viewModel: FareShareViewModel = viewModel(factory = FareShareViewModel.Factory(context)),
) {
  val uiState by viewModel.uiState.collectAsState()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState.snackbarMessage) {
    val msg = uiState.snackbarMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearSnackbar()
    }
  }

  val accents = LocalAccentColors.current
  val dockShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

  AestheticBackdrop {
    Scaffold(
      containerColor = Color.Transparent,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      floatingActionButton = {
        if (uiState.currentTab != AppTab.SETUP) {
          ExtendedFloatingActionButton(
            onClick = { viewModel.openNewRideSheet(isSolo = false) },
            shape = RoundedCornerShape(50),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            icon = { Icon(Icons.Outlined.Add, contentDescription = "Log Ride") },
            text = { Text("Log Ride", fontWeight = FontWeight.ExtraBold) },
          )
        }
      },
      bottomBar = {
        NavigationBar(
          containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
          modifier = Modifier
            .clip(dockShape)
            .border(1.dp, accents.cardBorder.copy(alpha = 0.7f), dockShape),
        ) {
        AppTab.entries.forEach { tab ->
          val selected = uiState.currentTab == tab
          NavigationBarItem(
            selected = selected,
            onClick = { viewModel.selectTab(tab) },
            icon = {
              val icon = when (tab) {
                AppTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                AppTab.HISTORY -> if (selected) Icons.Filled.History else Icons.Outlined.History
                AppTab.SPEND ->
                  if (selected) Icons.Filled.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
                AppTab.SETUP -> if (selected) Icons.Filled.Tune else Icons.Outlined.Tune
              }
              Icon(imageVector = icon, contentDescription = tab.label)
            },
            label = {
              Text(
                text = tab.label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              )
            },
          )
        }
      }
    },
  ) { innerPadding ->
    if (!uiState.isLoaded) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator()
      }
    } else {
      when (uiState.currentTab) {
        AppTab.HOME -> HomeScreen(
          snapshot = uiState.snapshot,
          themePreference = themePreference,
          onCycleTheme = onCycleTheme,
          onLogSharedRide = { viewModel.openNewRideSheet(isSolo = false) },
          onLogSoloRide = { viewModel.openNewRideSheet(isSolo = true) },
          onOpenHistory = { viewModel.selectTab(AppTab.HISTORY) },
          onOpenSpend = { viewModel.selectTab(AppTab.SPEND) },
          onOpenSetup = { viewModel.selectTab(AppTab.SETUP) },
          onEditRide = { viewModel.openEditRideSheet(it) },
          modifier = Modifier.padding(innerPadding),
        )

        AppTab.HISTORY -> HistoryScreen(
          snapshot = uiState.snapshot,
          filterMode = uiState.historyFilterMode,
          riderFilterId = uiState.historyRiderFilterId,
          monthFilter = uiState.historyMonthFilter,
          onSelectFilterMode = viewModel::setHistoryFilterMode,
          onSelectRiderFilter = viewModel::setHistoryRiderFilter,
          onSelectMonthFilter = viewModel::setHistoryMonthFilter,
          onEditRide = viewModel::openEditRideSheet,
          onDeleteRide = viewModel::deleteRide,
          modifier = Modifier.padding(innerPadding),
        )

        AppTab.SPEND -> SpendScreen(
          snapshot = uiState.snapshot,
          selectedMonth = uiState.spendMonth,
          onPrevMonth = { viewModel.shiftSpendMonth(-1) },
          onNextMonth = { viewModel.shiftSpendMonth(1) },
          onJumpToCurrentMonth = viewModel::resetSpendMonthToCurrent,
          modifier = Modifier.padding(innerPadding),
        )

        AppTab.SETUP -> SetupScreen(
          snapshot = uiState.snapshot,
          onAddPreset = viewModel::addPreset,
          onUpdatePreset = viewModel::updatePreset,
          onSetDefaultPreset = viewModel::setDefaultPreset,
          onDeletePreset = viewModel::deletePreset,
          onAddRider = viewModel::addRider,
          onUpdateRider = viewModel::updateRider,
          modifier = Modifier.padding(innerPadding),
        )
      }
    }
  }
  }

  val activeDraft = uiState.rideDraft
  if (activeDraft != null) {
    LogRideSheet(
      draft = activeDraft,
      snapshot = uiState.snapshot,
      onDismiss = viewModel::dismissRideSheet,
      onChangeMode = viewModel::updateDraftMode,
      onChangeDate = viewModel::updateDraftDate,
      onSelectPreset = viewModel::selectDraftPreset,
      onEnableCustomFare = viewModel::enableDraftCustomFare,
      onChangeCustomAmount = viewModel::updateDraftCustomAmount,
      onChangeCustomLabel = viewModel::updateDraftCustomLabel,
      onToggleParticipant = viewModel::toggleDraftParticipant,
      onSelectPayer = viewModel::selectDraftPayer,
      onChangeNote = viewModel::updateDraftNote,
      onAddRiderInline = viewModel::addRiderInlineForDraft,
      onSaveNewPresetInline = { label, amount ->
        viewModel.addPreset(label = label, amount = amount, iconKey = "auto", makeDefault = false)
      },
      onCommit = viewModel::commitRideDraft,
    )
  }
}

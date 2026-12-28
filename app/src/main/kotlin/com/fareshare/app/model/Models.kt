package com.fareshare.app.model

import java.text.DecimalFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

data class Rider(
  val id: Long,
  val name: String,
  val isMe: Boolean,
  val isActive: Boolean = true,
  val avatarColorHex: Long = 0xFF00668A,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

data class FarePreset(
  val id: Long,
  val label: String,
  val amount: Double,
  val iconKey: String = "auto",
  val isDefault: Boolean = false,
  val sortOrder: Int = 0,
)

data class RideEntry(
  val id: Long,
  val dateIso: String, // YYYY-MM-DD
  val createdAtMillis: Long,
  val isSolo: Boolean,
  val payerId: Long,
  val participantIds: List<Long>,
  val amount: Double,
  val presetLabel: String,
  val note: String = "",
)

data class RiderSuggestion(
  val rider: Rider,
  val reason: String,
  val ridesSinceLastPaid: Int,
)

data class RiderStats(
  val rider: Rider,
  val sharedRidesJoined: Int,
  val sharedTimesPaid: Int,
  val totalPaidInShared: Double,
  val lastPaidDateIso: String?,
)

data class StackBrick(
  val rideId: Long,
  val payerId: Long,
  val payerName: String,
  val amount: Double,
  val dateIso: String,
  val presetLabel: String,
)

data class PayStackColumn(
  val key: String,
  val title: String,
  val isGroupedOccasional: Boolean,
  val primaryRider: Rider?,
  val contributorNames: List<String>,
  val bricks: List<StackBrick>,
  val windowEntryCount: Int,
) {
  val paidCount: Int
    get() = bricks.size

  val totalAmountPaid: Double
    get() = bricks.sumOf { it.amount }
}

data class PresetSpendItem(
  val label: String,
  val amount: Double,
  val count: Int,
)

data class MonthlySpendSummary(
  val yearMonth: YearMonth,
  val totalSpentByMe: Double,
  val sharedSpentByMe: Double,
  val soloSpentByMe: Double,
  val sharedRidesPaidByMeCount: Int,
  val sharedRidesJoinedByMeCount: Int,
  val soloRidesCount: Int,
  val spendByPreset: List<PresetSpendItem>,
)

data class FareShareSnapshot(
  val riders: List<Rider> = emptyList(),
  val presets: List<FarePreset> = emptyList(),
  val rides: List<RideEntry> = emptyList(),
) {
  val meRider: Rider?
    get() = riders.firstOrNull { it.isMe } ?: riders.firstOrNull()

  val activeRiders: List<Rider>
    get() = riders.filter { it.isActive }

  val defaultPreset: FarePreset?
    get() = presets.firstOrNull { it.isDefault } ?: presets.firstOrNull()
}

enum class HistoryFilterMode(val label: String) {
  ALL("All"),
  SHARED("Shared"),
  SOLO("Solo"),
  PAID_BY_ME("Paid by Me"),
}

object Formatters {
  private val rupeeFormatter = DecimalFormat("#,##,##0.##")
  private val shortDateFormatter = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH)
  private val fullDateFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH)
  private val monthTitleFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)
  private val shortMonthFormatter = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH)

  fun formatRupees(amount: Double): String {
    return "₹${rupeeFormatter.format(amount)}"
  }

  fun formatCleanNumber(amount: Double): String {
    return if (amount % 1.0 == 0.0) {
      amount.toLong().toString()
    } else {
      DecimalFormat("0.##").format(amount)
    }
  }

  fun formatFriendlyDate(dateIso: String, today: LocalDate = LocalDate.now()): String {
    val parsed = runCatching { LocalDate.parse(dateIso) }.getOrNull() ?: return dateIso
    return when (parsed) {
      today -> "Today • ${parsed.format(shortDateFormatter)}"
      today.minusDays(1) -> "Yesterday • ${parsed.format(shortDateFormatter)}"
      else -> if (parsed.year == today.year) {
        parsed.format(shortDateFormatter)
      } else {
        parsed.format(fullDateFormatter)
      }
    }
  }

  fun formatRelativeOrShortDate(dateIso: String, today: LocalDate = LocalDate.now()): String {
    val parsed = runCatching { LocalDate.parse(dateIso) }.getOrNull() ?: return dateIso
    return when (parsed) {
      today -> "Today"
      today.minusDays(1) -> "Yesterday"
      else -> if (parsed.year == today.year) {
        parsed.format(shortDateFormatter)
      } else {
        parsed.format(fullDateFormatter)
      }
    }
  }

  fun formatMonthTitle(yearMonth: YearMonth): String = yearMonth.format(monthTitleFormatter)

  fun formatShortMonth(yearMonth: YearMonth): String = yearMonth.format(shortMonthFormatter)
}

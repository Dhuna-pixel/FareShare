package com.fareshare.app.domain

import com.fareshare.app.model.MonthlySpendSummary
import com.fareshare.app.model.PayStackColumn
import com.fareshare.app.model.PresetSpendItem
import com.fareshare.app.model.RideEntry
import com.fareshare.app.model.Rider
import com.fareshare.app.model.RiderStats
import com.fareshare.app.model.RiderSuggestion
import com.fareshare.app.model.StackBrick
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.max

object FareShareCalculator {

  const val STACK_WINDOW_LIMIT = 30

  private val newestFirstComparator =
    compareByDescending<RideEntry> { it.dateIso }
      .thenByDescending { it.createdAtMillis }
      .thenByDescending { it.id }

  fun sortRidesNewestFirst(rides: List<RideEntry>): List<RideEntry> =
    rides.sortedWith(newestFirstComparator)

  /**
   * Returns the most recent SHARED ride, ignoring solo rides so solo commutes
   * never disturb shared turn rotation.
   */
  fun findLastSharedRide(rides: List<RideEntry>): RideEntry? =
    rides.asSequence().filter { !it.isSolo }.sortedWith(newestFirstComparator).firstOrNull()

  /**
   * Suggests whose turn it is to pay next among [candidateRiders], based strictly on
   * shared rides (`!isSolo`).
   */
  fun suggestNextPayer(
    candidateRiders: List<Rider>,
    allRides: List<RideEntry>,
  ): RiderSuggestion? {
    if (candidateRiders.isEmpty()) return null

    val sharedNewestFirst =
      allRides.filter { !it.isSolo }.sortedWith(newestFirstComparator)

    if (sharedNewestFirst.isEmpty()) {
      val first = candidateRiders.first()
      return RiderSuggestion(
        rider = first,
        reason = "First shared ride — kick off the rotation",
        ridesSinceLastPaid = 0,
      )
    }

    data class Metrics(
      val rider: Rider,
      val joinedCount: Int,
      val paidCount: Int,
      val ridesSinceLastPaid: Int,
      val lastPaidIndex: Int, // higher = paid longer ago; Int.MAX_VALUE = never paid
    )

    val metricsList = candidateRiders.map { rider ->
      var joined = 0
      var paid = 0
      var sinceLastPaid = 0
      var hitLastPaid = false
      var lastPaidIndex = Int.MAX_VALUE

      sharedNewestFirst.forEachIndexed { index, ride ->
        val participated = rider.id in ride.participantIds || ride.payerId == rider.id
        val wasPayer = ride.payerId == rider.id

        if (participated) {
          joined++
          if (!hitLastPaid) {
            if (wasPayer) {
              hitLastPaid = true
              lastPaidIndex = index
            } else {
              sinceLastPaid++
            }
          }
        }
        if (wasPayer) {
          paid++
          if (!hitLastPaid) {
            hitLastPaid = true
            lastPaidIndex = index
          }
        }
      }

      Metrics(
        rider = rider,
        joinedCount = joined,
        paidCount = paid,
        ridesSinceLastPaid = sinceLastPaid,
        lastPaidIndex = lastPaidIndex,
      )
    }

    val lastPayerId = sharedNewestFirst.firstOrNull()?.payerId

    val chosen = metricsList.sortedWith(
      Comparator { a, b ->
        // 1. Riders who joined shared rides and have NEVER paid come first
        val aNeverPaidWithRides = a.paidCount == 0 && a.joinedCount > 0
        val bNeverPaidWithRides = b.paidCount == 0 && b.joinedCount > 0
        if (aNeverPaidWithRides != bNeverPaidWithRides) {
          return@Comparator if (aNeverPaidWithRides) -1 else 1
        }

        // 2. Most shared rides joined since last paying
        if (a.ridesSinceLastPaid != b.ridesSinceLastPaid) {
          return@Comparator b.ridesSinceLastPaid.compareTo(a.ridesSinceLastPaid)
        }

        // 3. Avoid picking the person who literally paid the very last shared ride if others exist
        val aWasLastPayer = a.rider.id == lastPayerId
        val bWasLastPayer = b.rider.id == lastPayerId
        if (aWasLastPayer != bWasLastPayer) {
          return@Comparator if (aWasLastPayer) 1 else -1
        }

        // 4. Lowest pay-to-join ratio
        val aRatio = a.paidCount.toDouble() / max(1, a.joinedCount).toDouble()
        val bRatio = b.paidCount.toDouble() / max(1, b.joinedCount).toDouble()
        if (aRatio != bRatio) {
          return@Comparator aRatio.compareTo(bRatio)
        }

        // 5. Paid longest ago
        if (a.lastPaidIndex != b.lastPaidIndex) {
          return@Comparator b.lastPaidIndex.compareTo(a.lastPaidIndex)
        }

        // 6. Stable creation order
        a.rider.createdAtMillis.compareTo(b.rider.createdAtMillis)
      }
    ).first()

    val reason = when {
      chosen.paidCount == 0 && chosen.joinedCount > 0 -> {
        val word = if (chosen.joinedCount == 1) "ride" else "rides"
        "Joined ${chosen.joinedCount} shared $word • hasn't paid yet"
      }
      chosen.ridesSinceLastPaid > 0 -> {
        val word = if (chosen.ridesSinceLastPaid == 1) "ride" else "rides"
        "Hasn't paid in ${chosen.ridesSinceLastPaid} shared $word"
      }
      chosen.joinedCount == 0 -> {
        "New rider • hasn't paid yet"
      }
      else -> {
        "Next in rotation (paid ${chosen.paidCount}/${chosen.joinedCount} rides)"
      }
    }

    return RiderSuggestion(
      rider = chosen.rider,
      reason = reason,
      ridesSinceLastPaid = chosen.ridesSinceLastPaid,
    )
  }

  /**
   * Computes total monthly out-of-pocket spend for [meRiderId] in [yearMonth],
   * summing BOTH solo commutes and shared commutes where [meRiderId] paid.
   */
  fun computeMonthlySpend(
    meRiderId: Long,
    yearMonth: YearMonth,
    allRides: List<RideEntry>,
  ): MonthlySpendSummary {
    val monthRides = allRides.filter { ride ->
      val date = runCatching { LocalDate.parse(ride.dateIso) }.getOrNull()
      date != null && YearMonth.from(date) == yearMonth
    }

    val soloRides = monthRides.filter { ride ->
      ride.isSolo && (ride.payerId == meRiderId || meRiderId in ride.participantIds)
    }
    val sharedPaidByMe = monthRides.filter { ride ->
      !ride.isSolo && ride.payerId == meRiderId
    }
    val sharedJoinedByMe = monthRides.filter { ride ->
      !ride.isSolo && (meRiderId in ride.participantIds || ride.payerId == meRiderId)
    }

    val soloSpent = soloRides.sumOf { it.amount }
    val sharedSpent = sharedPaidByMe.sumOf { it.amount }
    val totalSpent = soloSpent + sharedSpent

    val myPaidRides = soloRides + sharedPaidByMe
    val spendByPreset = myPaidRides
      .groupBy { it.presetLabel.trim().ifEmpty { "Custom Fare" } }
      .map { (label, list) ->
        PresetSpendItem(
          label = label,
          amount = list.sumOf { it.amount },
          count = list.size,
        )
      }
      .sortedWith(compareByDescending<PresetSpendItem> { it.amount }.thenBy { it.label })

    return MonthlySpendSummary(
      yearMonth = yearMonth,
      totalSpentByMe = totalSpent,
      sharedSpentByMe = sharedSpent,
      soloSpentByMe = soloSpent,
      sharedRidesPaidByMeCount = sharedPaidByMe.size,
      sharedRidesJoinedByMeCount = sharedJoinedByMe.size,
      soloRidesCount = soloRides.size,
      spendByPreset = spendByPreset,
    )
  }

  /**
   * Computes lifetime shared-ride fairness stats per rider.
   */
  fun computeRiderStats(
    riders: List<Rider>,
    allRides: List<RideEntry>,
  ): List<RiderStats> {
    val sharedNewestFirst = allRides.filter { !it.isSolo }.sortedWith(newestFirstComparator)

    return riders.map { rider ->
      var joined = 0
      var paid = 0
      var totalPaidAmount = 0.0
      var lastPaidDate: String? = null

      for (ride in sharedNewestFirst) {
        val participated = rider.id in ride.participantIds || ride.payerId == rider.id
        if (participated) joined++
        if (ride.payerId == rider.id) {
          paid++
          totalPaidAmount += ride.amount
          if (lastPaidDate == null) {
            lastPaidDate = ride.dateIso
          }
        }
      }

      RiderStats(
        rider = rider,
        sharedRidesJoined = joined,
        sharedTimesPaid = paid,
        totalPaidInShared = totalPaidAmount,
        lastPaidDateIso = lastPaidDate,
      )
    }
  }

  /**
   * Builds fun pay-contribution stacks strictly from SHARED rides (`!isSolo`):
   * - Individual stack for every daily commuter (`isActive || isMe`), tracking their last
   *   [windowLimit] (30) shared ride entries so height differences stay visible indefinitely.
   * - Single grouped stack combining all occasional / non-daily commuters (`!isActive && !isMe`),
   *   tracking the last [windowLimit] (30) shared ride entries involving them, and included ONLY
   *   when at least one payment brick exists in that grouped stack.
   */
  fun computePayStacks(
    riders: List<Rider>,
    allRides: List<RideEntry>,
    windowLimit: Int = STACK_WINDOW_LIMIT,
  ): List<PayStackColumn> {
    if (riders.isEmpty()) return emptyList()

    val sharedNewestFirst = allRides.filter { !it.isSolo }.sortedWith(newestFirstComparator)
    val ridersById = riders.associateBy { it.id }

    val dailyRiders = riders.filter { it.isActive || it.isMe }
    val occasionalRiders = riders.filter { !it.isActive && !it.isMe }

    val columns = mutableListOf<PayStackColumn>()

    for (rider in dailyRiders) {
      val personWindowNewestFirst = sharedNewestFirst
        .filter { ride -> rider.id in ride.participantIds || ride.payerId == rider.id }
        .take(windowLimit)

      val chronologicalWindow = personWindowNewestFirst.asReversed()
      val bricks = chronologicalWindow
        .filter { it.payerId == rider.id }
        .map { ride ->
          StackBrick(
            rideId = ride.id,
            payerId = rider.id,
            payerName = rider.name,
            amount = ride.amount,
            dateIso = ride.dateIso,
            presetLabel = ride.presetLabel,
          )
        }

      columns.add(
        PayStackColumn(
          key = "daily_${rider.id}",
          title = rider.name,
          isGroupedOccasional = false,
          primaryRider = rider,
          contributorNames = listOf(rider.name),
          bricks = bricks,
          windowEntryCount = chronologicalWindow.size,
        )
      )
    }

    if (occasionalRiders.isNotEmpty()) {
      val occasionalIds = occasionalRiders.map { it.id }.toSet()
      val groupWindowNewestFirst = sharedNewestFirst
        .filter { ride ->
          ride.payerId in occasionalIds || ride.participantIds.any { it in occasionalIds }
        }
        .take(windowLimit)

      val chronologicalWindow = groupWindowNewestFirst.asReversed()
      val groupBricks = chronologicalWindow
        .filter { it.payerId in occasionalIds }
        .map { ride ->
          val payerName = ridersById[ride.payerId]?.name ?: "Guest"
          StackBrick(
            rideId = ride.id,
            payerId = ride.payerId,
            payerName = payerName,
            amount = ride.amount,
            dateIso = ride.dateIso,
            presetLabel = ride.presetLabel,
          )
        }

      if (groupBricks.isNotEmpty()) {
        columns.add(
          PayStackColumn(
            key = "occasional_group",
            title = "Others",
            isGroupedOccasional = true,
            primaryRider = null,
            contributorNames = groupBricks.map { it.payerName }.distinct(),
            bricks = groupBricks,
            windowEntryCount = chronologicalWindow.size,
          )
        )
      }
    }

    return columns
  }
}

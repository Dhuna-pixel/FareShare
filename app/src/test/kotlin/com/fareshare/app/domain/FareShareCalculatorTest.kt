package com.fareshare.app.domain

import com.fareshare.app.model.RideEntry
import com.fareshare.app.model.Rider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.time.YearMonth

class FareShareCalculatorTest {

  private val me = Rider(id = 1L, name = "You", isMe = true, createdAtMillis = 100L)
  private val rahul = Rider(id = 2L, name = "Rahul", isMe = false, createdAtMillis = 200L)
  private val dev = Rider(id = 3L, name = "Dev", isMe = false, createdAtMillis = 300L)

  @Test
  fun soloRides_doNotAffectLastSharedRideOrTurnSuggestion() {
    val rides = listOf(
      RideEntry(
        id = 1L,
        dateIso = "2026-12-24",
        createdAtMillis = 1000L,
        isSolo = false,
        payerId = me.id,
        participantIds = listOf(me.id, rahul.id),
        amount = 60.0,
        presetLabel = "Daily Auto",
      ),
      RideEntry(
        id = 2L,
        dateIso = "2026-12-25",
        createdAtMillis = 2000L,
        isSolo = true,
        payerId = me.id,
        participantIds = listOf(me.id),
        amount = 60.0,
        presetLabel = "Daily Auto",
      ),
    )

    val lastShared = FareShareCalculator.findLastSharedRide(rides)
    assertNotNull(lastShared)
    assertEquals(1L, lastShared?.id)

    val suggestion = FareShareCalculator.suggestNextPayer(listOf(me, rahul), rides)
    assertNotNull(suggestion)
    assertEquals(rahul.id, suggestion?.rider?.id)
  }

  @Test
  fun suggestNextPayer_prioritizesRiderWhoJoinedMostWithoutPaying() {
    val rides = listOf(
      RideEntry(
        id = 1L,
        dateIso = "2026-12-20",
        createdAtMillis = 1000L,
        isSolo = false,
        payerId = me.id,
        participantIds = listOf(me.id, rahul.id, dev.id),
        amount = 60.0,
        presetLabel = "Daily Auto",
      ),
      RideEntry(
        id = 2L,
        dateIso = "2026-12-21",
        createdAtMillis = 2000L,
        isSolo = false,
        payerId = rahul.id,
        participantIds = listOf(me.id, rahul.id, dev.id),
        amount = 60.0,
        presetLabel = "Daily Auto",
      ),
    )

    // Dev joined 2 shared rides and hasn't paid yet
    val suggestion = FareShareCalculator.suggestNextPayer(listOf(me, rahul, dev), rides)
    assertEquals(dev.id, suggestion?.rider?.id)
  }

  @Test
  fun computeMonthlySpend_addsSoloAndSharedPaidByMeOnly() {
    val rides = listOf(
      // Shared ride paid by Me in Dec -> +60
      RideEntry(
        id = 1L,
        dateIso = "2026-12-05",
        createdAtMillis = 1000L,
        isSolo = false,
        payerId = me.id,
        participantIds = listOf(me.id, rahul.id),
        amount = 60.0,
        presetLabel = "Daily Auto",
      ),
      // Shared ride paid by Rahul in Dec -> +0 to my spend, but counts toward shared rides joined
      RideEntry(
        id = 2L,
        dateIso = "2026-12-06",
        createdAtMillis = 2000L,
        isSolo = false,
        payerId = rahul.id,
        participantIds = listOf(me.id, rahul.id),
        amount = 60.0,
        presetLabel = "Daily Auto",
      ),
      // Solo ride by Me in Dec -> +150
      RideEntry(
        id = 3L,
        dateIso = "2026-12-07",
        createdAtMillis = 3000L,
        isSolo = true,
        payerId = me.id,
        participantIds = listOf(me.id),
        amount = 150.0,
        presetLabel = "Cab",
      ),
      // Solo ride in Nov -> ignored for Dec
      RideEntry(
        id = 4L,
        dateIso = "2026-11-29",
        createdAtMillis = 500L,
        isSolo = true,
        payerId = me.id,
        participantIds = listOf(me.id),
        amount = 60.0,
        presetLabel = "Daily Auto",
      ),
    )

    val summary = FareShareCalculator.computeMonthlySpend(
      meRiderId = me.id,
      yearMonth = YearMonth.of(2026, 12),
      allRides = rides,
    )

    assertEquals(210.0, summary.totalSpentByMe, 0.001)
    assertEquals(60.0, summary.sharedSpentByMe, 0.001)
    assertEquals(150.0, summary.soloSpentByMe, 0.001)
    assertEquals(1, summary.sharedRidesPaidByMeCount)
    assertEquals(2, summary.sharedRidesJoinedByMeCount)
    assertEquals(1, summary.soloRidesCount)
  }

  @Test
  fun computePayStacks_ignoresSoloRides_groupsOccasionalOnlyWhenPaid_andKeeps30EntryDifference() {
    val occasionalSam = Rider(id = 4L, name = "Sam", isMe = false, isActive = false, createdAtMillis = 400L)
    val occasionalPriya = Rider(id = 5L, name = "Priya", isMe = false, isActive = false, createdAtMillis = 500L)

    // 35 shared rides between Me and Rahul:
    // First 5 (oldest, should roll out of 30-entry window): Me paid all 5
    // Latest 30: Rahul paid 19, Me paid 11
    val sharedRides = (1..35).map { idx ->
      val payer = when {
        idx <= 5 -> me.id
        idx <= 24 -> rahul.id // 19 rides
        else -> me.id // 11 rides
      }
      RideEntry(
        id = idx.toLong(),
        dateIso = "2026-12-%02d".format(((idx - 1) % 28) + 1),
        createdAtMillis = idx * 1000L,
        isSolo = false,
        payerId = payer,
        participantIds = listOf(me.id, rahul.id),
        amount = 60.0,
        presetLabel = "Daily Auto",
      )
    }

    // Plus 5 solo rides by Me -> must NOT appear in stacks
    val soloRides = (101..105).map { idx ->
      RideEntry(
        id = idx.toLong(),
        dateIso = "2026-12-28",
        createdAtMillis = idx * 1000L,
        isSolo = true,
        payerId = me.id,
        participantIds = listOf(me.id),
        amount = 60.0,
        presetLabel = "Daily Auto",
      )
    }

    // When occasional riders have 0 paid entries, grouped stack must be hidden
    val stacksWithoutOccasionalPay = FareShareCalculator.computePayStacks(
      riders = listOf(me, rahul, occasionalSam, occasionalPriya),
      allRides = sharedRides + soloRides,
    )
    assertEquals(2, stacksWithoutOccasionalPay.size)
    val meStack = stacksWithoutOccasionalPay.first { it.primaryRider?.id == me.id }
    val rahulStack = stacksWithoutOccasionalPay.first { it.primaryRider?.id == rahul.id }
    assertEquals(11, meStack.paidCount)
    assertEquals(19, rahulStack.paidCount)
    assertEquals(30, meStack.windowEntryCount)
    assertEquals(30, rahulStack.windowEntryCount)

    // Now add 2 rides paid by occasional riders (Sam & Priya) -> grouped stack appears with 2 combined bricks!
    val occasionalPaidRides = listOf(
      RideEntry(
        id = 201L,
        dateIso = "2026-12-28",
        createdAtMillis = 201_000L,
        isSolo = false,
        payerId = occasionalSam.id,
        participantIds = listOf(me.id, occasionalSam.id),
        amount = 60.0,
        presetLabel = "Daily Auto",
      ),
      RideEntry(
        id = 202L,
        dateIso = "2026-12-28",
        createdAtMillis = 202_000L,
        isSolo = false,
        payerId = occasionalPriya.id,
        participantIds = listOf(rahul.id, occasionalPriya.id),
        amount = 80.0,
        presetLabel = "Cab",
      ),
    )

    val stacksWithOccasionalPay = FareShareCalculator.computePayStacks(
      riders = listOf(me, rahul, occasionalSam, occasionalPriya),
      allRides = sharedRides + soloRides + occasionalPaidRides,
    )
    assertEquals(3, stacksWithOccasionalPay.size)
    val grouped = stacksWithOccasionalPay.last()
    assertEquals(true, grouped.isGroupedOccasional)
    assertEquals(2, grouped.paidCount)
    assertEquals(140.0, grouped.totalAmountPaid, 0.001)
    assertEquals(listOf("Sam", "Priya"), grouped.contributorNames)
  }
}

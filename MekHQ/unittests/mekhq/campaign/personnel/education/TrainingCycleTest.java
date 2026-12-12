/*
 * Copyright (C) 2026 The MegaMek Team. All Rights Reserved.
 *
 * This file is part of MekHQ.
 *
 * MekHQ is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License (GPL),
 * version 3 or (at your option) any later version,
 * as published by the Free Software Foundation.
 *
 * MekHQ is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty
 * of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * A copy of the GPL should have been included with this project;
 * if not, see <https://www.gnu.org/licenses/>.
 *
 * NOTICE: The MegaMek organization is a non-profit group of volunteers
 * creating free software for the BattleTech community.
 *
 * MechWarrior, BattleMech, `Mech and AeroTech are registered trademarks
 * of The Topps Company, Inc. All Rights Reserved.
 *
 * Catalyst Game Labs and the Catalyst Game Labs logo are trademarks of
 * InMediaRes Productions, LLC.
 *
 * MechWarrior Copyright Microsoft Corporation. MekHQ was created under
 * Microsoft's "Game Content Usage Rules"
 * <https://www.xbox.com/en-US/developers/rules> and it is not endorsed by or
 * affiliated with Microsoft.
 */
package mekhq.campaign.personnel.education;

import static mekhq.campaign.personnel.skills.SkillType.EXP_GREEN;
import static mekhq.campaign.personnel.skills.SkillType.EXP_REGULAR;
import static mekhq.campaign.personnel.skills.SkillType.EXP_VETERAN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import mekhq.campaign.campaignOptions.CampaignOptions;
import mekhq.campaign.universe.enums.HiringHallLevel;
import org.junit.jupiter.api.Test;

class TrainingCycleTest {
    private static final LocalDate FIRST = LocalDate.of(3060, 3, 1);
    private final CampaignOptions options = new CampaignOptions();

    private TrainingCycle offer(HiringHallLevel hall, boolean academy) {
        return TrainingCycle.generateOffer(options, hall, academy, "Hall", FIRST);
    }

    @Test
    void betterHallsRaiseTheCap() {
        assertEquals(EXP_GREEN, offer(HiringHallLevel.NONE, false).skillCap());
        assertEquals(EXP_GREEN, offer(HiringHallLevel.MINOR, false).skillCap());
        assertEquals(EXP_REGULAR, offer(HiringHallLevel.STANDARD, false).skillCap());
        assertEquals(EXP_REGULAR, offer(HiringHallLevel.GREAT, false).skillCap());
    }

    @Test
    void anAcademyRaisesTheCapOneStepAndCutsTheFee() {
        for (HiringHallLevel hall : HiringHallLevel.values()) {
            TrainingCycle plain = offer(hall, false);
            TrainingCycle withAcademy = offer(hall, true);
            assertEquals(plain.skillCap() == EXP_GREEN ? EXP_REGULAR : EXP_VETERAN, withAcademy.skillCap());
            assertTrue(withAcademy.weeklyFee() < plain.weeklyFee(), hall + " fee should drop with an academy");
        }
    }

    @Test
    void aWorldWithNothingIsTheWorstDeal() {
        assertTrue(offer(HiringHallLevel.NONE, false).weeklyFee() > offer(HiringHallLevel.QUESTIONABLE, false)
                                                                          .weeklyFee());
    }

    @Test
    void theMonthlyRateIsChargedInFourWeeklyParts() {
        // default Great-hall fee is 40,000 a month
        assertEquals(10_000, offer(HiringHallLevel.GREAT, false).weeklyFee());
    }

    @Test
    void theCycleRunsThreeMonthsFromItsStart() {
        TrainingCycle cycle = offer(HiringHallLevel.GREAT, false);
        assertEquals(LocalDate.of(3060, 6, 1), cycle.endDate());
        assertTrue(cycle.isRunningOn(FIRST));
        assertTrue(cycle.isRunningOn(LocalDate.of(3060, 5, 31)));
        assertFalse(cycle.isRunningOn(LocalDate.of(3060, 6, 1)));
        assertFalse(cycle.isRunningOn(FIRST.minusDays(1)));
    }

    @Test
    void sessionsAreWeeklyAtTheCycleTerms() {
        TrainingCycle cycle = offer(HiringHallLevel.STANDARD, true);
        OffContractTraining.Terms terms = cycle.getTerms();
        assertEquals(1, terms.sessionIntervalWeeks());
        assertEquals(cycle.skillCap(), terms.skillCap());
        assertEquals(cycle.weeklyFee(), terms.feePerTrainee().getAmount().longValue());
    }

    @Test
    void offersOnlyOnTheFirstWhenIdleOnAPlanetWithNoCycle() {
        assertTrue(TrainingCycle.shouldOffer(true, false, false, true, FIRST));
        assertFalse(TrainingCycle.shouldOffer(false, false, false, true, FIRST));
        assertFalse(TrainingCycle.shouldOffer(true, true, false, true, FIRST));
        assertFalse(TrainingCycle.shouldOffer(true, false, true, true, FIRST));
        assertFalse(TrainingCycle.shouldOffer(true, false, false, false, FIRST));
        assertFalse(TrainingCycle.shouldOffer(true, false, false, true, FIRST.plusDays(1)));
    }

    @Test
    void aContractOrLeavingThePlanetEndsTheCycle() {
        TrainingCycle cycle = offer(HiringHallLevel.GREAT, false);
        assertFalse(TrainingCycle.isInterrupted(cycle, false, "Hall", true));
        assertTrue(TrainingCycle.isInterrupted(cycle, true, "Hall", true));
        assertTrue(TrainingCycle.isInterrupted(cycle, false, "Hall", false));
        assertTrue(TrainingCycle.isInterrupted(cycle, false, "Elsewhere", true));
    }

    @Test
    void storageRoundTripsAndSurvivesDamagedText() {
        TrainingCycle cycle = offer(HiringHallLevel.STANDARD, true);
        assertEquals(cycle, TrainingCycle.fromStorageString(cycle.toStorageString()));

        assertNull(TrainingCycle.fromStorageString(null));
        assertNull(TrainingCycle.fromStorageString(""));
        assertNull(TrainingCycle.fromStorageString("not a cycle"));
        assertNull(TrainingCycle.fromStorageString("3060-03-01|Hall|x|100"));
        assertNull(TrainingCycle.fromStorageString("3060-03-01||2|100"));
        assertNotNull(TrainingCycle.fromStorageString(" 3060-03-01|Hall|2|100 "));
    }
}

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
import static mekhq.campaign.personnel.skills.SkillType.EXP_LEGENDARY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import mekhq.campaign.Campaign;
import mekhq.campaign.campaignOptions.CampaignOption;
import mekhq.campaign.finances.Finances;
import mekhq.campaign.finances.Money;
import mekhq.campaign.finances.enums.TransactionType;
import mekhq.campaign.personnel.Person;
import mekhq.campaign.personnel.education.OffContractTraining.Terms;
import mekhq.campaign.personnel.skills.Skill;
import mekhq.campaign.personnel.skills.SkillType;
import mekhq.campaign.universe.enums.HiringHallLevel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import testUtilities.MHQTestUtilities;

/**
 * Tests for training combat teams between contracts, while the unit is idle on a planet with a hiring hall.
 */
class OffContractTrainingTest {
    /** A Monday, the day training sessions run. */
    private static final LocalDate MONDAY = LocalDate.of(3030, 1, 7);

    private Campaign campaign;
    private Person trainee;
    private Skill gunneryMek;

    @BeforeAll
    static void beforeAll() {
        SkillType.initializeTypes();
    }

    @BeforeEach
    void beforeEach() {
        campaign = MHQTestUtilities.getTestCampaign();
        campaign.setLocalDate(MONDAY);

        trainee = new Person(campaign);
        campaign.importPerson(trainee);
        trainee.addSkill(SkillType.S_GUN_MEK, 0, 0);
        gunneryMek = trainee.getSkill(SkillType.S_GUN_MEK);
    }

    private Finances finances() {
        return campaign.getPlayerForce().getFinances();
    }

    private void giveFunds(long amount) {
        finances().credit(TransactionType.MISCELLANEOUS, MONDAY, Money.of(amount), "test funds");
    }

    /** Puts Gunnery/Mek one improvement short of Regular, so the next improvement reaches it. */
    private void oneStepBelowRegular() {
        gunneryMek.setLevel(SkillType.getType(SkillType.S_GUN_MEK).getRegularLevel() - 1);
    }

    private Terms greatHallTerms() {
        Terms terms = OffContractTraining.getTerms(campaign.getCampaignOptions(), HiringHallLevel.GREAT);
        assertNotNull(terms);
        return terms;
    }

    // region When training happens

    @Test
    void noHiringHallMeansNoTraining() {
        assertNull(OffContractTraining.getTerms(campaign.getCampaignOptions(), HiringHallLevel.NONE));
    }

    @Test
    void aGreatHallTrainsEveryOtherWeek() {
        int sessions = 0;
        for (int week = 0; week < 8; week++) {
            if (OffContractTraining.isSessionWeek(MONDAY.plusWeeks(week), greatHallTerms().sessionIntervalWeeks())) {
                sessions++;
            }
        }
        assertEquals(4, sessions);
    }

    @Test
    void consecutiveWeeksAtAGreatHallAlternate() {
        int interval = greatHallTerms().sessionIntervalWeeks();
        assertTrue(OffContractTraining.isSessionWeek(MONDAY, interval)
                         != OffContractTraining.isSessionWeek(MONDAY.plusWeeks(1), interval));
    }

    @Test
    void anIdleUnitOnAPlanetWithAHallTrains() {
        Terms terms = greatHallTerms();
        LocalDate sessionWeek = OffContractTraining.isSessionWeek(MONDAY, terms.sessionIntervalWeeks()) ?
                                      MONDAY : MONDAY.plusWeeks(1);

        assertTrue(OffContractTraining.shouldTrain(true, false, true, terms, sessionWeek));
    }

    @Test
    void nothingHappensWithTheOptionOff() {
        assertFalse(OffContractTraining.shouldTrain(false, false, true, greatHallTerms(), MONDAY));
        assertFalse(OffContractTraining.shouldTrain(false, false, true, greatHallTerms(), MONDAY.plusWeeks(1)));
    }

    @Test
    void aUnitOnAContractUsesTheContractRulesInstead() {
        assertFalse(OffContractTraining.shouldTrain(true, true, true, greatHallTerms(), MONDAY));
        assertFalse(OffContractTraining.shouldTrain(true, true, true, greatHallTerms(), MONDAY.plusWeeks(1)));
    }

    @Test
    void nothingHappensInTransit() {
        assertFalse(OffContractTraining.shouldTrain(true, false, false, greatHallTerms(), MONDAY));
        assertFalse(OffContractTraining.shouldTrain(true, false, false, greatHallTerms(), MONDAY.plusWeeks(1)));
    }

    @Test
    void nothingHappensWithoutAHall() {
        assertFalse(OffContractTraining.shouldTrain(true, false, true, null, MONDAY));
        assertFalse(OffContractTraining.shouldTrain(true, false, true, null, MONDAY.plusWeeks(1)));
    }

    // endregion When training happens

    // region How far trainees can go

    @Test
    void aMinorHallStopsTraineesAtGreen() {
        Terms minor = OffContractTraining.getTerms(campaign.getCampaignOptions(), HiringHallLevel.MINOR);
        assertNotNull(minor);
        gunneryMek.setLevel(SkillType.getType(SkillType.S_GUN_MEK).getGreenLevel());

        List<Skill> trained = TrainingCombatTeams.getSkillsBeingTrained(trainee,
              Map.of(SkillType.S_GUN_MEK, EXP_LEGENDARY), minor.skillCap());

        assertTrue(trained.isEmpty(), "A Green trainee should get no further at a Minor hall");
    }

    @Test
    void aMinorHallStillTrainsUltraGreenTrainees() {
        Terms minor = OffContractTraining.getTerms(campaign.getCampaignOptions(), HiringHallLevel.MINOR);
        assertNotNull(minor);
        assertEquals(EXP_GREEN, minor.skillCap());

        List<Skill> trained = TrainingCombatTeams.getSkillsBeingTrained(trainee,
              Map.of(SkillType.S_GUN_MEK, EXP_LEGENDARY), minor.skillCap());

        assertEquals(List.of(gunneryMek), trained);
    }

    @Test
    void aGreatHallTrainsGreenTraineesTowardRegular() {
        gunneryMek.setLevel(SkillType.getType(SkillType.S_GUN_MEK).getGreenLevel());

        List<Skill> trained = TrainingCombatTeams.getSkillsBeingTrained(trainee,
              Map.of(SkillType.S_GUN_MEK, EXP_LEGENDARY), greatHallTerms().skillCap());

        assertEquals(List.of(gunneryMek), trained);
    }

    // endregion How far trainees can go

    // region What it costs

    @Test
    void theFeeIsChargedWhenTheForceCanPay() {
        giveFunds(100_000);
        Money before = finances().getBalance();

        assertTrue(OffContractTraining.payTrainingFee(campaign, trainee, Money.of(25_000)));

        assertEquals(before.minus(Money.of(25_000)), finances().getBalance());
    }

    @Test
    void aForceThatCannotPaySkipsTheSessionAndIsNotCharged() {
        Money before = finances().getBalance();
        Money fee = before.plus(Money.of(1));

        assertFalse(OffContractTraining.payTrainingFee(campaign, trainee, fee));

        assertEquals(before, finances().getBalance());
    }

    @Test
    void reachingRegularCostsTheSkillPriceOffContract() {
        campaign.getCampaignOptions().set(CampaignOption.SKILL_IMPROVEMENTS_COST_C_BILLS, true);
        oneStepBelowRegular();
        giveFunds(5_000_000);
        Money before = finances().getBalance();

        assertTrue(TrainingCombatTeams.payForSkillIfDue(campaign, trainee, SkillType.S_GUN_MEK, true));

        assertTrue(finances().getBalance().isLessThan(before), "Reaching Regular should be paid for");
    }

    @Test
    void aForceThatCannotPayForRegularDoesNotGetIt() {
        campaign.getCampaignOptions().set(CampaignOption.SKILL_IMPROVEMENTS_COST_C_BILLS, true);
        oneStepBelowRegular();
        Money before = finances().getBalance();

        assertFalse(TrainingCombatTeams.payForSkillIfDue(campaign, trainee, SkillType.S_GUN_MEK, true));

        assertEquals(before, finances().getBalance());
    }

    @Test
    void trainingOnAContractStaysFree() {
        campaign.getCampaignOptions().set(CampaignOption.SKILL_IMPROVEMENTS_COST_C_BILLS, true);
        oneStepBelowRegular();
        Money before = finances().getBalance();

        assertTrue(TrainingCombatTeams.payForSkillIfDue(campaign, trainee, SkillType.S_GUN_MEK, false));

        assertEquals(before, finances().getBalance());
    }

    // endregion What it costs
}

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
package mekhq.campaign;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import megamek.common.equipment.EquipmentType;
import mekhq.campaign.personnel.Person;
import mekhq.campaign.personnel.enums.PersonnelRole;
import mekhq.campaign.personnel.ranks.RankSystem;
import mekhq.campaign.personnel.ranks.RankValidator;
import mekhq.campaign.personnel.ranks.Ranks;
import mekhq.campaign.personnel.skills.SkillType;
import mekhq.campaign.randomEvents.prisoners.PrisonerStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import testUtilities.MHQTestUtilities;

/**
 * Tests that people hired into a campaign take up the campaign's rank system, while prisoners keep their own.
 */
class RecruitRankSystemTest {

    private Campaign campaign;
    private RankSystem campaignRankSystem;
    private RankSystem foreignRankSystem;

    @BeforeAll
    static void globalSetup() {
        EquipmentType.initializeTypes();
        SkillType.initializeTypes();
    }

    @BeforeEach
    void setup() {
        campaign = MHQTestUtilities.getTestCampaign();
        campaignRankSystem = campaign.getPlayerForce().getRankSystem();
        String foreignCode = "SLDF".equals(campaignRankSystem.getCode()) ? "DCMS" : "SLDF";
        foreignRankSystem = Ranks.getRankSystemFromCode(foreignCode);
        assertNotEquals(campaignRankSystem, foreignRankSystem, "The test needs two different rank systems");
    }

    private Person applicantWithForeignRanks() {
        Person applicant = campaign.getPlayerForce()
                                 .getHumanResources()
                                 .newPerson(campaign, PersonnelRole.MEKWARRIOR, PersonnelRole.NONE);
        applicant.setRankSystem(new RankValidator(), foreignRankSystem);
        return applicant;
    }

    @Test
    void hiredRecruitTakesUpTheCampaignRankSystem() {
        Person recruit = applicantWithForeignRanks();

        campaign.getPlayerForce().getHumanResources().recruitPerson(campaign, recruit);

        assertEquals(campaignRankSystem, recruit.getRankSystem());
    }

    @Test
    void prisonerKeepsTheirOwnRankSystem() {
        Person prisoner = applicantWithForeignRanks();

        campaign.getPlayerForce().getHumanResources().recruitPerson(campaign, prisoner, PrisonerStatus.PRISONER, true);

        assertEquals(foreignRankSystem, prisoner.getRankSystem());
    }
}

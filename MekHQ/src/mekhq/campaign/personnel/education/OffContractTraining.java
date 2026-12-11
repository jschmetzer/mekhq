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
import static mekhq.utilities.MHQInternationalization.getFormattedTextAt;

import java.time.LocalDate;

import jakarta.annotation.Nullable;
import mekhq.campaign.Campaign;
import mekhq.campaign.campaignOptions.CampaignOption;
import mekhq.campaign.campaignOptions.CampaignOptions;
import mekhq.campaign.finances.Money;
import mekhq.campaign.finances.enums.TransactionType;
import mekhq.campaign.force.CombatTeam;
import mekhq.campaign.personnel.Person;
import mekhq.campaign.universe.enums.HiringHallLevel;

/**
 * Lets combat teams assigned to Training keep training between contracts, while the unit is on a planet with a
 * hiring hall to rent facilities from.
 *
 * <p>A session is the same as training on a contract, but it happens less often, the hall limits how far trainees can
 * go, and each trainee's session costs a fee. Reaching Regular also costs the skill price from
 * {@link mekhq.campaign.personnel.skills.SkillTrainingCosts} when that option is on.</p>
 *
 * <table>
 *   <caption>Terms by hiring hall</caption>
 *   <tr><th>Hall</th><th>Trains</th><th>Trainees can reach</th></tr>
 *   <tr><td>None</td><td>Never</td><td>-</td></tr>
 *   <tr><td>Questionable, Minor</td><td>Every 4th week</td><td>Green</td></tr>
 *   <tr><td>Standard</td><td>Every 3rd week</td><td>Regular</td></tr>
 *   <tr><td>Great</td><td>Every 2nd week</td><td>Regular</td></tr>
 * </table>
 */
public final class OffContractTraining {
    private static final String RESOURCE_BUNDLE = "mekhq.resources.Education";

    private OffContractTraining() {
    }

    /**
     * What off-contract training is like at one hiring hall.
     *
     * @param sessionIntervalWeeks how many weeks apart sessions are
     * @param skillCap             the experience level trainees can reach
     * @param feePerTrainee        what each trainee's session costs
     */
    public record Terms(int sessionIntervalWeeks, int skillCap, Money feePerTrainee) {
    }

    /**
     * Gets the training terms at a hiring hall.
     *
     * @param campaignOptions the campaign options holding the fees
     * @param hiringHall      the hiring hall at the unit's location
     *
     * @return the terms, or {@code null} where there is no hall and so no training
     */
    static @Nullable Terms getTerms(CampaignOptions campaignOptions, HiringHallLevel hiringHall) {
        return switch (hiringHall) {
            case NONE -> null;
            case QUESTIONABLE -> new Terms(4, EXP_GREEN,
                  Money.of(campaignOptions.get(CampaignOption.OFF_CONTRACT_TRAINING_FEE_QUESTIONABLE)));
            case MINOR -> new Terms(4, EXP_GREEN,
                  Money.of(campaignOptions.get(CampaignOption.OFF_CONTRACT_TRAINING_FEE_MINOR)));
            case STANDARD -> new Terms(3, EXP_REGULAR,
                  Money.of(campaignOptions.get(CampaignOption.OFF_CONTRACT_TRAINING_FEE_STANDARD)));
            case GREAT -> new Terms(2, EXP_REGULAR,
                  Money.of(campaignOptions.get(CampaignOption.OFF_CONTRACT_TRAINING_FEE_GREAT)));
        };
    }

    /**
     * Checks whether a session falls in the given week. Weeks are counted from a fixed date, so sessions keep a steady
     * rhythm however long the unit stays.
     *
     * @param today                the day being checked
     * @param sessionIntervalWeeks how many weeks apart sessions are
     *
     * @return {@code true} if a session falls in this week
     */
    static boolean isSessionWeek(LocalDate today, int sessionIntervalWeeks) {
        long weekNumber = Math.floorDiv(today.toEpochDay(), 7);
        return Math.floorMod(weekNumber, sessionIntervalWeeks) == 0;
    }

    /**
     * Decides whether off-contract training happens today.
     *
     * @param isEnabled         whether the off-contract training option is on
     * @param hasActiveContract whether the unit has an active contract, in which case contract training applies
     * @param isOnPlanet        whether the unit is on a planet, rather than in transit or at a jump point
     * @param terms             the terms at the local hiring hall, or {@code null} if there is none
     * @param today             the current date
     *
     * @return {@code true} if training teams train today
     */
    static boolean shouldTrain(boolean isEnabled, boolean hasActiveContract, boolean isOnPlanet,
          @Nullable Terms terms, LocalDate today) {
        return isEnabled && !hasActiveContract && isOnPlanet && (terms != null)
                     && isSessionWeek(today, terms.sessionIntervalWeeks());
    }

    /**
     * Charges one trainee's session fee.
     *
     * @param campaign the campaign paying the fee
     * @param trainee  the person being trained
     * @param fee      the fee for the session
     *
     * @return {@code true} if the fee was paid or was zero; {@code false} if the force couldn't pay, in which case
     *       nothing is charged
     */
    static boolean payTrainingFee(Campaign campaign, Person trainee, Money fee) {
        if (fee.isZero()) {
            return true;
        }
        return campaign.getPlayerForce().getFinances().debit(TransactionType.EDUCATION,
              campaign.getLocalDate(),
              fee,
              getFormattedTextAt(RESOURCE_BUNDLE, "offContractTrainingFee.transaction", trainee.getFullTitle()));
    }

    /**
     * Runs a week's off-contract training. Call once a week, on the day contract training runs.
     *
     * @param campaign the campaign
     */
    public static void processOffContractTraining(Campaign campaign) {
        CampaignOptions campaignOptions = campaign.getCampaignOptions();
        Terms terms = getTerms(campaignOptions, campaign.getSystemHiringHallLevel());
        boolean isOnPlanet = campaign.getPlayerForce().getForceDetachment().getCurrentLocation().isOnPlanet();

        if (!shouldTrain(campaignOptions.get(CampaignOption.OFF_CONTRACT_TRAINING),
              !campaign.getActiveContracts().isEmpty(),
              isOnPlanet,
              terms,
              campaign.getLocalDate())) {
            return;
        }

        for (CombatTeam combatTeam : campaign.getPlayerForce().getCombatTeamsAsList(campaign)) {
            if (combatTeam.getRole().isTraining()) {
                TrainingCombatTeams.trainCombatTeam(campaign, combatTeam, terms);
            }
        }
    }
}

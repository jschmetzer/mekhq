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

import static mekhq.campaign.enums.DailyReportType.PERSONNEL;
import static mekhq.campaign.personnel.skills.SkillType.EXP_GREEN;
import static mekhq.campaign.personnel.skills.SkillType.EXP_REGULAR;
import static mekhq.campaign.personnel.skills.SkillType.EXP_VETERAN;
import static mekhq.utilities.MHQInternationalization.getFormattedTextAt;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import jakarta.annotation.Nullable;
import megamek.logging.MMLogger;
import mekhq.campaign.Campaign;
import mekhq.campaign.campaignOptions.CampaignOption;
import mekhq.campaign.campaignOptions.CampaignOptions;
import mekhq.campaign.finances.Money;
import mekhq.campaign.force.CombatTeam;
import mekhq.campaign.universe.enums.HiringHallLevel;
import mekhq.gui.baseComponents.immersiveDialogs.ImmersiveDialogSimple;

/**
 * A three-month training cycle the unit buys between contracts: a school (or the local hiring hall) trains the unit's
 * Training teams every week for the term.
 *
 * <p>The cycle is offered on the first of each month, while the unit sits on a planet with no contract and no cycle
 * running. How good the offer is depends on the world: a better hiring hall and a local academy raise the skill level
 * trainees can reach and an academy cuts the fee. The fee is the off-contract per-trainee fee for that hall, treated
 * as a monthly rate and charged in four weekly parts, so a cycle costs less per session than ad-hoc off-contract
 * training but runs every week.</p>
 *
 * @param startDate the day the cycle starts
 * @param systemId  the id of the system the cycle is run in; leaving it ends the cycle
 * @param skillCap  the experience level trainees can reach
 * @param weeklyFee what each trainee's weekly session costs, in C-bills
 */
public record TrainingCycle(LocalDate startDate, String systemId, int skillCap, long weeklyFee) {
    private static final MMLogger LOGGER = MMLogger.create(TrainingCycle.class);
    private static final String RESOURCE_BUNDLE = "mekhq.resources.Education";

    /** How many months a cycle lasts. */
    public static final int CYCLE_MONTHS = 3;
    private static final int WEEKS_PER_MONTH = 4;
    private static final double NO_HALL_FEE_MULTIPLIER = 1.5;
    private static final double ACADEMY_FEE_MULTIPLIER = 0.8;
    private static final String STORAGE_SEPARATOR = "|";

    /**
     * Works out what the local school offers.
     *
     * @param campaignOptions the campaign options holding the off-contract fees
     * @param hiringHall      the hiring hall at the unit's location
     * @param hasAcademy      whether an academy is based in the system
     * @param systemId        the id of the system
     * @param today           the day the offer is made, and the cycle would start
     *
     * @return the offered cycle
     */
    public static TrainingCycle generateOffer(CampaignOptions campaignOptions, HiringHallLevel hiringHall,
          boolean hasAcademy, String systemId, LocalDate today) {
        int cap = switch (hiringHall) {
            case NONE, QUESTIONABLE, MINOR -> EXP_GREEN;
            case STANDARD, GREAT -> EXP_REGULAR;
        };
        double monthlyFee = switch (hiringHall) {
            case NONE -> campaignOptions.get(CampaignOption.OFF_CONTRACT_TRAINING_FEE_QUESTIONABLE)
                               * NO_HALL_FEE_MULTIPLIER;
            case QUESTIONABLE -> campaignOptions.get(CampaignOption.OFF_CONTRACT_TRAINING_FEE_QUESTIONABLE);
            case MINOR -> campaignOptions.get(CampaignOption.OFF_CONTRACT_TRAINING_FEE_MINOR);
            case STANDARD -> campaignOptions.get(CampaignOption.OFF_CONTRACT_TRAINING_FEE_STANDARD);
            case GREAT -> campaignOptions.get(CampaignOption.OFF_CONTRACT_TRAINING_FEE_GREAT);
        };

        if (hasAcademy) {
            cap = (cap == EXP_GREEN) ? EXP_REGULAR : EXP_VETERAN;
            monthlyFee *= ACADEMY_FEE_MULTIPLIER;
        }

        return new TrainingCycle(today, systemId, cap, Math.round(monthlyFee / WEEKS_PER_MONTH));
    }

    /**
     * @return the first day after the cycle
     */
    public LocalDate endDate() {
        return startDate.plusMonths(CYCLE_MONTHS);
    }

    /**
     * @param today the day being checked
     *
     * @return {@code true} if the cycle has started and not yet ended
     */
    public boolean isRunningOn(LocalDate today) {
        return !today.isBefore(startDate) && today.isBefore(endDate());
    }

    /**
     * @return the session terms: a session every week at this cycle's cap and fee
     */
    OffContractTraining.Terms getTerms() {
        return new OffContractTraining.Terms(1, skillCap, Money.of(weeklyFee));
    }

    /**
     * Decides whether a cycle is offered today.
     *
     * @param isEnabled         whether the training cycle option is on
     * @param hasActiveContract whether the unit has an active contract
     * @param hasCycle          whether a cycle is already running
     * @param isOnPlanet        whether the unit is on a planet
     * @param today             the current date
     *
     * @return {@code true} if an offer should be made
     */
    static boolean shouldOffer(boolean isEnabled, boolean hasActiveContract, boolean hasCycle, boolean isOnPlanet,
          LocalDate today) {
        return isEnabled && !hasActiveContract && !hasCycle && isOnPlanet && today.getDayOfMonth() == 1;
    }

    /**
     * Decides whether a cycle that has been running should end today without finishing its term.
     *
     * @param cycle             the running cycle
     * @param hasActiveContract whether the unit has an active contract
     * @param currentSystemId   the id of the system the unit is in
     * @param isOnPlanet        whether the unit is on a planet
     *
     * @return {@code true} if the unit took a contract or left the planet the cycle is run on
     */
    static boolean isInterrupted(TrainingCycle cycle, boolean hasActiveContract, String currentSystemId,
          boolean isOnPlanet) {
        return hasActiveContract || !isOnPlanet || !cycle.systemId().equals(currentSystemId);
    }

    /**
     * Writes the cycle as a single text value for the campaign file.
     *
     * @return the stored text
     */
    public String toStorageString() {
        return startDate + STORAGE_SEPARATOR + systemId + STORAGE_SEPARATOR + skillCap + STORAGE_SEPARATOR
                     + weeklyFee;
    }

    /**
     * Reads a cycle from the text {@link #toStorageString()} wrote.
     *
     * @param text the stored text
     *
     * @return the cycle, or {@code null} if the text is damaged, so a bad save never blocks loading
     */
    public static @Nullable TrainingCycle fromStorageString(@Nullable String text) {
        if (text == null) {
            return null;
        }
        String[] parts = text.trim().split("\\|", -1);
        if (parts.length != 4 || parts[1].isBlank()) {
            return null;
        }
        try {
            return new TrainingCycle(LocalDate.parse(parts[0]), parts[1], Integer.parseInt(parts[2]),
                  Long.parseLong(parts[3]));
        } catch (Exception ex) {
            LOGGER.warn("Ignoring unreadable training cycle '{}'", text);
            return null;
        }
    }

    private static boolean hasAcademyIn(String systemId) {
        AcademyFactory factory = AcademyFactory.getInstance();
        for (String setName : factory.getAllSetNames()) {
            List<Academy> academies = factory.getAllAcademiesForSet(setName);
            if (academies == null) {
                continue;
            }
            for (Academy academy : academies) {
                if (!academy.isLocal() && academy.getLocationSystems() != null
                          && academy.getLocationSystems().contains(systemId)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Runs the cycle for one day: ends a cycle that has finished or been interrupted, offers a new one on the first
     * of the month, and runs the week's sessions on Mondays. Call once a day.
     *
     * @param campaign the campaign
     *
     * @return {@code true} if a cycle is running today, in which case ad-hoc off-contract training should not also run
     */
    public static boolean processTrainingCycle(Campaign campaign) {
        CampaignOptions campaignOptions = campaign.getCampaignOptions();
        if (!campaignOptions.get(CampaignOption.TRAINING_CYCLE)) {
            return false;
        }

        LocalDate today = campaign.getLocalDate();
        boolean hasContract = !campaign.getActiveContracts().isEmpty();
        boolean isOnPlanet = campaign.getPlayerForce().getForceDetachment().getCurrentLocation().isOnPlanet();
        String systemId = campaign.getCurrentSystem().getId();

        TrainingCycle cycle = campaign.getPlayerForce().getTrainingCycle();
        if (cycle != null) {
            if (!cycle.isRunningOn(today)) {
                campaign.getPlayerForce().setTrainingCycle(null);
                campaign.addReport(PERSONNEL, getFormattedTextAt(RESOURCE_BUNDLE, "trainingCycle.finished"));
                cycle = null;
            } else if (isInterrupted(cycle, hasContract, systemId, isOnPlanet)) {
                campaign.getPlayerForce().setTrainingCycle(null);
                campaign.addReport(PERSONNEL, getFormattedTextAt(RESOURCE_BUNDLE, "trainingCycle.cancelled"));
                cycle = null;
            }
        }

        if (shouldOffer(true, hasContract, cycle != null, isOnPlanet, today)) {
            cycle = makeOffer(campaign, campaignOptions, systemId, today);
            if (cycle != null) {
                campaign.getPlayerForce().setTrainingCycle(cycle);
            }
        }

        if (cycle == null) {
            return false;
        }

        if (today.getDayOfWeek() == DayOfWeek.MONDAY) {
            for (CombatTeam combatTeam : campaign.getPlayerForce().getCombatTeamsAsList(campaign)) {
                if (combatTeam.getRole().isTraining()) {
                    TrainingCombatTeams.trainCombatTeam(campaign, combatTeam, cycle.getTerms());
                }
            }
        }
        return true;
    }

    /** Asks the player about the offer. Returns the cycle if they take it. */
    private static @Nullable TrainingCycle makeOffer(Campaign campaign, CampaignOptions campaignOptions,
          String systemId, LocalDate today) {
        TrainingCycle offer = generateOffer(campaignOptions, campaign.getSystemHiringHallLevel(),
              hasAcademyIn(systemId), systemId, today);

        String capName = mekhq.campaign.personnel.skills.SkillType.getExperienceLevelName(offer.skillCap());
        ImmersiveDialogSimple dialog = new ImmersiveDialogSimple(campaign,
              campaign.getPlayerForce().getHumanResources()
                    .getSeniorAdminPerson(campaignOptions, campaign.getPlayerForce().isClanForce(), today),
              null,
              getFormattedTextAt(RESOURCE_BUNDLE, "trainingCycle.offer.inCharacter", campaign.getCommanderAddress()),
              List.of(getFormattedTextAt(RESOURCE_BUNDLE, "trainingCycle.offer.decline"),
                    getFormattedTextAt(RESOURCE_BUNDLE, "trainingCycle.offer.accept")),
              getFormattedTextAt(RESOURCE_BUNDLE, "trainingCycle.offer.outOfCharacter",
                    campaign.getCurrentSystem().getName(today),
                    CYCLE_MONTHS,
                    capName,
                    Money.of(offer.weeklyFee()).toAmountAndSymbolString()),
              null,
              true);

        if (dialog.getDialogChoice() == 1) {
            campaign.addReport(PERSONNEL, getFormattedTextAt(RESOURCE_BUNDLE, "trainingCycle.started",
                  campaign.getCurrentSystem().getName(today), offer.endDate()));
            return offer;
        }
        return null;
    }
}

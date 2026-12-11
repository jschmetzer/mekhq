/*
 * Copyright (c) 2009 - Jay Lawson (jaylawson39 at yahoo.com). All Rights Reserved.
 * Copyright (C) 2013-2026 The MegaMek Team. All Rights Reserved.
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
package mekhq.gui.dialog;

import java.awt.Window;

import megamek.Version;
import megamek.client.ui.dialogs.AbstractAboutDialog;
import mekhq.MHQConstants;

public class MekHQAboutDialog extends AbstractAboutDialog {

    public MekHQAboutDialog(Window parent) {
        super(parent);
    }

    @Override
    protected String currentProjectName() {
        return MHQConstants.PROJECT_NAME;
    }

    @Override
    protected String currentVersion() {
        return getVersionWithBuildNotes();
    }

    /** @return the version, followed by this build's note in parentheses when {@code Version.properties} sets one */
    public static String getVersionWithBuildNotes() {
        return Version.hasBuildNotes()
              ? MHQConstants.VERSION + " (" + Version.getBuildNotes() + ")"
              : MHQConstants.VERSION.toString();
    }
}

// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import * as React from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import {
	ApplicationFrame,
	ApplicationHeader
} from "@com.mgmtp.a12.widgets/widgets-core";
import { provider as DeviceDetector } from "@com.mgmtp.a12.widgets/widgets-core";
import {
	addPrefix,
	Button,
	Icon,
	joinClassNames
} from "@com.mgmtp.a12.widgets/widgets-core";
import { UserInfoHeader } from "@com.mgmtp.a12.uaa/uaa-authentication-client";
import { LocalizerContext } from "@com.mgmtp.a12.utils/utils-localization-react";
import { currentVersion } from "../common/version.js";
import { EditableRowTable } from "../common/components/EditableRowTable.js";
import { ImageComponent } from "../common/components/ImageComponent.js";
import { SettingsScreen } from "../common/components/SettingsScreen.js";

export const SETTINGS_PATH = "/setting";

export const AppContent = () => {
	const { localizer } = React.useContext(LocalizerContext);
	const [subExpanded, setSubExpanded] = React.useState(() => {
		const stored = localStorage.getItem("subExpanded");
		return stored ? JSON.parse(stored) : DeviceDetector.get() === "desktop";
	});

	const localize = (key: string) => localizer({ key });

	const handleExpansionChange = React.useCallback(
		(expanded?: boolean) => {
			if (subExpanded !== expanded) {
				setSubExpanded(!!expanded);
				localStorage.setItem("subExpanded", JSON.stringify(!!expanded));
			}
		},
		[subExpanded]
	);

	const phone = DeviceDetector.get() === "phone";

	// a route of its own, so the settings can be linked to and an IDP action can come back to them
	const navigate = useNavigate();
	const showSettings = useLocation().pathname === SETTINGS_PATH;
	// the user menu stays open on a click in its readonly user row, so the settings button closes it by the handler the
	// menu hands out through its close prop
	const closeUserMenu = React.useRef<() => void>(undefined);

	return (
		<ApplicationFrame
			className={joinClassNames({
				"-sc-wrapper": DeviceDetector.get() === "phone"
			})}
			main={
				<ApplicationHeader
					leftSlots={[
						// the way back to the data from the settings
						<Link
							key="title"
							to="/"
							style={{ color: "inherit", textDecoration: "none" }}
						>
							{localize("headerLabel")} - {localize("versionLabel")}{" "}
							{currentVersion}
						</Link>,
						<ImageComponent key="image" />
					]}
					rightSlots={[
						<UserInfoHeader
							key="user-info"
							mobileMode={phone}
							loggedInAsLabel={localize("loggedInAsLabel") || "Sign In as"}
							logoutButtonLabel={localize("logoutButtonLabel") || "Sign Out"}
							additionalStyles={{
								popUpMenu: {
									triggerButtonTitle: "Open menu",
									close: handler => {
										closeUserMenu.current = handler;
									}
								}
							}}
							metaElement={
								<Button
									secondary
									icon={<Icon>settings</Icon>}
									title="Settings"
									onClick={() => {
										closeUserMenu.current?.();
										navigate(SETTINGS_PATH);
									}}
								/>
							}
						/>
					]}
					className={addPrefix("-u-width-full")}
				/>
			}
			disableCollapsingSub={DeviceDetector.get() === "desktop"}
			subExpanded={subExpanded}
			content={showSettings ? <SettingsScreen /> : <EditableRowTable />}
			onExpansionChange={handleExpansionChange}
		/>
	);
};

// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import * as React from "react";
import { DEVAPPS_CONFIGURATION } from "../uaaConfiguration.js";

/**
 * Image component that fetches and displays an image from the server.
 * Demonstrates authenticated API calls.
 */
export const ImageComponent: React.FC = () => {
  const [imageData, setImageData] = React.useState("");
  const [showButton, setShowButton] = React.useState(true);

  React.useEffect(() => {
    return () => {
      if (imageData) {
        URL.revokeObjectURL(imageData);
      }
    };
  }, [imageData]);

  const handleButtonClick = () => {
    fetch(`${DEVAPPS_CONFIGURATION.serverUrl}/image`)
      .then((response) => response.blob())
      .then((blob) => {
        if (imageData) {
          URL.revokeObjectURL(imageData);
        }
        setImageData(URL.createObjectURL(blob));
      })
      .catch((error) => {
        console.error("Error fetching image:", error);
      });
  };

  const handleImageLoad = () => {
    setShowButton(false);
  };

  return (
    <div>
      {showButton && (
        <button onClick={handleButtonClick} style={{ marginTop: "15px" }}>
          Show Image
        </button>
      )}
      {imageData ? (
        <img
          src={imageData}
          alt="Image"
          style={{ width: "80px", height: "50px" }}
          onLoad={handleImageLoad}
        />
      ) : (
        <p></p>
      )}
    </div>
  );
};

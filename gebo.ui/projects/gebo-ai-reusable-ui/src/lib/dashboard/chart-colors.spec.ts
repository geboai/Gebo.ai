/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
import { geboAIChartColors, geboAIDashboardChartOptions } from "./chart-colors";

describe("the colours of the charts", () => {
  it("are others in night mode, for the labels and for the grid", () => {
    const light = geboAIDashboardChartOptions(false);
    const night = geboAIDashboardChartOptions(true);
    expect(light.scales.x.ticks.color).toBe("#495057");
    expect(light.scales.y.grid.color).toBe("#ebedef");
    expect(night.scales.x.ticks.color).not.toBe(light.scales.x.ticks.color);
    expect(night.scales.y.grid.color).not.toBe(light.scales.y.grid.color);
    expect(night.plugins.legend.labels.color).toBe(night.scales.x.ticks.color);
  });

  it("keep those of a chart that has its own on the light theme only", () => {
    expect(geboAIChartColors(false, { text: "black" }).text).toBe("black");
    expect(geboAIChartColors(true, { text: "black" })).toEqual(geboAIChartColors(true));
  });
});

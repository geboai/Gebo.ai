/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

/** The colours of a chart which are not those of its data: a canvas does not read the CSS variables. */
export interface GeboAIChartColors {
  text: string;
  grid: string;
  /** What separates the slices of a pie: the background of the page. */
  canvas: string;
}

const LIGHT: GeboAIChartColors = { text: "#495057", grid: "#ebedef", canvas: "#ffffff" };
const NIGHT: GeboAIChartColors = { text: "#c4c4cc", grid: "#3f3f46", canvas: "#18181b" };

/**
 * The colours of the charts in the light theme or in the night mode (GeboAINightModeService.on).
 * @param light the colours of a chart that has its own in the light theme
 */
export function geboAIChartColors(night: boolean, light: Partial<GeboAIChartColors> = {}): GeboAIChartColors {
  return night ? NIGHT : { ...LIGHT, ...light };
}

/** The options of the bar charts of the dashboards. */
export function geboAIDashboardChartOptions(night: boolean) {
  const colors = geboAIChartColors(night);
  return {
    plugins: {
      legend: {
        labels: {
          color: colors.text
        }
      },
      tooltip: {
        mode: "index",
        intersect: false
      }
    },
    responsive: true,
    maintainAspectRatio: false,
    scales: {
      x: {
        ticks: {
          color: colors.text
        },
        grid: {
          color: colors.grid
        }
      },
      y: {
        beginAtZero: true,
        ticks: {
          color: colors.text
        },
        grid: {
          color: colors.grid
        }
      }
    }
  };
}

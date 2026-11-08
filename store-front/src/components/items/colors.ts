import type { Color } from "./types";

// display order (same as the Java enum) and the swatch color for each
export const COLOR_ORDER: Color[] = [
  "BLACK", "WHITE", "BROWN", "GREY", "SILVER", "BLUE_GREY", "BLUE",
  "GREEN", "RED", "PINK", "PURPLE", "ORANGE", "YELLOW",
];

export const COLOR_HEX: Record<Color, string> = {
  BLACK: "#1b1b1b",
  WHITE: "#ffffff",
  BROWN: "#8b5a2b",
  GREY: "#9e9e9e",
  SILVER: "#c0c0c0",
  BLUE_GREY: "#607d8b",
  BLUE: "#1e63d6",
  GREEN: "#2e9e4f",
  RED: "#d93025",
  PINK: "#f48fb1",
  PURPLE: "#7e57c2",
  ORANGE: "#f57c00",
  YELLOW: "#fbc02d",
};

// "BLUE_GREY" -> "Blue grey"
export const colorLabel = (color: Color) =>
  color.charAt(0) + color.slice(1).toLowerCase().replace("_", " ");

export const sortColors = (colors: Color[]) =>
  [...colors].sort((a, b) => COLOR_ORDER.indexOf(a) - COLOR_ORDER.indexOf(b));

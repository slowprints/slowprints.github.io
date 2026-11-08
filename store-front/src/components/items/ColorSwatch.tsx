import { COLOR_HEX, colorLabel } from "./colors";
import type { Color } from "./types";
import "./items.css";

type ColorSwatchProps = {
  color: Color;
  size?: number;
  selected?: boolean;
  onSelect?: (color: Color) => void; // when given, the swatch is a clickable button
};

// a colored square; clickable on the item page, display-only in the cart
export default function ColorSwatch({ color, size = 36, selected = false, onSelect }: ColorSwatchProps) {
  const style = { width: size, height: size, backgroundColor: COLOR_HEX[color] };
  const label = colorLabel(color);

  if (!onSelect) {
    return <span className="color-swatch" style={style} title={label} aria-hidden="true" />;
  }

  return (
    <button
      type="button"
      className={`color-swatch color-swatch-button${selected ? " selected" : ""}`}
      style={style}
      title={label}
      aria-label={label}
      aria-pressed={selected}
      onClick={() => onSelect(color)}
    />
  );
}

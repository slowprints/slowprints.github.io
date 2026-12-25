import ColorSwatch from "./ColorSwatch";
import { colorLabel } from "./colors";
import type { Color } from "./types";

// the colour of a cart/order line: "■ Black", or for dual-colour items "■ Black base" over "■ White top";
// "—" for items without a colour
export default function LineColors({ color, topColor, size = 20 }: { color: Color | null; topColor?: Color | null; size?: number }) {
  if (!color) {
    return <span className="text-muted" title="No colour">—</span>;
  }
  if (!topColor) {
    return (
      <span className="d-inline-flex align-items-center gap-2">
        <ColorSwatch color={color} size={size} />
        {colorLabel(color)}
      </span>
    );
  }
  return (
    <span className="d-inline-flex flex-column gap-1">
      <span className="d-inline-flex align-items-center gap-2">
        <ColorSwatch color={color} size={size} />
        {colorLabel(color)} base
      </span>
      <span className="d-inline-flex align-items-center gap-2">
        <ColorSwatch color={topColor} size={size} />
        {colorLabel(topColor)} top
      </span>
    </span>
  );
}

// "Black", "Black base, white top", or null for items without a colour (plain text, e.g. for messages and labels)
export const lineColorsText = (color: Color | null, topColor?: Color | null) =>
  !color ? null : topColor ? `${colorLabel(color)} base, ${colorLabel(topColor).toLowerCase()} top` : colorLabel(color);

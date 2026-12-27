import ColorSwatch from "./ColorSwatch";
import { colorLabel } from "./colors";
import type { Color } from "./types";

// what each layer is called: "Black" for one colour; "base"/"top" for two; "bottom", "layer 2", ..., "top" for more
export function layerNames(count: number): string[] {
  if (count <= 1) return [];
  if (count === 2) return ["base", "top"];
  return Array.from({ length: count }, (_, i) => (i === 0 ? "bottom" : i === count - 1 ? "top" : `layer ${i + 1}`));
}

// the colours of a cart/order line, one row per layer, top layer first (as stacked); "—" for no colour
export default function LineColors({ colors, size = 20 }: { colors: Color[]; size?: number }) {
  if (colors.length === 0) {
    return <span className="text-muted" title="No colour">—</span>;
  }
  if (colors.length === 1) {
    return (
      <span className="d-inline-flex align-items-center gap-2">
        <ColorSwatch color={colors[0]} size={size} />
        {colorLabel(colors[0])}
      </span>
    );
  }
  const names = layerNames(colors.length);
  return (
    <span className="d-inline-flex flex-column gap-1">
      {colors
        .map((c, i) => (
          <span key={i} className="d-inline-flex align-items-center gap-2">
            <ColorSwatch color={c} size={size} />
            {colorLabel(c)} <span className="text-muted small">{names[i]}</span>
          </span>
        ))
        .reverse()}
    </span>
  );
}

// "Black"; "Black base, white top"; "Black bottom, white, green top"; null for no colour (plain text for messages)
export function lineColorsText(colors: Color[]): string | null {
  if (colors.length === 0) return null;
  const labels = colors.map((c, i) => (i === 0 ? colorLabel(c) : colorLabel(c).toLowerCase()));
  if (labels.length === 1) return labels[0];
  return labels.map((l, i) => (i === 0 ? `${l} ${labels.length === 2 ? "base" : "bottom"}` : i === labels.length - 1 ? `${l} top` : l)).join(", ");
}

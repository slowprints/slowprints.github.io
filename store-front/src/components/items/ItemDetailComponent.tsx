import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { retrieveColorOptions } from "../../api/ColorApiService";
import { retrieveItem, retrieveItemLines, retrieveItemPhotos } from "../../api/ItemApiService";
import { useCart } from "../cart/CartContext";
import ColorSwatch from "./ColorSwatch";
import ItemGallery from "./ItemGallery";
import { lineColorsText } from "./LineColors";
import { colorLabel, sortColors } from "./colors";
import { formatCents, formatPrice, toCents } from "../../utils/money";
import { formatPercent, priceLines, quantityByPrice, rulesForPrice, totalQuantity, universalRules } from "../../utils/pricing";
import { useDiscountRules } from "../discount/DiscountRulesContext";
import type { Color, Item, ItemLine, ItemPhoto } from "./types";

const MIN_QTY = 1;
const MAX_QTY = 999;
const MAX_CUSTOM_TEXT = 500; // same limits as CheckoutService
const MAX_SET_TEXT = 500;

const sizeText = (line: ItemLine) =>
  `Size ${line.size} · ${line.length} × ${line.width}${line.height ? ` × ${line.height}` : ""}`;

const DIMENSION_UNIT = "cm";

// "12 × 4 cm (L × W)" for flat items (height 0 or empty), "7.5 × 7.5 × 6 cm (L × W × H)" otherwise
function dimensionsText(line: ItemLine): string {
  const hasHeight = line.height != null && line.height > 0;
  const sizes = hasHeight ? [line.length, line.width, line.height] : [line.length, line.width];
  return `${sizes.join(" × ")} ${DIMENSION_UNIT} (${hasHeight ? "L × W × H" : "L × W"})`;
}

// Child page of Items: pick size, quantity and color, then add to cart
export default function ItemDetailComponent() {
  const { id } = useParams<{ id: string }>();
  const { addToCart, lines: cartLines } = useCart();
  const rules = useDiscountRules();

  const [item, setItem] = useState<Item | null>(null);
  const [lines, setLines] = useState<ItemLine[]>([]);
  const [photos, setPhotos] = useState<ItemPhoto[]>([]);
  const [colors, setColors] = useState<Color[]>([]); // colors offered for this item
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  const [selectedLineId, setSelectedLineId] = useState<number | null>(null);
  const [quantityInput, setQuantityInput] = useState<string>("1"); // string so the box can be cleared while typing
  const [layerColors, setLayerColors] = useState<(Color | null)[]>([]); // one per colour layer, bottom first
  const [customText, setCustomText] = useState<string>(""); // custom items: what the customer wants made
  const [asSet, setAsSet] = useState<boolean>(false); // items with sets: order as a set
  const [setText, setSetText] = useState<string>(""); // what the set should include
  const [addedMessage, setAddedMessage] = useState<string | null>(null);

  useEffect(() => {
    if (!id) return;
    setLoading(true);
    setError(null);
    setLayerColors([]);
    setCustomText("");
    setAsSet(false);
    setSetText("");
    setQuantityInput("1");
    setAddedMessage(null);

    Promise.all([retrieveItem(Number(id)), retrieveItemLines(Number(id)), retrieveItemPhotos(Number(id)),
      retrieveColorOptions()])
      .then(([itemResponse, linesResponse, photosResponse, colorsResponse]) => {
        if (!itemResponse.data) {
          setError(`Item ${id} not found.`);
          return;
        }
        const sorted = [...linesResponse.data].sort((a, b) => a.size - b.size);
        setItem(itemResponse.data);
        setLines(sorted);
        setPhotos(photosResponse.data);
        // shared in-stock colors for every item, unless the backend is set to per-item colors
        // (app.colors.per-item=true), in which case each item's own list is used as before
        const offered = sortColors(colorsResponse.data.perItem ? itemResponse.data.colors : colorsResponse.data.available);
        setColors(offered);
        // defaults: first size, quantity 1 (set above), first color -> "Add to cart" works right away
        setSelectedLineId(sorted[0]?.itemLineId ?? null);
        // one colour per layer, each different where possible so the layers are visible
        setLayerColors(Array.from({ length: itemResponse.data.colourLayers ?? 1 },
          (_, i) => (offered.length ? offered[i % offered.length] : null)));
      })
      .catch((err) => {
        console.log(err);
        setError("Could not load this item.");
      })
      .finally(() => setLoading(false));
  }, [id]);

  const selectedLine = lines.find((l) => l.itemLineId === selectedLineId) ?? null;
  const quantity = Number.parseInt(quantityInput, 10);
  const quantityValid = Number.isInteger(quantity) && quantity >= MIN_QTY && quantity <= MAX_QTY;
  const layerCount = item?.colourLayers ?? 1; // 0 = colour doesn't apply: no picker, ordered without one
  const noColour = layerCount === 0;
  const chosenColors = layerColors.filter((c): c is Color => !!c);
  const needsDescription = !!item?.custom;
  const descriptionMissing = needsDescription && customText.trim() === "";
  const colourChosen = noColour || (layerColors.length === layerCount && chosenColors.length === layerCount);
  const canAdd = !!selectedLine && quantityValid && colourChosen && !descriptionMissing;

  // discounts: universal rules (any item counts) when there are any, otherwise rules for the selected
  // size's price; plus how many already in the cart count towards them
  const universal = universalRules(rules);
  const universalMode = universal.length > 0;
  const matchingRules = universalMode ? universal : selectedLine ? rulesForPrice(rules, selectedLine.price) : [];
  const inCartCounted = universalMode
    ? totalQuantity(cartLines)
    : selectedLine
      ? quantityByPrice(cartLines).get(toCents(selectedLine.price)) ?? 0
      : 0;
  // what this quantity would cost once added (priced together with the current cart)
  const cost =
    selectedLine && quantityValid
      ? priceLines([...cartLines, { unitPrice: selectedLine.price, quantity }], rules).lines[cartLines.length]
      : null;
  // percent this quantity would get on its own; if the cart's items push it higher, say so next to the cost
  const percentAlone =
    selectedLine && quantityValid
      ? priceLines([{ unitPrice: selectedLine.price, quantity }], rules).lines[0].percent
      : 0;
  const discountFromCart = !!cost && cost.percent > percentAlone && inCartCounted > 0;
  // the next threshold not yet reached, for an "add N more" hint
  const nextRule = quantityValid
    ? matchingRules.find((r) => inCartCounted + quantity < r.minQuantity)
    : undefined;

  function handleAddToCart() {
    if (!item || !selectedLine || !quantityValid || !canAdd) return;
    const lineColors = noColour ? [] : chosenColors;
    const set = item.hasSet && asSet;
    addToCart({
      itemLineId: selectedLine.itemLineId,
      itemId: item.id,
      itemName: item.name,
      sizeLabel: lines.length > 1 ? `Size ${selectedLine.size}` : null,
      unitPrice: selectedLine.price,
      quantity,
      colors: lineColors,
      customText: needsDescription ? customText.trim() : null,
      set,
      setText: set ? setText.trim() || null : null,
    });
    setAddedMessage(
      `Added ${quantity} × ${item.name}${set ? " as a set" : ""}${lineColors.length ? ` (${lineColorsText(lineColors)})` : ""} to your cart.`,
    );
  }

  return (
    <div className="container py-4">
      <Link to="/items" className="d-inline-block mb-3">
        &larr; All items
      </Link>

      {loading && <div>Loading...</div>}
      {!loading && error && <div className="alert alert-danger">{error}</div>}

      {!loading && !error && item && (
        <div className="row g-4">
          {/* photos on the left (on top on phones), choices on the right */}
          <div className="col-md-5">
            <ItemGallery key={item.id} photos={photos} itemName={item.name} />
          </div>
        <div className="col-md-7 item-detail">
          <h1 className="text-capitalize mb-3">{item.name}</h1>

          {/* Description (hidden until one is written); keeps the line breaks typed in the database */}
          {item.description?.trim() && <p className="item-description mb-4">{item.description.trim()}</p>}

          {lines.length === 0 ? (
            <p className="text-muted">This item isn't for sale yet (no price set).</p>
          ) : (
            <>
              {/* Size (only when there's a choice) */}
              {lines.length > 1 && (
                <div className="mb-3">
                  <div className="form-label fw-semibold">Size</div>
                  <div className="d-flex flex-wrap gap-2" role="group" aria-label="Size">
                    {lines.map((line) => (
                      <button
                        key={line.itemLineId}
                        type="button"
                        className={`btn ${line.itemLineId === selectedLineId ? "btn-dark" : "btn-outline-dark"}`}
                        aria-pressed={line.itemLineId === selectedLineId}
                        onClick={() => setSelectedLineId(line.itemLineId)}
                      >
                        {sizeText(line)} — {formatPrice(line.price)}
                      </button>
                    ))}
                  </div>
                </div>
              )}

              {/* Price */}
              <p className="mb-3">
                <span className="fw-semibold">Price:</span>{" "}
                {selectedLine && `${formatPrice(selectedLine.price)} each`}
              </p>

              {/* Dimensions of the selected size (item_line length, width, height) */}
              {selectedLine && (
                <p className="mb-3">
                  <span className="fw-semibold">Dimensions:</span> {dimensionsText(selectedLine)}
                </p>
              )}

              {/* Discount note: universal rules, or the rules matching this price */}
              {selectedLine && matchingRules.length > 0 && (
                <div className="discount-note-box mb-3">
                  {matchingRules.map((rule) => (
                    <div key={rule.id} className="fw-semibold">
                      Buy {rule.minQuantity}+{universalMode && " items"}, save {formatPercent(rule.discountPercent)}
                    </div>
                  ))}
                  <div className="small">
                    {universalMode
                      ? "Quantity discount applies to the same item"
                      : `All items priced ${formatPrice(selectedLine.price)} count together, including other items in your cart`}
                    {inCartCounted > 0 && ` (you have ${inCartCounted} already)`}.
                  </div>
                </div>
              )}

              {/* Quantity: number box (browser shows up/down arrows) */}
              <div className="mb-3">
                <label htmlFor="quantity" className="form-label fw-semibold">Quantity</label>
                <input
                  id="quantity"
                  type="number"
                  className={`form-control qty-input${quantityValid ? "" : " is-invalid"}`}
                  min={MIN_QTY}
                  max={MAX_QTY}
                  step={1}
                  value={quantityInput}
                  onChange={(e) => setQuantityInput(e.target.value)}
                />
                <div className="invalid-feedback">Enter a whole number from {MIN_QTY} to {MAX_QTY}.</div>
              </div>

              {/* Color: none for 0 layers, one picker, or one per layer (bottom first) */}
              {noColour ? null : colors.length === 0 ? (
                <div className="mb-3">
                  <div className="form-label fw-semibold">Color</div>
                  <p className="text-muted">No colors available for this item yet.</p>
                </div>
              ) : layerCount === 1 ? (
                <ColorPicker label="Color" colors={colors} value={layerColors[0] ?? null} onChange={(c) => setLayerColors([c])} />
              ) : (
                Array.from({ length: layerCount }, (_, i) => (
                  <ColorPicker
                    key={i}
                    label={layerCount === 2 ? (i === 0 ? "Base colour" : "Top colour") : `Layer ${i + 1} colour`}
                    hint={i === 0 ? "bottom layer" : i === layerCount - 1 ? "top layer" : undefined}
                    colors={colors}
                    value={layerColors[i] ?? null}
                    onChange={(c) => setLayerColors((cur) => cur.map((old, j) => (j === i ? c : old)))}
                  />
                ))
              )}

              {/* Custom items: the customer describes what they'd like made */}
              {needsDescription && (
                <div className="mb-3">
                  <label htmlFor="customText" className="form-label fw-semibold">Describe your {item.name}</label>
                  <textarea
                    id="customText"
                    className="form-control item-text-input"
                    rows={3}
                    maxLength={MAX_CUSTOM_TEXT}
                    required
                    placeholder="What should it say or show? Any details like size, wording or style."
                    value={customText}
                    onChange={(e) => setCustomText(e.target.value)}
                  />
                  <div className="form-text">
                    {customText.length > MAX_CUSTOM_TEXT - 100
                      ? `${MAX_CUSTOM_TEXT - customText.length} characters left`
                      : "Needed before adding to cart."}
                  </div>
                </div>
              )}

              {/* Items that come in sets: order as a set, and say what it should include */}
              {item.hasSet && (
                <div className="item-set-box mb-3">
                  <div className="fw-semibold mb-1">Sets</div>
                  <div className="form-check">
                    <input
                      id="asSet"
                      type="checkbox"
                      className="form-check-input"
                      checked={asSet}
                      onChange={(e) => setAsSet(e.target.checked)}
                    />
                    <label htmlFor="asSet" className="form-check-label">Order as a set</label>
                  </div>
                  {asSet && (
                    <div className="mt-2">
                      <label htmlFor="setText" className="form-label small mb-1">
                        What should the set include? <span className="text-muted">(optional)</span>
                      </label>
                      <textarea
                        id="setText"
                        className="form-control item-text-input"
                        rows={2}
                        maxLength={MAX_SET_TEXT}
                        placeholder="e.g. one of each colour, or 2 black + 3 white"
                        value={setText}
                        onChange={(e) => setSetText(e.target.value)}
                      />
                    </div>
                  )}
                </div>
              )}

              {/* Cost = quantity x price, minus any quantity discount */}
              <div className="mb-3">
                <p className="fs-4 mb-0">
                  <span className="fw-semibold">Cost:</span>{" "}
                  {!cost && "—"}
                  {cost && cost.discountCents === 0 && formatCents(cost.subtotalCents)}
                  {cost && cost.discountCents > 0 && (
                    <>
                      <s className="text-muted fs-5">{formatCents(cost.subtotalCents)}</s>{" "}
                      {formatCents(cost.totalCents)}{" "}
                      <span className="badge text-bg-success align-middle fs-6">{formatPercent(cost.percent)} off</span>
                    </>
                  )}
                </p>
                {discountFromCart && cost && (
                  <div className="small text-success">
                    {formatPercent(cost.percent)} off because of the {inCartCounted} in your cart
                  </div>
                )}
                {nextRule && selectedLine && (
                  <div className="small text-success">
                    Add {nextRule.minQuantity - inCartCounted - quantity} more
                    {universalMode ? " of the same item" : ` at ${formatPrice(selectedLine.price)}`} to
                    save {formatPercent(nextRule.discountPercent)}.
                  </div>
                )}
              </div>

              <button type="button" className="btn btn-primary btn-lg" disabled={!canAdd} onClick={handleAddToCart}>
                Add to cart
              </button>
              {!noColour && !colourChosen && colors.length > 0 && <span className="ms-3 text-muted">Pick a color first</span>}
              {colourChosen && descriptionMissing && <span className="ms-3 text-muted">Describe your {item.name} first</span>}

              {addedMessage && (
                <div className="alert alert-success mt-3 d-flex flex-wrap gap-2 align-items-center" role="status">
                  {addedMessage}
                  <Link to="/cart" className="alert-link">View cart</Link>
                </div>
              )}
            </>
          )}
        </div>
        </div>
      )}
    </div>
  );
}

// a row of colour swatches with a label showing the chosen colour
function ColorPicker({ label, hint, colors, value, onChange }: {
  label: string;
  hint?: string; // e.g. "bottom layer"
  colors: Color[];
  value: Color | null;
  onChange: (color: Color) => void;
}) {
  return (
    <div className="mb-3">
      <div className="form-label">
        <span className="fw-semibold">{label}:</span> {value ? colorLabel(value) : "none selected"}
        {hint && <span className="text-muted small"> ({hint})</span>}
      </div>
      <div className="d-flex flex-wrap gap-2" role="group" aria-label={label}>
        {colors.map((c) => (
          <ColorSwatch key={c} color={c} selected={c === value} onSelect={onChange} />
        ))}
      </div>
    </div>
  );
}

import { useEffect, useState, type FormEvent } from "react";
import { Link } from "react-router-dom";
import { submitCheckout, type CheckoutResponse } from "../../api/CheckoutApiService";
import LineColors, { lineColorsText } from "../items/LineColors";
import { formatCents, formatPrice } from "../../utils/money";
import { deliveryFeeCents, formatPercent, priceLines } from "../../utils/pricing";
import { useDelivery, useDiscountRules, useMixedColors } from "../discount/DiscountRulesContext";
import { lineKey, useCart } from "./CartContext";

const MAX_QTY = 999;
const MAX_DESCRIPTION = 1000;

// Cart page: every line in the cart as a table, a total row, and the checkout form
export default function CartComponent() {
  const { lines, updateQuantity, removeLine, clearCart } = useCart();

  const [firstName, setFirstName] = useState("");
  const [lastName, setLastName] = useState("");
  const [streetAddress, setStreetAddress] = useState("");
  const [email, setEmail] = useState("");
  const [description, setDescription] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [placedOrder, setPlacedOrder] = useState<CheckoutResponse | null>(null);

  const rules = useDiscountRules();
  // same rules/rounding as the backend, so this total is what checkout will charge
  const mixedColors = useMixedColors();
  const priced = priceLines(lines, rules, mixedColors.reductionPercent);
  // delivery fee when the items (after discounts) cost less than the free-delivery amount
  const delivery = useDelivery();
  const feeCents = deliveryFeeCents(priced.totalCents, delivery);
  const toFreeDeliveryCents = feeCents > 0 ? delivery.freeFromCents - priced.totalCents : 0;

  function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    if (lines.length === 0) return;
    setSubmitting(true);
    setError(null);

    submitCheckout({
      firstName: firstName.trim(),
      lastName: lastName.trim(),
      streetAddress: streetAddress.trim(),
      email: email.trim(),
      description: description.trim() || null,
      lines: lines.map((l) => ({
        itemLineId: l.itemLineId,
        quantity: l.quantity,
        colors: l.colors,
        customText: l.customText ?? null,
        set: !!l.set,
        setText: l.set ? l.setText ?? null : null,
      })),
    })
      .then((response) => {
        setPlacedOrder(response.data);
        clearCart();
      })
      .catch((err) => {
        console.log(err);
        setError(err?.response?.data?.message ?? "Could not place your order. Please try again.");
      })
      .finally(() => setSubmitting(false));
  }

  // after a successful submit
  if (placedOrder) {
    return (
      <div className="container py-4">
        <div className="alert alert-success" role="status">
          <h2 className="h4">Order #{placedOrder.orderId} placed. Thank you!</h2>
          <p className="mb-1">Subtotal: {formatPrice(placedOrder.orderSubtotal)}</p>
          {placedOrder.totalDiscount > 0 && (
            <p className="mb-1">Quantity discount: −{formatPrice(placedOrder.totalDiscount)}</p>
          )}
          {placedOrder.deliveryFee > 0 && <p className="mb-1">Delivery fee: {formatPrice(placedOrder.deliveryFee)}</p>}
          <p className="mb-0 fw-semibold">Total: {formatPrice(placedOrder.grandTotal)}</p>
          {placedOrder.confirmationEmail && (
            <p className="mb-0 mt-3">
              A confirmation email is on its way to <strong>{email.trim()}</strong>. If you don't see it in a few
              minutes, check your spam folder.
            </p>
          )}
          <p className="mb-0 mt-2 small">
            Keep your order number: you can look up this order any time from <Link to="/login" className="alert-link">Log in</Link>.
          </p>
        </div>
        <Link to="/items" className="btn btn-outline-dark">Continue shopping</Link>
      </div>
    );
  }

  if (lines.length === 0) {
    return (
      <div className="container py-4">
        <h1 className="mb-3">Cart</h1>
        <p>Your cart is empty.</p>
        <Link to="/items" className="btn btn-outline-dark">Browse items</Link>
      </div>
    );
  }

  return (
    <div className="container py-4">
      <h1 className="mb-3">Cart</h1>

      <div className="table-responsive">
        <table className="table align-middle">
          <thead>
            <tr>
              <th scope="col">Item</th>
              <th scope="col">Quantity</th>
              <th scope="col">Color</th>
              <th scope="col" className="text-end">Price</th>
              <th scope="col"><span className="visually-hidden">Remove</span></th>
            </tr>
          </thead>
          <tbody>
            {lines.map((line, index) => (
              <tr key={lineKey(line)}>
                <td>
                  <Link to={`/items/${line.itemId}`} className="text-capitalize">{line.itemName}</Link>
                  {line.sizeLabel && <div className="small text-muted">{line.sizeLabel}</div>}
                  {line.customText && <div className="small text-muted line-note">Description: “{line.customText}”</div>}
                  {line.set && (
                    <div className="small text-muted line-note">
                      As a set{line.setText && `: “${line.setText}”`}
                    </div>
                  )}
                </td>
                <td>
                  <QuantityInput
                    quantity={line.quantity}
                    label={`Quantity of ${line.itemName}`}
                    onChange={(qty) => updateQuantity(lineKey(line), qty)}
                  />
                </td>
                <td>
                  <LineColors colors={line.colors} />
                </td>
                <td className="text-end">
                  {priced.lines[index].discountCents > 0 ? (
                    <>
                      <s className="text-muted small me-1">{formatCents(priced.lines[index].subtotalCents)}</s>
                      {formatCents(priced.lines[index].totalCents)}
                      <div className="small text-success">
                        {formatPercent(priced.lines[index].percent)} quantity discount
                        {priced.lines[index].mixed && <span className="text-muted" title={mixedColors.text ?? undefined}> (mixture of colors)</span>}
                      </div>
                    </>
                  ) : (
                    formatCents(priced.lines[index].subtotalCents)
                  )}
                  <div className="small text-muted">{formatPrice(line.unitPrice)} each</div>
                </td>
                <td className="text-end">
                  <button
                    type="button"
                    className="btn btn-sm btn-outline-danger"
                    onClick={() => removeLine(lineKey(line))}
                    aria-label={`Remove ${line.itemName}${line.colors.length ? ` (${lineColorsText(line.colors)})` : ""}`}
                  >
                    Remove
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
          <tfoot>
            {(priced.discountCents > 0 || feeCents > 0) && (
              <tr>
                <td colSpan={3}>Subtotal</td>
                <td className="text-end">{formatCents(priced.subtotalCents)}</td>
                <td />
              </tr>
            )}
            {priced.discountCents > 0 && (
              <tr className="text-success">
                <td colSpan={3}>Quantity discount</td>
                <td className="text-end">−{formatCents(priced.discountCents)}</td>
                <td />
              </tr>
            )}
            {feeCents > 0 && (
              <tr>
                <td colSpan={3}>
                  Delivery fee
                  <div className="small text-muted">
                    Add {formatCents(toFreeDeliveryCents)} more for free delivery
                  </div>
                </td>
                <td className="text-end">{formatCents(feeCents)}</td>
                <td />
              </tr>
            )}
            <tr className="fw-bold">
              <td colSpan={3}>Total</td>
              <td className="text-end">{formatCents(priced.totalCents + feeCents)}</td>
              <td />
            </tr>
          </tfoot>
        </table>
      </div>

      <form className="mt-4" style={{ maxWidth: 480 }} onSubmit={handleSubmit}>
        <h2 className="h5 mb-3">Your details</h2>
        <div className="row g-3">
          <div className="col-sm-6">
            <label htmlFor="firstName" className="form-label">First name</label>
            <input id="firstName" className="form-control" required maxLength={100}
              autoComplete="given-name" value={firstName} onChange={(e) => setFirstName(e.target.value)} />
          </div>
          <div className="col-sm-6">
            <label htmlFor="lastName" className="form-label">Last name</label>
            <input id="lastName" className="form-control" required maxLength={100}
              autoComplete="family-name" value={lastName} onChange={(e) => setLastName(e.target.value)} />
          </div>
          <div className="col-12">
            <label htmlFor="streetAddress" className="form-label">Delivery Location / Street address</label>
            <input id="streetAddress" className="form-control" required maxLength={255}
              autoComplete="street-address" placeholder="e.g. 123 Maple St, Unit 4, Toronto, ON M5V 2T6"
              value={streetAddress} onChange={(e) => setStreetAddress(e.target.value)} />
            <div className="form-text">Where your order will be delivered. Can be an intersection, postal code, or you can inform me via email/ig</div>
          </div>
          <div className="col-12">
            <label htmlFor="email" className="form-label">Email</label>
            <input id="email" type="email" className="form-control" required maxLength={255}
              autoComplete="email" value={email} onChange={(e) => setEmail(e.target.value)} />
          </div>
          <div className="col-12">
            <label htmlFor="description" className="form-label">
              Description <span className="text-muted fw-normal">(optional)</span>
            </label>
            <textarea id="description" className="form-control" rows={3} maxLength={MAX_DESCRIPTION}
              placeholder="Anything we should know: special requests, delivery instructions, questions..."
              value={description} onChange={(e) => setDescription(e.target.value)} />
            {description.length > MAX_DESCRIPTION - 100 && (
              <div className="form-text">{MAX_DESCRIPTION - description.length} characters left</div>
            )}
          </div>
        </div>

        {error && <div className="alert alert-danger mt-3" role="alert">{error}</div>}

        <button type="submit" className="btn btn-primary btn-lg mt-3" disabled={submitting}>
          {submitting ? "Submitting..." : "Submit order"}
        </button>
      </form>
    </div>
  );
}

// Quantity box for one cart line. The box is controlled, so it never shows a different number from the
// one being priced: an empty or out-of-range entry is marked invalid, and goes back to the cart's
// quantity when you leave the box.
function QuantityInput({ quantity, label, onChange }: { quantity: number; label: string; onChange: (qty: number) => void }) {
  const [draft, setDraft] = useState(String(quantity));

  // follow changes made elsewhere (e.g. more added from the item page)
  useEffect(() => setDraft(String(quantity)), [quantity]);

  const parsed = Number(draft);
  const valid = /^\d+$/.test(draft) && parsed >= 1 && parsed <= MAX_QTY;

  return (
    <>
      <input
        type="number"
        className={`form-control form-control-sm qty-input${valid ? "" : " is-invalid"}`}
        min={1}
        max={MAX_QTY}
        step={1}
        value={draft}
        aria-label={label}
        aria-invalid={!valid}
        onChange={(e) => {
          setDraft(e.target.value);
          const qty = Number(e.target.value);
          if (/^\d+$/.test(e.target.value) && qty >= 1 && qty <= MAX_QTY) onChange(qty);
        }}
        onBlur={() => { if (!valid) setDraft(String(quantity)); }}
      />
      {!valid && <div className="invalid-feedback">1 to {MAX_QTY}; still priced at {quantity}</div>}
    </>
  );
}

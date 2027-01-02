import type { OrderDetails } from "../../api/OrderApiService";
import LineColors from "../items/LineColors";
import { formatPrice } from "../../utils/money";
import { formatPercent } from "../../utils/pricing";

// every order item line of one order, with totals; used by the customer and admin pages
export default function OrderLinesTable({ order }: { order: OrderDetails }) {
  if (order.lines.length === 0) {
    return <p className="text-muted mb-0">This order has no items.</p>;
  }

  return (
    <div className="table-responsive">
      <table className="table table-sm align-middle mb-0">
        <thead>
          <tr>
            <th scope="col">Item</th>
            <th scope="col">Quantity</th>
            <th scope="col">Color</th>
            <th scope="col" className="text-end">Price</th>
            <th scope="col" className="text-end">Total</th>
          </tr>
        </thead>
        <tbody>
          {order.lines.map((line) => (
            <tr key={line.orderItemsLineId}>
              <td>
                <span className="text-capitalize">{line.itemName}</span>
                {line.multipleSizes && line.size !== null && (
                  <div className="small text-muted">Size {line.size}</div>
                )}
                {line.customText && (
                  <div className="small text-muted line-note">
                    Description: “{line.customText}”{line.customFont && ` (${line.customFont.toLowerCase().replaceAll("_", " ")})`}
                  </div>
                )}
                {line.set && (
                  <div className="small text-muted line-note">
                    As a set{line.setText && `: “${line.setText}”`}
                  </div>
                )}
              </td>
              <td>{line.quantity}</td>
              <td>
                <LineColors colors={line.colors ?? []} size={18} />
              </td>
              <td className="text-end">{formatPrice(line.unitPrice)}</td>
              <td className="text-end">
                {line.discountAmount > 0 ? (
                  <>
                    <s className="text-muted small me-1">{formatPrice(line.lineSubtotal)}</s>
                    {formatPrice(line.lineTotal)}
                    <div className="small text-success">{formatPercent(line.discountPercent)} quantity discount</div>
                  </>
                ) : (
                  formatPrice(line.lineTotal)
                )}
              </td>
            </tr>
          ))}
        </tbody>
        <tfoot>
          {(order.totalDiscount > 0 || order.deliveryFee > 0) && (
            <tr>
              <td colSpan={4}>Subtotal</td>
              <td className="text-end">{formatPrice(order.orderSubtotal)}</td>
            </tr>
          )}
          {order.totalDiscount > 0 && (
            <tr className="text-success">
              <td colSpan={4}>Quantity discount</td>
              <td className="text-end">−{formatPrice(order.totalDiscount)}</td>
            </tr>
          )}
          {order.deliveryFee > 0 && (
            <tr>
              <td colSpan={4}>Delivery fee</td>
              <td className="text-end">{formatPrice(order.deliveryFee)}</td>
            </tr>
          )}
          <tr className="fw-bold">
            <td colSpan={4}>Total</td>
            <td className="text-end">{formatPrice(order.grandTotal)}</td>
          </tr>
        </tfoot>
      </table>
    </div>
  );
}

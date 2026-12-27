import { formatPercent, universalRules } from "../../utils/pricing";
import { useDiscountRules, useMixedColors } from "./DiscountRulesContext";
import "./discount.css";

// "Discount Quantities" table of the universal rules (buy X of one item, get Y% off; each item counts on its own).
// Shows nothing when there are no active universal rules.
export default function DiscountTable() {
  const rules = universalRules(useDiscountRules());
  const mixedColors = useMixedColors();
  if (rules.length === 0) return null;

  return (
    <section className="discount-table mx-auto" aria-labelledby="discount-quantities">
      <h2 id="discount-quantities" className="h4 text-center mb-3">Discount Quantities</h2>
      <table className="table table-sm mb-2">
        <thead>
          <tr>
            <th scope="col">Quantity</th>
            <th scope="col" className="text-end">Percentage off</th>
          </tr>
        </thead>
        <tbody>
          {rules.map((rule) => (
            <tr key={rule.id}>
              <td>{rule.minQuantity}+ items</td>
              <td className="text-end">{formatPercent(rule.discountPercent)}</td>
            </tr>
          ))}
        </tbody>
      </table>
      <p className="text-center text-secondary small mb-0">These rules apply to all items of the same color.</p>
      {mixedColors.text && <p className="text-center text-secondary small mt-2 mb-0">{mixedColors.text}</p>}
    </section>
  );
}

import { createContext, useContext, useEffect, useState, type ReactNode } from "react";
import { retrieveAllDiscountRules, type DiscountRule } from "../../api/DiscountApiService";

// discount rules are loaded once and shared by the item cards, item page and cart
const DiscountRulesContext = createContext<DiscountRule[]>([]);

export const useDiscountRules = (): DiscountRule[] => useContext(DiscountRulesContext);

export default function DiscountRulesProvider({ children }: { children: ReactNode }) {
  const [rules, setRules] = useState<DiscountRule[]>([]);

  useEffect(() => {
    // if this fails the store still works, just without discount notes/prices
    retrieveAllDiscountRules()
      .then((response) => setRules(response.data))
      .catch((err) => console.log(err));
  }, []);

  return <DiscountRulesContext.Provider value={rules}>{children}</DiscountRulesContext.Provider>;
}

import { createContext, useContext, useEffect, useState, type ReactNode } from "react";
import { retrieveAllDiscountRules, type DiscountRule } from "../../api/DiscountApiService";
import { retrieveStoreInfo } from "../../api/InfoApiService";

// discount rules are loaded once and shared by the item cards, item page and cart
const DiscountRulesContext = createContext<DiscountRule[]>([]);

// a mixture of colors (same size of an item in several colour combinations) gets a smaller discount:
// the reduction (app.discount.mixed-colors-reduction-percent) and its note (app.info.mixed-colors) from GET /info
export type MixedColors = { reductionPercent: number; text: string | null };
const MixedColorsContext = createContext<MixedColors>({ reductionPercent: 0, text: null });

export const useDiscountRules = (): DiscountRule[] => useContext(DiscountRulesContext);
export const useMixedColors = (): MixedColors => useContext(MixedColorsContext);

export default function DiscountRulesProvider({ children }: { children: ReactNode }) {
  const [rules, setRules] = useState<DiscountRule[]>([]);
  const [mixedColors, setMixedColors] = useState<MixedColors>({ reductionPercent: 0, text: null });

  useEffect(() => {
    // if these fail the store still works, just without discount notes/prices (checkout always charges correctly)
    retrieveAllDiscountRules()
      .then((response) => setRules(response.data))
      .catch((err) => console.log(err));
    retrieveStoreInfo()
      .then((response) =>
        setMixedColors({ reductionPercent: response.data.mixedColorsReductionPercent ?? 0, text: response.data.mixedColors }))
      .catch((err) => console.log(err));
  }, []);

  return (
    <DiscountRulesContext.Provider value={rules}>
      <MixedColorsContext.Provider value={mixedColors}>{children}</MixedColorsContext.Provider>
    </DiscountRulesContext.Provider>
  );
}

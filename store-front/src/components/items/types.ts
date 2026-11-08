// mirrors com.spring.store.items.Color
export type Color =
  | "BLACK"
  | "WHITE"
  | "BROWN"
  | "GREY"
  | "SILVER"
  | "BLUE_GREY"
  | "BLUE"
  | "GREEN"
  | "RED"
  | "PINK"
  | "PURPLE"
  | "ORANGE"
  | "YELLOW";

// mirrors com.spring.store.items.Item
export type Item = {
  id: number;
  name: string;
  media: string | null; // link to a photo or youtube video
  custom: boolean;
  colors: Color[]; // colors this item can be ordered in
};

// mirrors com.spring.store.itemline.ItemLine: one size of an item, with its price
export type ItemLine = {
  itemLineId: number;
  itemId: number;
  length: number;
  width: number;
  height: number | null;
  size: number;
  price: number;
};

export type ItemCardProps = {
  item: Item;
  lines: ItemLine[]; // this item's sizes, used to show its price
};

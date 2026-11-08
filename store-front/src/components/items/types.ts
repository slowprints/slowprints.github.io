// mirrors com.spring.store.items.Item
export type Item = {
  id: number;
  name: string;
  media: string | null; // link to a photo or youtube video
  custom: boolean;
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
};

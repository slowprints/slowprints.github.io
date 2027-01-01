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
  custom: boolean; // item page shows a "Describe your ..." box
  customRequired: boolean; // custom items only: the description must be filled in (otherwise optional)
  description: string | null; // shown on the item page; null until written
  colors: Color[]; // colors this item can be ordered in
  hasSet: boolean; // item page offers "order as a set"
  colourLayers: number; // colours it's ordered in, bottom layer first: 0 = no colour, 1 = one, 2 = base + top, up to 4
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

// mirrors com.spring.store.itemphoto.ItemPhoto
export type ItemPhoto = {
  id: number;
  itemId: number;
  url: string; // e.g. /photos/bookmark.jpg (served from store-front/public)
  sortOrder: number; // lowest first; the first photo is the main one
  altText: string | null;
};

export type ItemCardProps = {
  item: Item;
  lines: ItemLine[]; // this item's sizes, used to show its price
  photos: ItemPhoto[]; // in display order; the first is the main photo (empty if none)
};

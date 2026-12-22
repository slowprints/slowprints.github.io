import { useRef, useState, type KeyboardEvent, type TouchEvent } from "react";

const SWIPE_MIN_PX = 40; // how far a finger must move sideways to count as a swipe

// Shared by the item page gallery and the item cards: which photo is showing, previous/next
// (wrapping around), left/right arrow keys and touch swipes.
export function usePhotoCarousel(count: number) {
  const [selectedIndex, setSelectedIndex] = useState(0);
  const touchStartX = useRef<number | null>(null);

  const index = count === 0 ? 0 : Math.min(selectedIndex, count - 1);
  const go = (by: number) => setSelectedIndex((index + by + count) % count);

  function onKeyDown(e: KeyboardEvent) {
    if (e.key === "ArrowLeft") { e.preventDefault(); go(-1); }
    else if (e.key === "ArrowRight") { e.preventDefault(); go(1); }
  }

  const swipeHandlers = {
    onTouchStart: (e: TouchEvent) => { touchStartX.current = e.touches[0].clientX; },
    onTouchEnd: (e: TouchEvent) => {
      if (touchStartX.current === null) return;
      const moved = e.changedTouches[0].clientX - touchStartX.current;
      touchStartX.current = null;
      if (Math.abs(moved) >= SWIPE_MIN_PX) go(moved < 0 ? 1 : -1); // swipe left = next photo
    },
  };

  return { index, go, select: setSelectedIndex, onKeyDown, swipeHandlers };
}

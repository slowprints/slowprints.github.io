import { apiClient } from "./ApiClient";

/* ---------- Gallery API Service ---------- */

// mirrors com.spring.store.gallery.InstagramPost / YoutubeVideo (tables instagram, youtube)
export type GalleryLink = {
  id: number;
  link: string;
};

export const retrieveInstagramPosts = () => apiClient.get<GalleryLink[]>("/instagram");

export const retrieveYoutubeVideos = () => apiClient.get<GalleryLink[]>("/youtube");

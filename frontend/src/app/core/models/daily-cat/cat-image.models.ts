export interface CatUserInfo {
  id: number;
  name: string;
}

export interface CatImageInfo {
  id: number;
  contentType: string;
  size: number;
  approved: boolean;
}

export interface FeatureCatImageInfo {
  id: number;
  imageId: string;
  likeCount: number;
  viewCount: number;
  drawDate: string;
}

export interface FeaturedCatLikeReport {
  isLiked: boolean;
  isReported: boolean;
}

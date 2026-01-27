declare namespace Api {
  namespace Resource {
    interface ResourceVO {
      id: number;
      title: string;
      resourceType: string;
      resourceTypeText: string;
      category: string;
      categoryText: string;
      content: string;
      fileUrl: string;
      thumbnail: string;
      tags: string;
      viewCount: number;
      likeCount: number;
      isFeatured: boolean;
      isPublished: boolean;
      createdByName: string;
      createdTime: string;
      updatedTime: string;
    }

    interface ResourceRequest {
      title: string;
      resourceType: string;
      category: string;
      content?: string;
      fileUrl?: string;
      thumbnail?: string;
      tags?: string;
      isFeatured?: boolean;
      isPublished?: boolean;
    }
  }
}

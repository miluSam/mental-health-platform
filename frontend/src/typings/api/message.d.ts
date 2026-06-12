declare namespace Api {
  namespace Message {
    interface MessageVO {
      id: number;
      type: string;
      title: string;
      content: string;
      time: string;
      isRead: boolean;
      relatedId?: number;
      senderName?: string;
    }
  }
}

declare namespace Api {
  namespace Chat {
    interface ChatMessageVO {
      id: number;
      senderId: number;
      senderName: string;
      senderAvatar?: string;
      receiverId: number;
      receiverName: string;
      content: string;
      messageType: string;
      isRead: boolean;
      createdTime: string;
      isMine: boolean;
    }
    
    interface ConversationVO {
      id: number;
      name: string;
      avatar?: string;
      userType: string;
      lastMessage: string;
      lastTime: string;
      unreadCount: number;
      certifications?: string[]; // 已认证的资质名称列表
    }
    
    interface ChatSendRequest {
      receiverId: number;
      content: string;
      messageType?: string;
    }
  }
}

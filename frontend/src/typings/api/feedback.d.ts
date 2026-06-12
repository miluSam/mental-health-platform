declare namespace Api {
  namespace Feedback {
    interface FeedbackVO {
      id: number;
      userId: number;
      userName: string;
      feedbackType: string;
      feedbackTypeText: string;
      relatedId: number;
      relatedName: string;
      title: string;
      content: string;
      rating: number;
      status: string;
      statusText: string;
      adminReply: string;
      createdTime: string;
      updatedTime: string;
    }

    interface FeedbackRequest {
      feedbackType: string;
      relatedId?: number;
      title: string;
      content: string;
      rating?: number;
    }
  }
}

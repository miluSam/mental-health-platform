declare namespace Api {
  namespace HelpContact {
    interface HelpContactVO {
      id: number;
      name: string;
      phone: string;
      address: string;
      hours: string;
      online: boolean;
      description: string;
      sortOrder: number;
      isEnabled: boolean;
      createdByName: string;
      createdTime: string;
    }
    
    interface HelpContactRequest {
      name: string;
      phone?: string;
      address?: string;
      hours?: string;
      online?: boolean;
      description?: string;
      sortOrder?: number;
      isEnabled?: boolean;
    }
  }
}

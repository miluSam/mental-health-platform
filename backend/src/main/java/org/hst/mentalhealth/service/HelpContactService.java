package org.hst.mentalhealth.service;

import org.hst.mentalhealth.dto.HelpContactRequest;
import org.hst.mentalhealth.dto.HelpContactVO;
import java.util.List;

public interface HelpContactService {
    
    List<HelpContactVO> getEnabledContacts();
    
    List<HelpContactVO> getAllContacts();
    
    HelpContactVO getContactById(Long id);
    
    HelpContactVO createContact(Long userId, HelpContactRequest request);
    
    HelpContactVO updateContact(Long userId, Long id, HelpContactRequest request);
    
    void deleteContact(Long id);
    
    void toggleEnabled(Long userId, Long id, Boolean enabled);
}

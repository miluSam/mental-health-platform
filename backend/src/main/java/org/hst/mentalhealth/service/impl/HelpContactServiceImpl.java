package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.dto.HelpContactRequest;
import org.hst.mentalhealth.dto.HelpContactVO;
import org.hst.mentalhealth.entity.HelpContact;
import org.hst.mentalhealth.entity.User;
import org.hst.mentalhealth.mapper.HelpContactMapper;
import org.hst.mentalhealth.mapper.UserMapper;
import org.hst.mentalhealth.service.HelpContactService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HelpContactServiceImpl implements HelpContactService {
    
    private final HelpContactMapper helpContactMapper;
    private final UserMapper userMapper;
    
    @Override
    public List<HelpContactVO> getEnabledContacts() {
        LambdaQueryWrapper<HelpContact> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HelpContact::getIsEnabled, true)
               .orderByAsc(HelpContact::getSortOrder)
               .orderByDesc(HelpContact::getCreatedTime);
        return helpContactMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<HelpContactVO> getAllContacts() {
        LambdaQueryWrapper<HelpContact> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(HelpContact::getSortOrder)
               .orderByDesc(HelpContact::getCreatedTime);
        return helpContactMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public HelpContactVO getContactById(Long id) {
        HelpContact contact = helpContactMapper.selectById(id);
        if (contact == null) {
            throw new RuntimeException("求助渠道不存在");
        }
        return toVO(contact);
    }
    
    @Override
    public HelpContactVO createContact(Long userId, HelpContactRequest request) {
        HelpContact contact = new HelpContact();
        contact.setName(request.getName());
        contact.setPhone(request.getPhone());
        contact.setAddress(request.getAddress());
        contact.setHours(request.getHours());
        contact.setOnline(request.getOnline() != null ? request.getOnline() : false);
        contact.setDescription(request.getDescription());
        contact.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        contact.setIsEnabled(request.getIsEnabled() != null ? request.getIsEnabled() : true);
        contact.setCreatedBy(userId);
        contact.setCreatedTime(LocalDateTime.now());
        contact.setUpdatedBy(userId);
        contact.setUpdatedTime(LocalDateTime.now());
        
        helpContactMapper.insert(contact);
        return toVO(contact);
    }
    
    @Override
    public HelpContactVO updateContact(Long userId, Long id, HelpContactRequest request) {
        HelpContact contact = helpContactMapper.selectById(id);
        if (contact == null) {
            throw new RuntimeException("求助渠道不存在");
        }
        
        if (request.getName() != null) contact.setName(request.getName());
        if (request.getPhone() != null) contact.setPhone(request.getPhone());
        if (request.getAddress() != null) contact.setAddress(request.getAddress());
        if (request.getHours() != null) contact.setHours(request.getHours());
        if (request.getOnline() != null) contact.setOnline(request.getOnline());
        if (request.getDescription() != null) contact.setDescription(request.getDescription());
        if (request.getSortOrder() != null) contact.setSortOrder(request.getSortOrder());
        if (request.getIsEnabled() != null) contact.setIsEnabled(request.getIsEnabled());
        contact.setUpdatedBy(userId);
        contact.setUpdatedTime(LocalDateTime.now());
        
        helpContactMapper.updateById(contact);
        return toVO(contact);
    }
    
    @Override
    public void deleteContact(Long id) {
        helpContactMapper.deleteById(id);
    }
    
    @Override
    public void toggleEnabled(Long userId, Long id, Boolean enabled) {
        HelpContact contact = helpContactMapper.selectById(id);
        if (contact == null) {
            throw new RuntimeException("求助渠道不存在");
        }
        contact.setIsEnabled(enabled);
        contact.setUpdatedBy(userId);
        contact.setUpdatedTime(LocalDateTime.now());
        helpContactMapper.updateById(contact);
    }
    
    private HelpContactVO toVO(HelpContact contact) {
        HelpContactVO vo = new HelpContactVO();
        vo.setId(contact.getId());
        vo.setName(contact.getName());
        vo.setPhone(contact.getPhone());
        vo.setAddress(contact.getAddress());
        vo.setHours(contact.getHours());
        vo.setOnline(contact.getOnline());
        vo.setDescription(contact.getDescription());
        vo.setSortOrder(contact.getSortOrder());
        vo.setIsEnabled(contact.getIsEnabled());
        vo.setCreatedTime(contact.getCreatedTime());
        
        if (contact.getCreatedBy() != null) {
            User user = userMapper.selectById(contact.getCreatedBy());
            if (user != null) {
                vo.setCreatedByName(user.getRealName());
            }
        }
        return vo;
    }
}

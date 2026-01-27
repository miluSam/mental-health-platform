package org.hst.mentalhealth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.hst.mentalhealth.entity.ChatMessage;

import java.util.List;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
    
    /**
     * 获取用户的所有会话对象ID
     */
    @Select("SELECT DISTINCT CASE WHEN sender_id = #{userId} THEN receiver_id ELSE sender_id END as partner_id " +
            "FROM chat_messages WHERE sender_id = #{userId} OR receiver_id = #{userId}")
    List<Long> findConversationPartnerIds(@Param("userId") Long userId);
    
    /**
     * 获取与某用户的未读消息数
     */
    @Select("SELECT COUNT(*) FROM chat_messages WHERE sender_id = #{partnerId} AND receiver_id = #{userId} AND is_read = false")
    Integer countUnreadFromPartner(@Param("userId") Long userId, @Param("partnerId") Long partnerId);
    
    /**
     * 获取与某用户的最后一条消息
     */
    @Select("SELECT * FROM chat_messages WHERE (sender_id = #{userId} AND receiver_id = #{partnerId}) " +
            "OR (sender_id = #{partnerId} AND receiver_id = #{userId}) ORDER BY created_time DESC LIMIT 1")
    ChatMessage findLastMessage(@Param("userId") Long userId, @Param("partnerId") Long partnerId);
}

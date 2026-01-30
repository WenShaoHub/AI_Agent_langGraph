package com.aichat.service;

import com.aichat.dto.*;
import com.aichat.entity.ChatMessage;
import com.aichat.entity.Conversation;
import com.aichat.repository.ChatMessageRepository;
import com.aichat.repository.ConversationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConversationService {
    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final AiService aiService;

    public ConversationResponse createConversation(CreateConversationRequest request) {
        Conversation conversation = new Conversation();
        conversation.setUserId(request.getUserId());
        conversation.setTitle(request.getTitle() != null ? request.getTitle() : "新对话");
        
        conversation = conversationRepository.save(conversation);
        log.info("创建会话: id={}, userId={}", conversation.getId(), conversation.getUserId());
        
        return new ConversationResponse(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getCreatedAt()
        );
    }

    public ConversationResponse getConversation(Long id) {
        Conversation conversation = conversationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("会话不存在: " + id));
        
        return new ConversationResponse(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getCreatedAt()
        );
    }

    @Transactional
    public SendMessageResponse sendMessage(Long conversationId, SendMessageRequest request) {
        // 验证会话存在
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("会话不存在: " + conversationId));

        // 保存用户消息
        ChatMessage userMessage = new ChatMessage();
        userMessage.setConversationId(conversationId);
        userMessage.setRole(ChatMessage.MessageRole.user);
        userMessage.setContent(request.getContent());
        userMessage = chatMessageRepository.save(userMessage);
        log.info("保存用户消息: conversationId={}, messageId={}", conversationId, userMessage.getId());

        // 获取历史消息
        List<ChatMessage> historyMessages = chatMessageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
        
        // 构建AI请求
        AiChatRequest aiRequest = new AiChatRequest();
        aiRequest.setSessionId("conv_" + conversationId);
        aiRequest.setMessages(historyMessages.stream()
                .map(msg -> new AiChatRequest.Message(
                        msg.getRole().name(),
                        msg.getContent()
                ))
                .collect(Collectors.toList()));

        // 调用AI服务
        AiChatResponse aiResponse = aiService.chat(aiRequest);
        log.info("AI回复: traceId={}", aiResponse.getTraceId());

        // 保存AI回复
        ChatMessage aiMessage = new ChatMessage();
        aiMessage.setConversationId(conversationId);
        aiMessage.setRole(ChatMessage.MessageRole.assistant);
        aiMessage.setContent(aiResponse.getReply());
        aiMessage = chatMessageRepository.save(aiMessage);
        log.info("保存AI消息: conversationId={}, messageId={}", conversationId, aiMessage.getId());

        // 构建响应
        return new SendMessageResponse(
                new MessageResponse(
                        userMessage.getRole().name(),
                        userMessage.getContent(),
                        userMessage.getCreatedAt()
                ),
                new MessageResponse(
                        aiMessage.getRole().name(),
                        aiMessage.getContent(),
                        aiMessage.getCreatedAt()
                )
        );
    }

    public List<MessageResponse> getMessages(Long conversationId) {
        List<ChatMessage> messages = chatMessageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
        return messages.stream()
                .map(msg -> new MessageResponse(
                        msg.getRole().name(),
                        msg.getContent(),
                        msg.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }
}

package com.nuaa.ai_prompthub.template;

import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.entity.PromptReview;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.PromptRepository;
import com.nuaa.ai_prompthub.repository.PromptReviewRepository;
import com.nuaa.ai_prompthub.review.ReviewChainFactory;
import com.nuaa.ai_prompthub.review.ReviewHandler;
import com.nuaa.ai_prompthub.review.ReviewResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TemplateMethodTest {

    private PromptRepository promptRepository;
    private AppUserRepository userRepository;
    private PromptReviewRepository promptReviewRepository;
    private ReviewChainFactory reviewChainFactory;
    private ReviewHandler mockChain;
    private AppUser author;
    private AppUser admin;
    private Prompt testPrompt;

    @BeforeEach
    void setUp() {
        promptRepository = mock(PromptRepository.class);
        userRepository = mock(AppUserRepository.class);
        promptReviewRepository = mock(PromptReviewRepository.class);
        reviewChainFactory = mock(ReviewChainFactory.class);
        mockChain = mock(ReviewHandler.class);

        author = new AppUser();
        author.setId(1L);
        author.setUsername("author");
        author.setRole("ROLE_USER");

        admin = new AppUser();
        admin.setId(2L);
        admin.setUsername("admin");
        admin.setRole("ROLE_ADMIN");

        testPrompt = new Prompt();
        testPrompt.setId(1L);
        testPrompt.setTitle("Test Prompt");
        testPrompt.setContent("Test Content");
        testPrompt.setStatus("DRAFT");
        testPrompt.setAuthor(author);
        testPrompt.setIsDeleted(false);

        when(promptRepository.save(any(Prompt.class))).thenReturn(testPrompt);
        when(promptReviewRepository.save(any(PromptReview.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void testPublishOperation_Success() {
        testPrompt.setStatus("PENDING");
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));
        when(userRepository.findById(2L)).thenReturn(Optional.of(admin));

        PublishOperation op = new PublishOperation(promptRepository, userRepository, promptReviewRepository);
        Prompt result = op.execute(1L, 2L);

        assertEquals("PUBLISHED", result.getStatus());
        verify(promptRepository).save(any(Prompt.class));
    }

    @Test
    void testRejectOperation_Success() {
        testPrompt.setStatus("PENDING");
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));
        when(userRepository.findById(2L)).thenReturn(Optional.of(admin));

        RejectOperation op = new RejectOperation(promptRepository, userRepository, promptReviewRepository);
        Prompt result = op.execute(1L, 2L);

        assertEquals("DRAFT", result.getStatus());
    }

    @Test
    void testRevertToDraftOperation_Success() {
        testPrompt.setStatus("OFFLINE");
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));

        RevertToDraftOperation op = new RevertToDraftOperation(promptRepository);
        Prompt result = op.execute(1L, 1L);

        assertEquals("DRAFT", result.getStatus());
    }

    @Test
    void testOfflineOperation_ByAuthor() {
        testPrompt.setStatus("PUBLISHED");
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));
        when(userRepository.findById(1L)).thenReturn(Optional.of(author));

        OfflineOperation op = new OfflineOperation(promptRepository, userRepository);
        Prompt result = op.execute(1L, 1L);

        assertEquals("OFFLINE", result.getStatus());
    }

    @Test
    void testOfflineOperation_ByAdmin() {
        testPrompt.setStatus("PUBLISHED");
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));
        when(userRepository.findById(2L)).thenReturn(Optional.of(admin));

        OfflineOperation op = new OfflineOperation(promptRepository, userRepository);
        Prompt result = op.execute(1L, 2L);

        assertEquals("OFFLINE", result.getStatus());
    }

    @Test
    void testPublishOperation_NonAdmin_Rejected() {
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));
        when(userRepository.findById(1L)).thenReturn(Optional.of(author));

        PublishOperation op = new PublishOperation(promptRepository, userRepository, promptReviewRepository);
        assertThrows(BusinessException.class, () -> op.execute(1L, 1L));
    }

    @Test
    void testRejectOperation_NonAdmin_Rejected() {
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));
        when(userRepository.findById(1L)).thenReturn(Optional.of(author));

        RejectOperation op = new RejectOperation(promptRepository, userRepository, promptReviewRepository);
        assertThrows(BusinessException.class, () -> op.execute(1L, 1L));
    }

    @Test
    void testRevertToDraftOperation_NonAuthor_Rejected() {
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));

        RevertToDraftOperation op = new RevertToDraftOperation(promptRepository);
        assertThrows(BusinessException.class, () -> op.execute(1L, 999L));
    }

    @Test
    void testOfflineOperation_NoPermission_Rejected() {
        AppUser other = new AppUser();
        other.setId(99L);
        other.setRole("ROLE_USER");

        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));
        when(userRepository.findById(99L)).thenReturn(Optional.of(other));

        OfflineOperation op = new OfflineOperation(promptRepository, userRepository);
        assertThrows(BusinessException.class, () -> op.execute(1L, 99L));
    }

    @Test
    void testSubmitOperation_WithReviewChain_Pass() {
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));
        when(reviewChainFactory.buildChain()).thenReturn(mockChain);
        when(mockChain.handle(any(Prompt.class))).thenReturn(ReviewResult.pass("ADMIN_REVIEW"));

        SubmitReviewOperation op = new SubmitReviewOperation(promptRepository, reviewChainFactory, promptReviewRepository, userRepository);
        Prompt result = op.execute(1L, 1L);

        assertEquals("PENDING", result.getStatus());
        verify(mockChain).handle(any(Prompt.class));
        verify(promptReviewRepository, times(4)).save(any(PromptReview.class));
    }

    @Test
    void testSubmitOperation_WithReviewChain_Rejected() {
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));
        when(reviewChainFactory.buildChain()).thenReturn(mockChain);
        when(mockChain.handle(any(Prompt.class)))
            .thenReturn(ReviewResult.reject("SENSITIVE_WORD_CHECK", "sensitive word"));

        SubmitReviewOperation op = new SubmitReviewOperation(promptRepository, reviewChainFactory, promptReviewRepository, userRepository);
        BusinessException ex = assertThrows(BusinessException.class, () -> op.execute(1L, 1L));
        assertTrue(ex.getMessage().contains("sensitive word"));
        verify(promptReviewRepository).save(any(PromptReview.class));
    }

    @Test
    void testTemplate_PromptNotFound() {
        when(promptRepository.findByIdAndIsDeletedFalse(999L)).thenReturn(Optional.empty());

        PublishOperation op = new PublishOperation(promptRepository, userRepository, promptReviewRepository);
        assertThrows(BusinessException.class, () -> op.execute(999L, 2L));
    }
}

package com.twinrivers.member_service.service;

import com.twinrivers.member_service.entity.Member;
import com.twinrivers.member_service.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberService memberService;

    @Test
    void shouldSaveMemberSuccessfully() {

        Member member = new Member();
        member.setFullName("Amit Sharma");
        member.setEmail("amit@example.com");

        when(memberRepository.save(member)).thenReturn(member);

        Member savedMember = memberService.saveMember(member);

        assertNotNull(savedMember);
        assertEquals("Amit Sharma", savedMember.getFullName());
        assertEquals("amit@example.com", savedMember.getEmail());

        verify(memberRepository, times(1)).save(member);
    }

    @Test
    void shouldReturnMemberWhenMemberExists() {

        Member member = new Member();
        member.setId(1L);
        member.setFullName("Amit Sharma");

        when(memberRepository.findById(1L))
                .thenReturn(java.util.Optional.of(member));

        var result = memberService.getMemberById(1L);

        assertTrue(result.isPresent());
        assertEquals("Amit Sharma", result.get().getFullName());

        verify(memberRepository, times(1)).findById(1L);
    }

    @Test
    void shouldReturnEmptyWhenMemberDoesNotExist() {

        when(memberRepository.findById(99L))
                .thenReturn(java.util.Optional.empty());

        var result = memberService.getMemberById(99L);

        assertTrue(result.isEmpty());

        verify(memberRepository, times(1)).findById(99L);
    }

}
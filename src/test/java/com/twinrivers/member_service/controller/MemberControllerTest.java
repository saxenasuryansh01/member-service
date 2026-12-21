package com.twinrivers.member_service.controller;

import com.twinrivers.member_service.entity.Member;
import com.twinrivers.member_service.service.MemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.twinrivers.member_service.service.IdempotencyService;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MemberController.class)
class MemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MemberService memberService;

    @MockitoBean
    private IdempotencyService idempotencyService;

    @Test
    void shouldReturnMemberWhenMemberExists() throws Exception {

        Member member = new Member();
        member.setId(1L);
        member.setFullName("Amit Sharma");
        member.setEmail("amit@example.com");

        when(memberService.getMemberById(1L))
                .thenReturn(Optional.of(member));

        mockMvc.perform(get("/api/v1/members/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("Amit Sharma"))
                .andExpect(jsonPath("$.email").value("amit@example.com"));
    }

    @Test
    void shouldReturn404WhenMemberDoesNotExist() throws Exception {

        when(memberService.getMemberById(99L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/members/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenMemberDataIsInvalid() throws Exception {

        String invalidRequest = """
            {
                "fullName": "",
                "dateOfBirth": "1998-05-15",
                "phone": "123",
                "email": "invalid-email",
                "address": "Delhi",
                "doNotContact": false,
                "deceasedDate": null
            }
            """;

        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .post("/api/v1/members")
                                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                                .content(invalidRequest)
                )
                .andExpect(status().isBadRequest());
    }
}
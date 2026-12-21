
package com.twinrivers.member_service.service;

import com.twinrivers.member_service.entity.Member;
import com.twinrivers.member_service.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    public Member saveMember(Member member) {
        return memberRepository.save(member);
    }

    public Optional<Member> getMemberById(Long id) {
        return memberRepository.findById(id);
    }

    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    public Optional<Member> updateMember(Long id, Member updatedMember) {

        return memberRepository.findById(id)
                .map(existingMember -> {

                    existingMember.setFullName(updatedMember.getFullName());
                    existingMember.setDateOfBirth(updatedMember.getDateOfBirth());
                    existingMember.setPhone(updatedMember.getPhone());
                    existingMember.setEmail(updatedMember.getEmail());
                    existingMember.setAddress(updatedMember.getAddress());
                    existingMember.setDoNotContact(updatedMember.getDoNotContact());
                    existingMember.setDeceasedDate(updatedMember.getDeceasedDate());

                    return memberRepository.save(existingMember);
                });
    }

    public boolean deleteMember(Long id) {
        if (!memberRepository.existsById(id)) {
            return false;
        }

        memberRepository.deleteById(id);
        return true;
    }
}


package com.twinrivers.member_service.service;

import com.twinrivers.member_service.entity.Member;
import com.twinrivers.member_service.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.OptimisticLockingFailureException;
import java.util.List;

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

    @Transactional
    public Member updateMember(Long id, Member updatedMember) {

        Member existingMember = memberRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Member not found"));

        if (!existingMember.getVersion().equals(updatedMember.getVersion())) {
            throw new OptimisticLockingFailureException(
                    "Member was modified by another request"
            );
        }

        existingMember.setFullName(updatedMember.getFullName());
        existingMember.setDateOfBirth(updatedMember.getDateOfBirth());
        existingMember.setPhone(updatedMember.getPhone());
        existingMember.setEmail(updatedMember.getEmail());
        existingMember.setAddress(updatedMember.getAddress());
        existingMember.setDoNotContact(updatedMember.getDoNotContact());
        existingMember.setDeceasedDate(updatedMember.getDeceasedDate());

        return memberRepository.save(existingMember);
    }
    public boolean deleteMember(Long id) {
        if (!memberRepository.existsById(id)) {
            return false;
        }

        memberRepository.deleteById(id);
        return true;
    }

    public Page<Member> getAllMembers(Pageable pageable) {
        return memberRepository.findAll(pageable);
    }

    @Transactional
    public List<Member> saveAllMembers(List<Member> members) {
        return memberRepository.saveAll(members);
    }

    public List<Member> getMembersSorted(String sortBy, String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        return memberRepository.findAll(sort);
    }

    public List<Member> getMembersByCursor(Long lastId, int size) {
        Pageable pageable = PageRequest.of(0, size);

        return memberRepository.findByIdGreaterThanOrderByIdAsc(
                lastId,
                pageable
        );
    }

    public Page<Member> searchMembers(String keyword, Pageable pageable) {
        return memberRepository
                .findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        keyword, keyword, pageable
                );
    }
}

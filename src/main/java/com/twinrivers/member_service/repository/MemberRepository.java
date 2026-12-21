package com.twinrivers.member_service.repository;

import com.twinrivers.member_service.entity.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Pageable;
import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Long> {
    List<Member> findByIdGreaterThanOrderByIdAsc(
            Long lastId,
            Pageable pageable
    );

    Page<Member> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String fullName,
            String email,
            Pageable pageable
    );

}
package com.shg.shg_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shg.shg_api.entity.ShgMember;

public interface ShgMemberRepository
        extends JpaRepository<ShgMember, Integer> {

    Optional<ShgMember> findByAccountNo(String accountNo);

    List<ShgMember> findByShgNameContainingIgnoreCase(String shgName);
}
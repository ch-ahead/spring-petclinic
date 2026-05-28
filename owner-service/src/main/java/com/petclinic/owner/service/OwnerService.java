package com.petclinic.owner.service;

import com.petclinic.owner.domain.Owner;
import com.petclinic.owner.repository.OwnerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class OwnerService {

    private final OwnerRepository ownerRepository;

    public OwnerService(OwnerRepository ownerRepository) {
        this.ownerRepository = ownerRepository;
    }

    @Transactional(readOnly = true)
    public Optional<Owner> findById(Integer id) {
        return ownerRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Page<Owner> findByLastNameStartingWith(String lastName, Pageable pageable) {
        return ownerRepository.findByLastNameStartingWith(lastName, pageable);
    }

    public Owner save(Owner owner) {
        return ownerRepository.save(owner);
    }
}
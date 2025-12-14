package th.or.bdi.fund.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import th.or.bdi.fund.entity.SignatureJpa;
import th.or.bdi.fund.entity.SignatureJpa.SignatureType;

@Repository
public interface SignatureRepository extends JpaRepository<SignatureJpa, Long> {
    
    List<SignatureJpa> findByOwnerId(Long ownerId);
    
    List<SignatureJpa> findBySignatureType(SignatureType signatureType);
    
    List<SignatureJpa> findByOwnerIdAndSignatureType(Long ownerId, SignatureType signatureType);
    
    Optional<SignatureJpa> findByIdAndOwnerId(Long id, Long ownerId);
}


package com.qshield.database;

import com.qshield.model.AlgorithmFamily;
import com.qshield.model.CryptoAlgorithm;
import com.qshield.model.CryptoPurpose;
import com.qshield.model.QuantumThreatCategory;

import java.util.List;

/**
 * Authoritative seed catalog of classical and NIST-standardized Post-Quantum Cryptography
 * (PQC) algorithms used by QShield's classification and recommendation engines.
 */
public final class AlgorithmCatalogData {

    private AlgorithmCatalogData() {
    }

    /**
     * Returns the full baseline catalog covering all required classical and NIST PQC algorithms.
     */
    public static List<CryptoAlgorithm> buildBaselineCatalog() {
        return List.of(
                // === Classical Asymmetric (RSA) ===
                new CryptoAlgorithm(
                        "RSA-2048",
                        AlgorithmFamily.RSA,
                        CryptoPurpose.PUBLIC_KEY_ENCRYPTION,
                        2048,
                        112,
                        "~112 bits classical security (NIST SP 800-57 Part 1).",
                        QuantumThreatCategory.SHOR_VULNERABLE,
                        "Evaluate migration to ML-KEM (FIPS 203) for key establishment or ML-DSA (FIPS 204) for signatures.",
                        "NIST SP 800-57 / Deprecated after 2030 (NIST IR 8547)",
                        "RSA-2048 relies on the hardness of integer factorization. A sufficiently capable fault-tolerant quantum computer running Shor's algorithm solves integer factorization in polynomial time, breaking confidentiality for recorded traffic ('Harvest Now, Decrypt Later') and signature forgery resistance.",
                        "NIST SP 800-57 Part 1 Rev. 5; NIST IR 8547"
                ),
                new CryptoAlgorithm(
                        "RSA-3072",
                        AlgorithmFamily.RSA,
                        CryptoPurpose.PUBLIC_KEY_ENCRYPTION,
                        3072,
                        128,
                        "~128 bits classical security (NIST SP 800-57 Part 1).",
                        QuantumThreatCategory.SHOR_VULNERABLE,
                        "Evaluate migration to ML-KEM-768 (key establishment) or ML-DSA-65 (signatures).",
                        "NIST SP 800-57 / Transition Target Post-2030 (NIST IR 8547)",
                        "Although RSA-3072 raises classical security to 128 bits, larger RSA moduli do not prevent Shor's algorithm from breaking integer factorization in polynomial time on a fault-tolerant quantum computer.",
                        "NIST SP 800-57 Part 1 Rev. 5; NIST IR 8547"
                ),
                new CryptoAlgorithm(
                        "RSA-4096",
                        AlgorithmFamily.RSA,
                        CryptoPurpose.PUBLIC_KEY_ENCRYPTION,
                        4096,
                        152,
                        "~152 bits classical security (sub-exponential NFS complexity).",
                        QuantumThreatCategory.SHOR_VULNERABLE,
                        "Evaluate migration to ML-KEM-1024 (key establishment) or ML-DSA-87 (signatures).",
                        "NIST SP 800-57 / Quantum-Vulnerable Transition Asset",
                        "RSA-4096 provides strong classical resistance, but Shor's algorithm scales polynomially with modulus length, meaning increasing RSA key size to 4096 bits is not a viable quantum defense.",
                        "NIST SP 800-57 Part 1 Rev. 5; NIST IR 8547"
                ),

                // === Classical Elliptic Curve (ECC / ECDSA / ECDH / Curve25519) ===
                new CryptoAlgorithm(
                        "ECC P-256",
                        AlgorithmFamily.ECC,
                        CryptoPurpose.KEY_ESTABLISHMENT,
                        256,
                        128,
                        "~128 bits classical security over NIST curve P-256 (secp256r1).",
                        QuantumThreatCategory.SHOR_VULNERABLE,
                        "Evaluate ML-KEM-768 (or hybrid ECDH + ML-KEM-768) for key establishment; ML-DSA-65 for signatures.",
                        "NIST FIPS 186-5 / Transition Away Post-2030 (NIST IR 8547)",
                        "Elliptic Curve Cryptography on P-256 depends on the Elliptic Curve Discrete Logarithm Problem (ECDLP), which Shor's algorithm solves in polynomial time on a cryptographically relevant quantum computer.",
                        "NIST FIPS 186-5; NIST IR 8547"
                ),
                new CryptoAlgorithm(
                        "ECC P-384",
                        AlgorithmFamily.ECC,
                        CryptoPurpose.KEY_ESTABLISHMENT,
                        384,
                        192,
                        "~192 bits classical security over NIST curve P-384 (secp384r1).",
                        QuantumThreatCategory.SHOR_VULNERABLE,
                        "Evaluate ML-KEM-1024 (or hybrid P-384 + ML-KEM-1024) for key establishment; ML-DSA-87 for signatures.",
                        "NIST FIPS 186-5 / Transition Away Post-2030 (NIST IR 8547)",
                        "While P-384 offers 192-bit classical security, ECDLP remains vulnerable to Shor's algorithm with only a linear increase in required logical qubits compared to P-256.",
                        "NIST FIPS 186-5; NIST IR 8547"
                ),
                new CryptoAlgorithm(
                        "ECDSA P-256",
                        AlgorithmFamily.ECC,
                        CryptoPurpose.DIGITAL_SIGNATURE,
                        256,
                        128,
                        "~128 bits classical signature security over NIST P-256.",
                        QuantumThreatCategory.SHOR_VULNERABLE,
                        "Evaluate ML-DSA-44 or ML-DSA-65 (FIPS 204), or SLH-DSA (FIPS 205) for conservative stateless signing.",
                        "NIST FIPS 186-5 / Transition Target (NIST IR 8547)",
                        "ECDSA P-256 signatures authenticate identities, TLS handshakes, and code artifacts. Once a quantum computer can solve ECDLP via Shor's algorithm, private signing keys can be recovered from public keys.",
                        "NIST FIPS 186-5; NIST FIPS 204; NIST IR 8547"
                ),
                new CryptoAlgorithm(
                        "ECDSA P-384",
                        AlgorithmFamily.ECC,
                        CryptoPurpose.DIGITAL_SIGNATURE,
                        384,
                        192,
                        "~192 bits classical signature security over NIST P-384.",
                        QuantumThreatCategory.SHOR_VULNERABLE,
                        "Evaluate ML-DSA-65 or ML-DSA-87 (FIPS 204), or SLH-DSA-SHA2-192f (FIPS 205).",
                        "NIST FIPS 186-5 / Transition Target (NIST IR 8547)",
                        "ECDSA P-384 is widely used in high-assurance PKI and government certificates, but remains vulnerable to key recovery under Shor's algorithm.",
                        "NIST FIPS 186-5; NIST FIPS 204; NIST IR 8547"
                ),
                new CryptoAlgorithm(
                        "ECDH P-256",
                        AlgorithmFamily.ECC,
                        CryptoPurpose.KEY_ESTABLISHMENT,
                        256,
                        128,
                        "~128 bits classical key agreement security over NIST P-256.",
                        QuantumThreatCategory.SHOR_VULNERABLE,
                        "Evaluate ML-KEM-768 (FIPS 203) or hybrid X25519/P-256 + ML-KEM-768 key establishment.",
                        "NIST SP 800-56A Rev. 3 / Quantum-Vulnerable",
                        "ECDH P-256 establishes shared session secrets in TLS and VPNs. Captured handshakes are directly exposed to Harvest Now, Decrypt Later attacks once Shor's algorithm becomes practical.",
                        "NIST SP 800-56A Rev. 3; NIST FIPS 203"
                ),
                new CryptoAlgorithm(
                        "X25519",
                        AlgorithmFamily.ECC,
                        CryptoPurpose.KEY_ESTABLISHMENT,
                        255,
                        128,
                        "~128 bits classical security (Montgomery Curve25519).",
                        QuantumThreatCategory.SHOR_VULNERABLE,
                        "Evaluate hybrid X25519 + ML-KEM-768 (such as IETF TLS hybrid key exchange) or ML-KEM-768.",
                        "IETF RFC 7748 / NIST FIPS 186-5 (Curve25519)",
                        "X25519 provides fast, side-channel-resistant classical ECDH, but relies on Curve25519 discrete logarithms and is vulnerable to Shor's algorithm.",
                        "RFC 7748; NIST IR 8547"
                ),
                new CryptoAlgorithm(
                        "Ed25519",
                        AlgorithmFamily.ECC,
                        CryptoPurpose.DIGITAL_SIGNATURE,
                        255,
                        128,
                        "~128 bits classical signature security (Edwards Curve25519).",
                        QuantumThreatCategory.SHOR_VULNERABLE,
                        "Evaluate ML-DSA-44/65 (FIPS 204) or SLH-DSA (FIPS 205) depending on signature size and statelessness needs.",
                        "IETF RFC 8032 / NIST FIPS 186-5",
                        "Ed25519 is popular for SSH, Git signing, and API tokens. Like other elliptic-curve schemes, its private key is recoverable from the public key via Shor's algorithm.",
                        "RFC 8032; NIST FIPS 186-5; NIST FIPS 204"
                ),

                // === Symmetric & Hash Algorithms (Grover-Impacted) ===
                new CryptoAlgorithm(
                        "AES-128",
                        AlgorithmFamily.SYMMETRIC,
                        CryptoPurpose.SYMMETRIC_ENCRYPTION,
                        128,
                        128,
                        "128 bits classical brute-force security.",
                        QuantumThreatCategory.GROVER_IMPACTED,
                        "Evaluate upgrading to AES-256 where long-term confidentiality or higher post-quantum brute-force margins are required.",
                        "NIST FIPS 197 (Approved)",
                        "Grover's algorithm offers a theoretical quadratic speedup against unstructured key search, reducing brute-force search from 2^128 to ~2^64 quantum oracle evaluations (before accounting for circuit depth and error-correction overhead). Not broken by Shor's algorithm, though AES-256 provides a wider margin.",
                        "NIST FIPS 197; NIST PQC FAQ"
                ),
                new CryptoAlgorithm(
                        "AES-256",
                        AlgorithmFamily.SYMMETRIC,
                        CryptoPurpose.SYMMETRIC_ENCRYPTION,
                        256,
                        256,
                        "256 bits classical brute-force security.",
                        QuantumThreatCategory.GROVER_IMPACTED,
                        "Retain AES-256 with strong authenticated encryption (e.g., GCM) and ensure key exchange wrapping uses PQC.",
                        "NIST FIPS 197 (Approved)",
                        "Under Grover's algorithm, exhaustive key search drops quadratically from 2^256 to ~2^128 quantum operations, which remains computationally infeasible under current physical models. Ensure symmetric keys are not exchanged via Shor-vulnerable RSA/ECDH.",
                        "NIST FIPS 197; NIST SP 800-57"
                ),
                new CryptoAlgorithm(
                        "SHA-256",
                        AlgorithmFamily.HASH,
                        CryptoPurpose.HASHING,
                        256,
                        256,
                        "256-bit digest; 128-bit classical collision resistance, 256-bit preimage resistance.",
                        QuantumThreatCategory.GROVER_IMPACTED,
                        "Generally adequate for many integrity uses; evaluate SHA-384 or SHA-512 if 128+ bit quantum collision resistance or CNSA 2.0 alignment is required.",
                        "NIST FIPS 180-4 (Approved)",
                        "Grover-style quantum search theoretically reduces preimage resistance to ~2^128 and collision search (BHT) to ~2^85 (with large quantum memory). Evaluate digest length against long-lived signature and compliance requirements.",
                        "NIST FIPS 180-4; NIST SP 800-57"
                ),
                new CryptoAlgorithm(
                        "SHA-384",
                        AlgorithmFamily.HASH,
                        CryptoPurpose.HASHING,
                        384,
                        384,
                        "384-bit digest; 192-bit classical collision resistance.",
                        QuantumThreatCategory.GROVER_IMPACTED,
                        "Suitable for long-term post-quantum integrity and certificate hashing; maintain cryptographic agility.",
                        "NIST FIPS 180-4 (Approved)",
                        "SHA-384 provides ~192-bit preimage resistance under Grover's bound and strong collision margins for high-assurance PQC transition environments.",
                        "NIST FIPS 180-4; CNSA 2.0 Guidance"
                ),
                new CryptoAlgorithm(
                        "SHA-512",
                        AlgorithmFamily.HASH,
                        CryptoPurpose.HASHING,
                        512,
                        512,
                        "512-bit digest; 256-bit classical collision resistance.",
                        QuantumThreatCategory.GROVER_IMPACTED,
                        "Retain SHA-512; ensure signature algorithms using the digest are migrated away from RSA/ECDSA.",
                        "NIST FIPS 180-4 (Approved)",
                        "SHA-512 offers ~256-bit preimage resistance under Grover's quadratic speedup model, providing robust long-term hashing margins.",
                        "NIST FIPS 180-4"
                ),

                // === NIST Standardized Post-Quantum Cryptography (FIPS 203, 204, 205) ===
                new CryptoAlgorithm(
                        "ML-KEM-512",
                        AlgorithmFamily.LATTICE_KEM,
                        CryptoPurpose.KEY_ESTABLISHMENT,
                        512,
                        128,
                        "NIST Security Category 1 (comparable to AES-128 brute-force difficulty).",
                        QuantumThreatCategory.NIST_PQC_STANDARDIZED,
                        "Standardized PQC KEM; consider ML-KEM-768 for default Category 3 margin unless constrained by embedded bandwidth.",
                        "NIST FIPS 203 (Standardized Aug 2024)",
                        "Module-Lattice-Based Key-Encapsulation Mechanism (derived from CRYSTALS-Kyber). Standardizes key establishment rather than direct drop-in RSA encryption. Public keys (800 B) and ciphertexts (768 B) are larger than ECDH. No known polynomial-time quantum attacks exist, though ongoing lattice cryptanalysis must be monitored.",
                        "NIST FIPS 203"
                ),
                new CryptoAlgorithm(
                        "ML-KEM-768",
                        AlgorithmFamily.LATTICE_KEM,
                        CryptoPurpose.KEY_ESTABLISHMENT,
                        768,
                        192,
                        "NIST Security Category 3 (comparable to AES-192; NIST's primary general-purpose KEM recommendation).",
                        QuantumThreatCategory.NIST_PQC_STANDARDIZED,
                        "Monitor protocol interoperability (e.g., hybrid TLS 1.3) and maintain cryptographic agility.",
                        "NIST FIPS 203 (Standardized Aug 2024)",
                        "ML-KEM-768 balances strong security margins against practical performance (1,184-byte public key, 1,088-byte ciphertext). Suitable for TLS, VPNs, and key wrapping. Not immune to implementation bugs or future mathematical breakthroughs; maintain agility.",
                        "NIST FIPS 203"
                ),
                new CryptoAlgorithm(
                        "ML-KEM-1024",
                        AlgorithmFamily.LATTICE_KEM,
                        CryptoPurpose.KEY_ESTABLISHMENT,
                        1024,
                        256,
                        "NIST Security Category 5 (comparable to AES-256 brute-force difficulty).",
                        QuantumThreatCategory.NIST_PQC_STANDARDIZED,
                        "Appropriate for high-sensitivity / long-lifetime data; monitor bandwidth and MTU overhead.",
                        "NIST FIPS 203 (Standardized Aug 2024)",
                        "Highest-parameter ML-KEM variant (1,568-byte public key, 1,568-byte ciphertext). Designed for long-horizon high-value key establishment while preserving fast lattice operations.",
                        "NIST FIPS 203"
                ),
                new CryptoAlgorithm(
                        "ML-DSA-44",
                        AlgorithmFamily.LATTICE_SIGNATURE,
                        CryptoPurpose.DIGITAL_SIGNATURE,
                        44,
                        128,
                        "NIST Security Category 2 (comparable to SHA-256 collision resistance).",
                        QuantumThreatCategory.NIST_PQC_STANDARDIZED,
                        "Standardized PQC signature; verify certificate/token size budgets (2,420-byte signatures).",
                        "NIST FIPS 204 (Standardized Aug 2024)",
                        "Module-Lattice-Based Digital Signature Algorithm (derived from CRYSTALS-Dilithium). Replaces RSA/ECDSA signing, not key exchange. Larger public keys (1,312 B) and signatures (2,420 B) affect X.509 chains and packet fragmentation.",
                        "NIST FIPS 204"
                ),
                new CryptoAlgorithm(
                        "ML-DSA-65",
                        AlgorithmFamily.LATTICE_SIGNATURE,
                        CryptoPurpose.DIGITAL_SIGNATURE,
                        65,
                        192,
                        "NIST Security Category 3 (comparable to AES-192; recommended general-purpose PQC signature).",
                        QuantumThreatCategory.NIST_PQC_STANDARDIZED,
                        "Maintain FIPS 204 library updates, test certificate chain sizes, and preserve cryptographic agility.",
                        "NIST FIPS 204 (Standardized Aug 2024)",
                        "ML-DSA-65 offers Category 3 security with 1,952-byte public keys and 3,309-byte signatures. Fast verification makes it well suited for TLS certificates, code signing, and API authentication.",
                        "NIST FIPS 204"
                ),
                new CryptoAlgorithm(
                        "ML-DSA-87",
                        AlgorithmFamily.LATTICE_SIGNATURE,
                        CryptoPurpose.DIGITAL_SIGNATURE,
                        87,
                        256,
                        "NIST Security Category 5 (comparable to AES-256).",
                        QuantumThreatCategory.NIST_PQC_STANDARDIZED,
                        "Suitable for root CAs and high-assurance firmware signing; validate payload size constraints.",
                        "NIST FIPS 204 (Standardized Aug 2024)",
                        "Highest-strength ML-DSA parameter set (2,592-byte public key, 4,627-byte signature). Recommended where maximum lattice security margin is desired.",
                        "NIST FIPS 204"
                ),
                new CryptoAlgorithm(
                        "SLH-DSA-SHA2-128s",
                        AlgorithmFamily.HASH_BASED_SIGNATURE,
                        CryptoPurpose.DIGITAL_SIGNATURE,
                        128,
                        128,
                        "NIST Security Category 1; security relies strictly on hash function properties (SHA-2).",
                        QuantumThreatCategory.NIST_PQC_STANDARDIZED,
                        "Strong conservative backup to lattice signatures; evaluate signing latency vs. small public key (32 B).",
                        "NIST FIPS 205 (Standardized Aug 2024)",
                        "Stateless Hash-Based Digital Signature Algorithm (derived from SPHINCS+). Provides diversity away from lattice assumptions. Small 32-byte public key, larger 7,856-byte signature, and slower signing ('s' = small signature variant).",
                        "NIST FIPS 205"
                ),
                new CryptoAlgorithm(
                        "SLH-DSA-SHA2-192f",
                        AlgorithmFamily.HASH_BASED_SIGNATURE,
                        CryptoPurpose.DIGITAL_SIGNATURE,
                        192,
                        192,
                        "NIST Security Category 3; hash-based stateless signature tuned for faster signing ('f').",
                        QuantumThreatCategory.NIST_PQC_STANDARDIZED,
                        "Evaluate for firmware or root signing where hash-only assumptions are preferred and 35 KB signatures are acceptable.",
                        "NIST FIPS 205 (Standardized Aug 2024)",
                        "Category 3 SLH-DSA fast variant using SHA-2. Public key is 48 bytes while signatures are 35,664 bytes, making it well-suited for offline/low-frequency high-trust signing rather than high-rate TLS handshakes.",
                        "NIST FIPS 205"
                ),
                new CryptoAlgorithm(
                        "SLH-DSA-SHAKE-256s",
                        AlgorithmFamily.HASH_BASED_SIGNATURE,
                        CryptoPurpose.DIGITAL_SIGNATURE,
                        256,
                        256,
                        "NIST Security Category 5; conservative SHAKE256 hash-based signature.",
                        QuantumThreatCategory.NIST_PQC_STANDARDIZED,
                        "Ideal conservative fallback for long-lived root trust anchors; monitor signature size (29,792 B).",
                        "NIST FIPS 205 (Standardized Aug 2024)",
                        "Highest-category SLH-DSA variant using SHAKE256. Offers cryptographic diversity independent of structured lattices, though at the cost of large signatures (~29.8 KB) and slower signing.",
                        "NIST FIPS 205"
                )
        );
    }
}

package com.qshield.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Controller for Module 9: Cryptographic Reference Centre.
 * Presents structured, beginner-accessible quantum security and NIST PQC education.
 */
public class ReferenceController {

    private record ReferenceTopic(String title, String tag, String summary, String body, String references) {
    }

    @FXML private ListView<String> topicListView;
    @FXML private Label topicTitleLabel;
    @FXML private Label topicTagLabel;
    @FXML private Label topicSummaryLabel;
    @FXML private Label topicBodyLabel;
    @FXML private Label topicReferenceLabel;

    private final Map<String, ReferenceTopic> topics = new LinkedHashMap<>();

    @FXML
    public void initialize() {
        registerTopics();
        topicListView.getItems().setAll(topics.keySet());
        topicListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                displayTopic(topics.get(newVal));
            }
        });
        topicListView.getSelectionModel().selectFirst();
    }

    private void displayTopic(ReferenceTopic topic) {
        if (topic == null) {
            return;
        }
        topicTitleLabel.setText(topic.title());
        topicTagLabel.setText(topic.tag());
        topicSummaryLabel.setText(topic.summary());
        topicBodyLabel.setText(topic.body());
        topicReferenceLabel.setText(topic.references());
    }

    private void registerTopics() {
        addTopic(new ReferenceTopic(
                "1. Introduction to Quantum Computing Threats",
                "FOUNDATION",
                "Why large-scale fault-tolerant quantum computers reshape public-key security assumptions.",
                "Classical computers manipulate binary bits (0 or 1), whereas quantum computers manipulate quantum bits (qubits) using superposition and interference. "
                        + "While general-purpose tasks do not automatically become exponentially faster, specific mathematical problems underpinning RSA, Diffie-Hellman, and Elliptic Curve Cryptography (ECC) can be solved far faster on a cryptographically relevant quantum computer (CRQC).\n\n"
                        + "Importantly, quantum computing does not break all cryptography equally: asymmetric key exchange and digital signatures face structural polynomial-time attacks (Shor's algorithm), whereas symmetric ciphers like AES-256 and hashes like SHA-384 remain strong when parameters are sized appropriately.",
                "NIST IR 8547 (Transition to Post-Quantum Cryptography Standards); NIST PQC FAQ"
        ));

        addTopic(new ReferenceTopic(
                "2. Shor's Algorithm (Beginner Explanation)",
                "ASYMMETRIC THREAT",
                "Solves integer factorization and discrete logarithms in polynomial time on a CRQC.",
                "RSA relies on the difficulty of factoring a huge number into two prime factors, while ECC, ECDSA, ECDH, X25519, and Ed25519 rely on the difficulty of solving discrete logarithms.\n\n"
                        + "In 1994, Peter Shor showed that a quantum computer can find the hidden periodicity of modular arithmetic using the Quantum Fourier Transform. Finding that period lets an attacker recover RSA private factors or ECC private keys efficiently.\n\n"
                        + "Key takeaway: Increasing RSA from 2048 to 4096 bits or ECC from P-256 to P-384 does NOT stop Shor's algorithm; migrating to post-quantum algorithms is required.",
                "Peter W. Shor (1994/1997); NIST SP 800-57; NIST IR 8547"
        ));

        addTopic(new ReferenceTopic(
                "3. Grover's Algorithm (Beginner Explanation)",
                "SYMMETRIC IMPACT",
                "Provides a quadratic speedup for unstructured search — reducing effective brute-force bits by roughly half.",
                "Think of searching an unsorted list of N possible AES keys. A classical computer checks roughly N/2 keys on average. Lov Grover's quantum search algorithm finds the target in roughly sqrt(N) evaluations.\n\n"
                        + "For AES-128 (2^128 keys), the theoretical search bound drops toward 2^64 evaluations. For AES-256 (2^256 keys), the bound remains ~2^128 operations—still astronomically out of reach, especially given quantum error-correction overhead and serial circuit depth.\n\n"
                        + "Key takeaway: Grover's algorithm does NOT 'break' AES or SHA-2 like Shor breaks RSA; doubling key or hash margin (such as preferring AES-256 and SHA-384/SHA-512) preserves strong security margins.",
                "Lov K. Grover (1996); NIST PQC FAQ; NIST FIPS 197"
        ));

        addTopic(new ReferenceTopic(
                "4. Harvest Now, Decrypt Later (HNDL)",
                "URGENT RISK",
                "Adversaries can record encrypted traffic today and decrypt it years later when quantum hardware matures.",
                "Even though a fault-tolerant CRQC does not publicly exist today, encrypted network traffic (TLS, VPNs) and archived encrypted files captured today can be stored cheaply.\n\n"
                        + "If your data must remain confidential for 10, 15, or 25 years (for example healthcare records, intellectual property, government secrets, or financial archives) AND its session keys were negotiated with Shor-vulnerable RSA or ECDH, an attacker who records the traffic now could decrypt it once a CRQC arrives.\n\n"
                        + "This is why QShield weights Data Lifetime and Public Exposure heavily alongside algorithm choice.",
                "NIST IR 8547; NSA CNSA 2.0 Guidance; CISA Post-Quantum Cryptography Initiative"
        ));

        addTopic(new ReferenceTopic(
                "5. Cryptographic Agility",
                "ARCHITECTURE",
                "Designing systems so cryptographic algorithms, key sizes, and protocols can be swapped without rewriting applications.",
                "Cryptographic agility means avoiding hardcoded algorithms, fixed buffer sizes for signatures/keys, and rigid protocol assumptions.\n\n"
                        + "Why it matters for PQC: Post-quantum keys and signatures are significantly larger than ECC/RSA (for instance, ML-DSA-65 signatures are 3,309 bytes vs. 64 bytes for ECDSA P-256). Moreover, even NIST-standardized PQC algorithms could face future cryptanalytic advances.\n\n"
                        + "Good agility practices include maintaining an automated cryptographic inventory, isolating crypto behind standard provider APIs (such as Java JCA), testing protocol MTU/certificate chain limits, and supporting hybrid key exchange.",
                "NIST Cybersecurity White Paper: Getting Ready for Post-Quantum Cryptography; NCCoE Migration to PQC Project"
        ));

        addTopic(new ReferenceTopic(
                "6. Post-Quantum Cryptography (PQC)",
                "DEFENSE",
                "Classical software algorithms built on mathematical problems believed hard for both classical and quantum computers.",
                "Unlike Quantum Key Distribution (QKD), which requires specialized optical hardware, Post-Quantum Cryptography runs on ordinary CPUs and existing networks.\n\n"
                        + "PQC algorithms rely on mathematical families where no efficient quantum algorithm (like Shor's) is known — notably structured lattices (Module-LWE / Module-SIS) and cryptographic hash trees.\n\n"
                        + "Important caveat: No cryptographic standard can ever be proven 100% immune to all future mathematical or implementation attacks. Defense requires standardized parameter sets, side-channel-hardened implementations, and ongoing monitoring.",
                "NIST Post-Quantum Cryptography Standardization Project (csrc.nist.gov/projects/post-quantum-cryptography)"
        ));

        addTopic(new ReferenceTopic(
                "7. ML-KEM (NIST FIPS 203)",
                "KEY ESTABLISHMENT",
                "Module-Lattice-Based Key-Encapsulation Mechanism replacing RSA/ECDH key exchange.",
                "Standardized in August 2024 as FIPS 203 (based on CRYSTALS-Kyber), ML-KEM enables two parties to establish a shared symmetric secret over an insecure channel.\n\n"
                        + "Parameter sets:\n"
                        + "• ML-KEM-512 (Category 1): 800 B public key, 768 B ciphertext.\n"
                        + "• ML-KEM-768 (Category 3, general default): 1,184 B public key, 1,088 B ciphertext.\n"
                        + "• ML-KEM-1024 (Category 5): 1,568 B public key, 1,568 B ciphertext.\n\n"
                        + "Note: A KEM is NOT a direct drop-in replacement for signing or arbitrary-length RSA encryption; it establishes symmetric keys (often paired with AES-256-GCM or hybrid X25519+ML-KEM-768 in TLS 1.3).",
                "NIST FIPS 203 (August 2024)"
        ));

        addTopic(new ReferenceTopic(
                "8. ML-DSA (NIST FIPS 204)",
                "SIGNATURES",
                "Module-Lattice-Based Digital Signature Algorithm replacing RSA/ECDSA/Ed25519 signatures.",
                "Standardized in August 2024 as FIPS 204 (based on CRYSTALS-Dilithium), ML-DSA provides quantum-resistant authentication and integrity verification.\n\n"
                        + "Parameter sets:\n"
                        + "• ML-DSA-44 (Category 2): 1,312 B public key, 2,420 B signature.\n"
                        + "• ML-DSA-65 (Category 3, general default): 1,952 B public key, 3,309 B signature.\n"
                        + "• ML-DSA-87 (Category 5): 2,592 B public key, 4,627 B signature.\n\n"
                        + "Engineering consideration: Because signatures are ~30x-50x larger than ECDSA P-256, protocols such as TLS certificate chains, JWTs, and IoT bootloaders must be tested for size and fragmentation.",
                "NIST FIPS 204 (August 2024)"
        ));

        addTopic(new ReferenceTopic(
                "9. SLH-DSA (NIST FIPS 205)",
                "HASH SIGNATURES",
                "Stateless Hash-Based Digital Signature Algorithm providing conservative mathematical diversity.",
                "Standardized in August 2024 as FIPS 205 (based on SPHINCS+), SLH-DSA derives its security exclusively from the properties of underlying hash functions (SHA-2 or SHAKE) rather than lattice assumptions.\n\n"
                        + "Characteristics:\n"
                        + "• Tiny public keys (32 to 64 bytes), but large signatures (~7.8 KB to ~49 KB) and slower signing than ML-DSA.\n"
                        + "• 's' variants minimize signature size; 'f' variants optimize signing speed.\n\n"
                        + "Ideal use cases include root Certificate Authorities, software/firmware release signing, and conservative backup trust anchors.",
                "NIST FIPS 205 (August 2024)"
        ));

        addTopic(new ReferenceTopic(
                "10. NIST PQC Standardization & Transition Timeline",
                "STANDARDS",
                "Overview of NIST's multi-year standardization process and transition guidance.",
                "In 2016, NIST launched an open international competition to evaluate quantum-resistant public-key candidates. In August 2024, NIST published its first three finalized PQC Federal Information Processing Standards: FIPS 203 (ML-KEM), FIPS 204 (ML-DSA), and FIPS 205 (SLH-DSA), with additional standards (such as FN-DSA / FALCON and HQC) in progress.\n\n"
                        + "NIST IR 8547 outlines transition timelines: deprecating classical 112-bit asymmetric algorithms (like RSA-2048) after 2030 and disallowing quantum-vulnerable public-key algorithms after 2035.\n\n"
                        + "Organizations should begin now with cryptographic discovery, risk prioritization (especially HNDL assets), vendor engagement, and pilot testing.",
                "NIST FIPS 203, FIPS 204, FIPS 205; NIST IR 8547; CISA/NSA/NIST Quantum-Readiness Factsheet"
        ));
    }

    private void addTopic(ReferenceTopic topic) {
        topics.put(topic.title(), topic);
    }
}
